package com.vmetrix.querymanager.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * Represents a single column in the SELECT clause.
 *
 * <p>Example: {@code { "entity": "counterparty", "field": "partyName", "alias": "counterpartyName" }}</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "A column to include in the SELECT clause")
public class SelectField {

    @NotBlank(message = "entity must not be blank")
    @Schema(description = "Entity alias (e.g. 'transaction', 'counterparty')", example = "transaction")
    private String entity;

    @NotBlank(message = "field must not be blank")
    @Schema(description = "camelCase field name (e.g. 'txnDate', 'partyName')", example = "txnDate")
    private String field;

    @Schema(description = "Optional column alias in the result set", example = "counterpartyName")
    private String alias;
}

