package com.vmetrix.querymanager.engine;

import com.vmetrix.querymanager.exception.QueryValidationException;
import com.vmetrix.querymanager.model.metadata.ComparatorMetadata;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.FieldMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.request.FilterNode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recursively converts a FilterNode tree into a SQL WHERE clause fragment.
 */
public class FilterProcessor {

    private static final Pattern FUNCTION_PATTERN = Pattern.compile("^(\\w+)\\(([^)]+)\\)$");

    public String process(FilterNode node, MetadataCache cache,
                          AtomicInteger counter, Map<String, Object> params) {
        if (node == null) {
            return null;
        }
        if (node.isGroup()) {
            return processGroup(node, cache, counter, params);
        }
        if (node.isCondition()) {
            return processCondition(node, cache, counter, params);
        }
        throw new QueryValidationException(
                "Filter node must be either a group (operator + conditions) or condition (entity + field + comparator)");
    }

    private String processGroup(FilterNode node, MetadataCache cache,
                                AtomicInteger counter, Map<String, Object> params) {
        String op = node.getOperator().toUpperCase();
        if (!"AND".equals(op) && !"OR".equals(op)) {
            throw new QueryValidationException("Filter operator must be AND or OR, got: " + node.getOperator());
        }
        if (node.getConditions() == null || node.getConditions().isEmpty()) {
            throw new QueryValidationException("A filter group must contain at least one condition");
        }

        List<String> parts = new ArrayList<>();
        for (FilterNode child : node.getConditions()) {
            parts.add(process(child, cache, counter, params));
        }
        return "(" + String.join(" " + op + " ", parts) + ")";
    }

    private String processCondition(FilterNode node, MetadataCache cache,
                                    AtomicInteger counter, Map<String, Object> params) {
        EntityMetadata entity = cache.getEntities().get(node.getEntity());
        if (entity == null) {
            throw new QueryValidationException("Unknown entity in filter: " + node.getEntity());
        }

        String sqlFunction = null;
        String fieldName = node.getField();
        Matcher m = FUNCTION_PATTERN.matcher(fieldName.trim());
        if (m.matches()) {
            sqlFunction = m.group(1).toLowerCase();
            fieldName = m.group(2).trim();
        }

        FieldMetadata field = cache.resolveField(node.getEntity(), fieldName);
        if (field == null) {
            throw new QueryValidationException(
                    "Unknown field '" + fieldName + "' on entity '" + node.getEntity() + "'");
        }

        ComparatorMetadata comp = cache.findComparator(field.getDataType(), node.getComparator());
        if (comp == null) {
            throw new QueryValidationException(
                    "Comparator '" + node.getComparator() + "' is not valid for data type '" + field.getDataType() + "'");
        }

        String colRef = entity.getSqlAlias() + "." + field.getColumnName();
        if (sqlFunction != null) {
            colRef = sqlFunction + "(" + colRef + ")";
        }

        if (!comp.isNeedsValue()) {
            return colRef + " " + comp.getOperator();
        }

        if (comp.isMultiValue()) {
            return processMultiValueCondition(colRef, node, field, comp, counter, params);
        }

        String pName = "p" + counter.incrementAndGet();
        params.put(pName, parseValue(node.getValue(), field.getDataType(), node.getEntity(), fieldName));
        return colRef + " " + comp.getOperator() + " :" + pName;
    }

    private String processMultiValueCondition(String colRef,
                                              FilterNode node,
                                              FieldMetadata field,
                                              ComparatorMetadata comp,
                                              AtomicInteger counter,
                                              Map<String, Object> params) {
        if (!(node.getValue() instanceof List)) {
            throw new QueryValidationException(
                    "Comparator '" + node.getComparator() + "' requires a list value");
        }

        List<?> rawValues = (List<?>) node.getValue();
        if (rawValues.isEmpty()) {
            throw new QueryValidationException(
                    "Comparator '" + node.getComparator() + "' requires at least one value");
        }

        if ("BETWEEN".equalsIgnoreCase(comp.getOperator())) {
            if (rawValues.size() != 2) {
                throw new QueryValidationException("BETWEEN comparator requires exactly 2 values");
            }
            String p1 = "p" + counter.incrementAndGet();
            String p2 = "p" + counter.incrementAndGet();
            params.put(p1, parseValue(rawValues.get(0), field.getDataType(), node.getEntity(), field.getFieldName()));
            params.put(p2, parseValue(rawValues.get(1), field.getDataType(), node.getEntity(), field.getFieldName()));
            return colRef + " BETWEEN :" + p1 + " AND :" + p2;
        }

        List<String> refs = new ArrayList<>();
        for (Object raw : rawValues) {
            String p = "p" + counter.incrementAndGet();
            params.put(p, parseValue(raw, field.getDataType(), node.getEntity(), field.getFieldName()));
            refs.add(":" + p);
        }
        return colRef + " " + comp.getOperator() + " (" + String.join(", ", refs) + ")";
    }

    public Object parseValue(Object raw, String dataType, String entity, String field) {
        if (raw == null) {
            throw new QueryValidationException("Null value is not allowed for this comparator");
        }

        String type = dataType.toUpperCase();
        String txt = String.valueOf(raw).trim();

        try {
            switch (type) {
                case "NUMBER":
                    if (raw instanceof Number) {
                        return new BigDecimal(raw.toString());
                    }
                    return new BigDecimal(txt);
                case "DATE":
                    if (txt.length() == 10) {
                        return java.sql.Date.valueOf(LocalDate.parse(txt));
                    }
                    return java.sql.Timestamp.valueOf(LocalDateTime.parse(txt.replace(" ", "T")));
                case "TIMESTAMP":
                    return java.sql.Timestamp.valueOf(LocalDateTime.parse(txt.replace(" ", "T")));
                case "STRING":
                default:
                    return raw.toString();
            }
        } catch (Exception ex) {
            throw new QueryValidationException("Invalid value '" + raw + "' for " + entity + "." + field
                    + " (type " + dataType + ")");
        }
    }
}
