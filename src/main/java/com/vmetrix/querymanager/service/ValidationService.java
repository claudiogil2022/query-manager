package com.vmetrix.querymanager.service;

import com.vmetrix.querymanager.engine.FilterProcessor;
import com.vmetrix.querymanager.exception.QueryValidationException;
import com.vmetrix.querymanager.model.metadata.ComparatorMetadata;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.FieldMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.request.FilterNode;
import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.request.SelectField;
import com.vmetrix.querymanager.model.request.SortField;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ValidationService {

    private static final Pattern FUNCTION_PATTERN = Pattern.compile("^(\\w+)\\(([^)]+)\\)$");

    private final MetadataService metadataService;
    private final FilterProcessor typeParser = new FilterProcessor();

    public ValidationService(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    public void validateOrThrow(QueryRequest request) {
        List<String> errors = validate(request);
        if (!errors.isEmpty()) {
            throw new QueryValidationException("Query validation failed with " + errors.size() + " error(s)", errors);
        }
    }

    public List<String> validate(QueryRequest request) {
        MetadataCache cache = metadataService.getCache();
        List<String> errors = new ArrayList<>();

        if (request.getSelect() == null || request.getSelect().isEmpty()) {
            errors.add("At least one field must be specified in 'select'");
            return errors;
        }

        validateSelect(request.getSelect(), cache, errors);
        validateFilters(request.getFilters(), cache, errors);
        validateSorting(request.getSorting(), cache, errors);

        if (request.getMaxResults() != null && request.getMaxResults() <= 0) {
            errors.add("maxResults must be greater than zero");
        }

        return errors;
    }

    private void validateSelect(List<SelectField> select, MetadataCache cache, List<String> errors) {
        for (SelectField sf : select) {
            EntityMetadata entity = cache.getEntities().get(sf.getEntity());
            if (entity == null) {
                errors.add("Entity " + sf.getEntity() + " does not exist in the model");
                continue;
            }

            String fieldName = unwrapFunction(sf.getField());
            FieldMetadata field = cache.resolveField(sf.getEntity(), fieldName);
            if (field == null) {
                errors.add("Unknown field '" + fieldName + "' on entity '" + sf.getEntity() + "'");
                continue;
            }
            if (!field.isSelectable()) {
                errors.add("Field '" + sf.getEntity() + "." + fieldName + "' is not selectable");
            }
        }
    }

    private void validateFilters(FilterNode node, MetadataCache cache, List<String> errors) {
        if (node == null) {
            return;
        }

        if (!node.isGroup() && !node.isCondition()) {
            errors.add("Filter node must be either a group (operator + conditions) or condition (entity + field + comparator)");
            return;
        }

        if (node.isGroup()) {
            if (node.getOperator() == null
                    || (!"AND".equalsIgnoreCase(node.getOperator()) && !"OR".equalsIgnoreCase(node.getOperator()))) {
                errors.add("Filter group operator must be AND or OR");
            }
            if (node.getConditions() == null || node.getConditions().isEmpty()) {
                errors.add("A filter group must contain at least one condition");
            } else {
                for (FilterNode child : node.getConditions()) {
                    validateFilters(child, cache, errors);
                }
            }
            return;
        }

        EntityMetadata entity = cache.getEntities().get(node.getEntity());
        if (entity == null) {
            errors.add("Entity " + node.getEntity() + " does not exist in the model");
            return;
        }

        String fieldName = unwrapFunction(node.getField());
        FieldMetadata field = cache.resolveField(node.getEntity(), fieldName);
        if (field == null) {
            errors.add("Unknown field '" + fieldName + "' on entity '" + node.getEntity() + "'");
            return;
        }
        if (!field.isFilterable()) {
            errors.add("Field '" + node.getEntity() + "." + fieldName + "' is not filterable");
            return;
        }

        ComparatorMetadata comp = cache.findComparator(field.getDataType(), node.getComparator());
        if (comp == null) {
            errors.add("Comparator " + node.getComparator() + " is not valid for " + field.getDataType().toLowerCase() + " fields");
            return;
        }

        validateFilterValue(node, field, comp, errors);
    }

    private void validateFilterValue(FilterNode node,
                                     FieldMetadata field,
                                     ComparatorMetadata comp,
                                     List<String> errors) {
        if (!comp.isNeedsValue()) {
            return;
        }

        Object value = node.getValue();
        if (value == null) {
            errors.add("Comparator '" + node.getComparator() + "' requires a value");
            return;
        }

        if (comp.isMultiValue()) {
            if (!(value instanceof List)) {
                errors.add("Comparator '" + node.getComparator() + "' requires a list value");
                return;
            }
            List<?> values = (List<?>) value;
            if (values.isEmpty()) {
                errors.add("Comparator '" + node.getComparator() + "' requires at least one value");
                return;
            }
            if ("BETWEEN".equalsIgnoreCase(comp.getOperator()) && values.size() != 2) {
                errors.add("Comparator 'between' requires exactly two values");
                return;
            }
            for (Object item : values) {
                validateTyped(item, field, errors);
            }
            return;
        }

        validateTyped(value, field, errors);
    }

    private void validateTyped(Object value, FieldMetadata field, List<String> errors) {
        try {
            typeParser.parseValue(value, field.getDataType(), "validation", field.getFieldName());
        } catch (QueryValidationException ex) {
            errors.add(ex.getMessage());
        }
    }

    private void validateSorting(List<SortField> sorting, MetadataCache cache, List<String> errors) {
        if (sorting == null) {
            return;
        }

        for (SortField sf : sorting) {
            EntityMetadata entity = cache.getEntities().get(sf.getEntity());
            if (entity == null) {
                errors.add("Unknown sorting entity: " + sf.getEntity());
                continue;
            }
            FieldMetadata field = cache.resolveField(sf.getEntity(), sf.getField());
            if (field == null) {
                errors.add("Unknown sorting field: " + sf.getEntity() + "." + sf.getField());
            }
            if (sf.getDirection() != null
                    && !"ASC".equalsIgnoreCase(sf.getDirection())
                    && !"DESC".equalsIgnoreCase(sf.getDirection())) {
                errors.add("Sort direction must be ASC or DESC");
            }
        }
    }

    private String unwrapFunction(String raw) {
        if (raw == null) {
            return "";
        }
        Matcher m = FUNCTION_PATTERN.matcher(raw.trim());
        return m.matches() ? m.group(2).trim() : raw.trim();
    }
}
