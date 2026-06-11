package com.vmetrix.querymanager.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Defines one column in the ORDER BY clause.
 *
 * <p>Example: {@code { "entity": "transaction", "field": "txnDate", "direction": "desc" }}</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Sort criterion for the ORDER BY clause")
public class SortField {

    @Schema(description = "Entity alias", example = "transaction")
    private String entity;

    @Schema(description = "camelCase field name", example = "txnDate")
    private String field;

    /** "ASC" or "DESC" – case-insensitive; defaults to ASC */
    @Builder.Default
    @Schema(description = "Sort direction: ASC or DESC", example = "desc")
    private String direction = "ASC";
}

