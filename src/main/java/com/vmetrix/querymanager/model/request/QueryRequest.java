package com.vmetrix.querymanager.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * High-level query specification received by the API.
 *
 * <p>Example:</p>
 * <pre>
 * {
 *   "select": [
 *     { "entity": "transaction", "field": "txnDate" },
 *     { "entity": "counterparty", "field": "partyName", "alias": "counterpartyName" }
 *   ],
 *   "filters": {
 *     "operator": "AND",
 *     "conditions": [
 *       { "entity": "transaction", "field": "status", "comparator": "equals", "value": "SETTLED" },
 *       { "entity": "transaction", "field": "amount", "comparator": "greaterThan", "value": 1000000 }
 *     ]
 *   },
 *   "sorting": [ { "entity": "transaction", "field": "txnDate", "direction": "desc" } ],
 *   "maxResults": 500
 * }
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "High-level query specification")
public class QueryRequest {

    @Valid
    @NotEmpty(message = "At least one field must be specified in 'select'")
    @Schema(description = "Columns to include in the SELECT clause")
    private List<SelectField> select;

    @Valid
    @Schema(description = "Nested filter tree (AND/OR groups with conditions)")
    private FilterNode filters;

    @Schema(description = "Sort order")
    private List<SortField> sorting;

    @Schema(description = "Maximum number of rows to return", example = "500")
    private Integer maxResults;

    @Schema(description = "Offset-based pagination (bonus feature)")
    private Pagination pagination;
}
