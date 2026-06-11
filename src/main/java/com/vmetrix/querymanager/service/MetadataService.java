package com.vmetrix.querymanager.service;

import com.vmetrix.querymanager.exception.MetadataException;
import com.vmetrix.querymanager.model.metadata.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * Loads metadata from the META_* database tables and exposes it through an
 * in-memory {@link MetadataCache}.
 *
 * <p>The cache is loaded on application startup via {@link #reload()} and can be
 * refreshed at runtime without restart via the reload endpoint.</p>
 */
@Service
public class MetadataService {

    private static final Logger log = LoggerFactory.getLogger(MetadataService.class);

    private final JdbcTemplate jdbc;
    private final AtomicReference<MetadataCache> cacheRef = new AtomicReference<>();

    public MetadataService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        reload();
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Returns the current cached metadata snapshot. */
    public MetadataCache getCache() {
        MetadataCache cache = cacheRef.get();
        if (cache == null) {
            throw new MetadataException("Metadata cache is not initialized");
        }
        return cache;
    }

    /**
     * Reloads metadata from the database and atomically replaces the cache.
     *
     * @return the freshly loaded {@link MetadataCache}
     */
    public MetadataCache reload() {
        log.info("Loading metadata from database…");
        try {
            Map<String, EntityMetadata> entities = loadEntities();
            Map<String, List<RelationshipMetadata>> relationships = loadRelationships(entities);
            Map<String, List<ComparatorMetadata>> comparators = loadComparators();

            MetadataCache newCache = MetadataCache.builder()
                    .entities(entities)
                    .relationships(relationships)
                    .comparators(comparators)
                    .build();

            cacheRef.set(newCache);
            log.info("Metadata loaded: {} entities, {} relationship entries, {} comparator types",
                    entities.size(), relationships.size(), comparators.size());
            return newCache;
        } catch (Exception e) {
            throw new MetadataException("Failed to load metadata: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------------------------
    // Loaders
    // -------------------------------------------------------------------------

    private Map<String, EntityMetadata> loadEntities() {
        // Load all entities
        List<EntityMetadata> entityList = jdbc.query(
                "SELECT ENTITY_ID, ALIAS, TABLE_NAME, SQL_ALIAS, DESCRIPTION FROM META_ENTITY ORDER BY ENTITY_ID",
                (rs, rowNum) -> EntityMetadata.builder()
                        .entityId(rs.getLong("ENTITY_ID"))
                        .alias(rs.getString("ALIAS"))
                        .tableName(rs.getString("TABLE_NAME"))
                        .sqlAlias(rs.getString("SQL_ALIAS"))
                        .description(rs.getString("DESCRIPTION"))
                        .fields(new LinkedHashMap<>())
                        .build());

        Map<String, EntityMetadata> byAlias = new LinkedHashMap<>();
        Map<Long, EntityMetadata> byId = new LinkedHashMap<>();
        for (EntityMetadata e : entityList) {
            byAlias.put(e.getAlias(), e);
            byId.put(e.getEntityId(), e);
        }

        // Load fields and attach to entities
        List<FieldMetadata> fields = jdbc.query(
                "SELECT FIELD_ID, ENTITY_ID, FIELD_NAME, COLUMN_NAME, DATA_TYPE, " +
                        "IS_PRIMARY_KEY, IS_NULLABLE, IS_FILTERABLE, IS_SELECTABLE " +
                        "FROM META_FIELD ORDER BY FIELD_ID",
                (rs, rowNum) -> FieldMetadata.builder()
                        .fieldId(rs.getLong("FIELD_ID"))
                        .entityId(rs.getLong("ENTITY_ID"))
                        .fieldName(rs.getString("FIELD_NAME"))
                        .columnName(rs.getString("COLUMN_NAME"))
                        .dataType(rs.getString("DATA_TYPE"))
                        .primaryKey(rs.getInt("IS_PRIMARY_KEY") == 1)
                        .nullable(rs.getInt("IS_NULLABLE") == 1)
                        .filterable(rs.getInt("IS_FILTERABLE") == 1)
                        .selectable(rs.getInt("IS_SELECTABLE") == 1)
                        .build());

        for (FieldMetadata f : fields) {
            EntityMetadata entity = byId.get(f.getEntityId());
            if (entity != null) {
                entity.getFields().put(f.getFieldName(), f);
            }
        }

        return byAlias;
    }

    private Map<String, List<RelationshipMetadata>> loadRelationships(
            Map<String, EntityMetadata> entitiesByAlias) {

        // Build alias lookup by entity ID
        Map<Long, String> idToAlias = new HashMap<>();
        for (EntityMetadata e : entitiesByAlias.values()) {
            idToAlias.put(e.getEntityId(), e.getAlias());
        }

        List<RelationshipMetadata> rels = jdbc.query(
                "SELECT RELATIONSHIP_ID, FROM_ENTITY_ID, TO_ENTITY_ID, " +
                        "FROM_COLUMN, TO_COLUMN, JOIN_TYPE FROM META_RELATIONSHIP ORDER BY RELATIONSHIP_ID",
                (rs, rowNum) -> RelationshipMetadata.builder()
                        .relationshipId(rs.getLong("RELATIONSHIP_ID"))
                        .fromEntityAlias(idToAlias.get(rs.getLong("FROM_ENTITY_ID")))
                        .toEntityAlias(idToAlias.get(rs.getLong("TO_ENTITY_ID")))
                        .fromColumn(rs.getString("FROM_COLUMN"))
                        .toColumn(rs.getString("TO_COLUMN"))
                        .joinType(rs.getString("JOIN_TYPE"))
                        .build());

        // Build bidirectional adjacency map
        Map<String, List<RelationshipMetadata>> adjacency = new HashMap<>();
        for (RelationshipMetadata rel : rels) {
            adjacency.computeIfAbsent(rel.getFromEntityAlias(), k -> new ArrayList<>()).add(rel);
            adjacency.computeIfAbsent(rel.getToEntityAlias(), k -> new ArrayList<>()).add(rel);
        }
        return adjacency;
    }

    private Map<String, List<ComparatorMetadata>> loadComparators() {
        List<ComparatorMetadata> list = jdbc.query(
                "SELECT COMPARATOR_ID, DATA_TYPE, ALIAS, OPERATOR, DESCRIPTION, " +
                        "NEEDS_VALUE, IS_MULTI_VALUE FROM META_COMPARATOR ORDER BY DATA_TYPE, COMPARATOR_ID",
                (rs, rowNum) -> ComparatorMetadata.builder()
                        .comparatorId(rs.getLong("COMPARATOR_ID"))
                        .dataType(rs.getString("DATA_TYPE"))
                        .alias(rs.getString("ALIAS"))
                        .operator(rs.getString("OPERATOR"))
                        .description(rs.getString("DESCRIPTION"))
                        .needsValue(rs.getInt("NEEDS_VALUE") == 1)
                        .multiValue(rs.getInt("IS_MULTI_VALUE") == 1)
                        .build());

        return list.stream().collect(
                Collectors.groupingBy(c -> c.getDataType().toUpperCase()));
    }
}
