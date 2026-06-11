package com.vmetrix.querymanager.model.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * In-memory snapshot of all metadata loaded from the META_* tables.
 * This object is stored in an AtomicReference and replaced atomically on reload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataCache {

    /** entity alias → EntityMetadata */
    private Map<String, EntityMetadata> entities;

    /**
     * entity alias → list of relationships where this entity participates
     * (bidirectional index)
     */
    private Map<String, List<RelationshipMetadata>> relationships;

    /**
     * data type (upper-case) → list of ComparatorMetadata
     * e.g. "STRING" → [eq, neq, like, ...]
     */
    private Map<String, List<ComparatorMetadata>> comparators;

    /** Returns true when the given entity alias is registered */
    public boolean hasEntity(String alias) {
        return entities != null && entities.containsKey(alias);
    }

    /**
     * Returns the field metadata for a qualified "entity.field" reference,
     * or null when the entity or field is unknown.
     */
    public FieldMetadata resolveField(String entityAlias, String fieldName) {
        EntityMetadata entity = entities == null ? null : entities.get(entityAlias);
        if (entity == null || entity.getFields() == null) {
            return null;
        }
        return entity.getFields().get(fieldName);
    }

    /**
     * Finds the comparator for the given data type and alias,
     * or returns null when it is not found.
     */
    public ComparatorMetadata findComparator(String dataType, String alias) {
        List<ComparatorMetadata> list = comparators == null ? null
                : comparators.get(dataType.toUpperCase());
        if (list == null) return null;
        return list.stream()
                .filter(c -> c.getAlias().equalsIgnoreCase(alias))
                .findFirst()
                .orElse(null);
    }
}

