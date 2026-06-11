package com.vmetrix.querymanager.model.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldMetadata {

    private Long fieldId;
    private Long entityId;

    /** Logical camelCase name used in API requests (e.g. txnDate) */
    private String fieldName;

    /** Physical SNAKE_CASE column name in the database (e.g. TXN_DATE) */
    private String columnName;

    /** Data type: STRING | NUMBER | DATE | TIMESTAMP */
    private String dataType;

    private boolean primaryKey;
    private boolean nullable;
    private boolean filterable;
    private boolean selectable;
}
