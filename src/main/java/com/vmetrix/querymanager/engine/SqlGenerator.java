package com.vmetrix.querymanager.engine;

import com.vmetrix.querymanager.exception.QueryValidationException;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.FieldMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.request.FilterNode;
import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.request.SelectField;
import com.vmetrix.querymanager.model.request.SortField;
import com.vmetrix.querymanager.model.response.BuildQueryResponse;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class SqlGenerator {

    private static final Pattern FUNCTION_PATTERN = Pattern.compile("^(\\w+)\\(([^)]+)\\)$");

    private final JoinResolver joinResolver;
    private final FilterProcessor filterProcessor;

    public BuildQueryResponse generate(QueryRequest request, MetadataCache cache) {
        AtomicInteger paramCounter = new AtomicInteger(0);
        Map<String, Object> params = new LinkedHashMap<>();

        LinkedHashSet<String> entitiesUsed = collectEntities(request);
        String rootEntity = entitiesUsed.contains("transaction")
                ? "transaction"
                : entitiesUsed.iterator().next();

        List<String> orderedEntities = new ArrayList<>();
        orderedEntities.add(rootEntity);
        for (String e : entitiesUsed) {
            if (!e.equals(rootEntity)) {
                orderedEntities.add(e);
            }
        }

        List<JoinResolver.JoinClause> joins = joinResolver.resolve(orderedEntities, cache);

        List<String> selectParts = new ArrayList<>();
        for (SelectField sf : request.getSelect()) {
            selectParts.add(resolveSelectExpression(sf, cache));
        }

        EntityMetadata root = cache.getEntities().get(rootEntity);
        if (root == null) {
            throw new QueryValidationException("Unknown root entity: " + rootEntity);
        }
        String fromClause = root.getTableName() + " " + root.getSqlAlias();

        List<String> joinSql = new ArrayList<>();
        for (JoinResolver.JoinClause join : joins) {
            joinSql.add(join.toSql(cache));
        }

        String whereClause = null;
        if (request.getFilters() != null) {
            whereClause = filterProcessor.process(request.getFilters(), cache, paramCounter, params);
        }

        String orderByClause = buildOrderBy(request.getSorting(), cache);
        String limitClause = buildLimitClause(request);

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ").append(String.join(",\n       ", selectParts));
        sql.append("\nFROM ").append(fromClause);
        for (String j : joinSql) {
            sql.append("\n").append(j);
        }
        if (whereClause != null) {
            sql.append("\nWHERE ").append(whereClause);
        }
        if (orderByClause != null) {
            sql.append("\nORDER BY ").append(orderByClause);
        }
        if (limitClause != null) {
            sql.append("\n").append(limitClause);
        }

        List<String> resolvedTables = new ArrayList<>();
        LinkedHashSet<String> tableSet = new LinkedHashSet<>();
        tableSet.add(root.getTableName());
        for (JoinResolver.JoinClause join : joins) {
            tableSet.add(cache.getEntities().get(join.getEntityAlias()).getTableName());
        }
        resolvedTables.addAll(tableSet);

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("columnCount", request.getSelect().size());
        metadata.put("filterCount", countFilterConditions(request.getFilters()));
        metadata.put("generatedAt", Instant.now().toString());

        return BuildQueryResponse.builder()
                .sql(sql.toString())
                .parameters(params)
                .resolvedTables(resolvedTables)
                .resolvedJoins(joinSql)
                .metadata(metadata)
                .build();
    }

    private LinkedHashSet<String> collectEntities(QueryRequest request) {
        LinkedHashSet<String> entities = new LinkedHashSet<>();
        for (SelectField sf : request.getSelect()) {
            entities.add(sf.getEntity());
        }
        collectFilterEntities(request.getFilters(), entities);
        if (request.getSorting() != null) {
            for (SortField sf : request.getSorting()) {
                if (sf.getEntity() != null) {
                    entities.add(sf.getEntity());
                }
            }
        }
        if (entities.isEmpty()) {
            throw new QueryValidationException("Query must reference at least one entity");
        }
        return entities;
    }

    private void collectFilterEntities(FilterNode node, Set<String> entities) {
        if (node == null) {
            return;
        }
        if (node.isGroup()) {
            for (FilterNode child : node.getConditions()) {
                collectFilterEntities(child, entities);
            }
            return;
        }
        if (node.isCondition() && node.getEntity() != null) {
            entities.add(node.getEntity());
        }
    }

    private String resolveSelectExpression(SelectField sf, MetadataCache cache) {
        EntityMetadata entity = cache.getEntities().get(sf.getEntity());
        if (entity == null) {
            throw new QueryValidationException("Unknown entity in select: " + sf.getEntity());
        }

        String function = null;
        String fieldName = sf.getField();
        Matcher m = FUNCTION_PATTERN.matcher(fieldName.trim());
        if (m.matches()) {
            function = m.group(1).toLowerCase();
            fieldName = m.group(2).trim();
        }

        FieldMetadata field = cache.resolveField(sf.getEntity(), fieldName);
        if (field == null) {
            throw new QueryValidationException("Unknown field '" + fieldName + "' on entity '" + sf.getEntity() + "'");
        }

        String expr = entity.getSqlAlias() + "." + field.getColumnName();
        if (function != null) {
            expr = function + "(" + expr + ")";
        }

        String alias = sf.getAlias();
        if (alias == null || alias.trim().isEmpty()) {
            alias = sf.getEntity() + "_" + fieldName;
        }

        return expr + " AS \"" + alias + "\"";
    }

    private String buildOrderBy(List<SortField> sorting, MetadataCache cache) {
        if (sorting == null || sorting.isEmpty()) {
            return null;
        }

        List<String> parts = new ArrayList<>();
        for (SortField sf : sorting) {
            EntityMetadata entity = cache.getEntities().get(sf.getEntity());
            if (entity == null) {
                throw new QueryValidationException("Unknown entity in sorting: " + sf.getEntity());
            }
            FieldMetadata field = cache.resolveField(sf.getEntity(), sf.getField());
            if (field == null) {
                throw new QueryValidationException("Unknown field in sorting: " + sf.getEntity() + "." + sf.getField());
            }
            String dir = "DESC".equalsIgnoreCase(sf.getDirection()) ? "DESC" : "ASC";
            parts.add(entity.getSqlAlias() + "." + field.getColumnName() + " " + dir);
        }

        return String.join(", ", parts);
    }

    private String buildLimitClause(QueryRequest request) {
        if (request.getPagination() != null && request.getPagination().getSize() > 0) {
            long offset = (long) request.getPagination().getPage() * request.getPagination().getSize();
            return "OFFSET " + offset + " ROWS FETCH NEXT " + request.getPagination().getSize() + " ROWS ONLY";
        }
        if (request.getMaxResults() != null && request.getMaxResults() > 0) {
            return "FETCH FIRST " + request.getMaxResults() + " ROWS ONLY";
        }
        return null;
    }

    private int countFilterConditions(FilterNode node) {
        if (node == null) {
            return 0;
        }
        if (node.isGroup()) {
            int total = 0;
            for (FilterNode child : node.getConditions()) {
                total += countFilterConditions(child);
            }
            return total;
        }
        return node.isCondition() ? 1 : 0;
    }
}
