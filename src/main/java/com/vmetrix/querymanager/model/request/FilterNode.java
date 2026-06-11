package com.vmetrix.querymanager.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Recursive filter node supporting both group nodes (AND/OR) and leaf conditions.
 *
 * <p><b>Group node</b> – has {@code operator} + {@code conditions}:</p>
 * <pre>
 * { "operator": "AND", "conditions": [ {...}, {...} ] }
 * </pre>
 *
 * <p><b>Condition node</b> – has {@code entity} + {@code field} + {@code comparator} + {@code value}:</p>
 * <pre>
 * { "entity": "transaction", "field": "status", "comparator": "equals", "value": "SETTLED" }
 * { "entity": "transaction", "field": "amount", "comparator": "greaterThan", "value": 1000000 }
 * { "entity": "instrument",  "field": "assetClass", "comparator": "in", "value": ["FIXED_INCOME","EQUITY"] }
 * </pre>
 *
 * <p>The {@code value} field is polymorphic: String, Number, or List – never inlined into SQL.</p>
 *
 * <p>Function wrapping is supported in the {@code field}:</p>
 * <pre>
 * { "entity": "counterparty", "field": "upper(partyName)", "comparator": "like", "value": "BANCO%" }
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = false)
public class FilterNode {

    // ---- GROUP fields ----

    /** "AND" or "OR" – present only in group nodes */
    private String operator;

    /** Child nodes – present only in group nodes */
    private List<FilterNode> conditions;

    // ---- CONDITION fields ----

    /** Entity alias (e.g. "transaction", "counterparty") */
    private String entity;

    /**
     * Field name in camelCase (e.g. "status", "amount").
     * Optional SQL function prefix is supported: "upper(partyName)"
     */
    private String field;

    /** Comparator alias (e.g. "equals", "greaterThan", "in", "between", "isNull") */
    private String comparator;

    /**
     * Filter value – polymorphic:
     * <ul>
     *   <li>String for text/date comparators</li>
     *   <li>Number for numeric comparators</li>
     *   <li>List for IN, NOT IN, and BETWEEN comparators</li>
     * </ul>
     * Never inlined into SQL; always bound as a named parameter.
     */
    private Object value;

    // ---- helpers ----

    public boolean isGroup() {
        return operator != null && conditions != null;
    }

    public boolean isCondition() {
        return entity != null && field != null && comparator != null;
    }
}
