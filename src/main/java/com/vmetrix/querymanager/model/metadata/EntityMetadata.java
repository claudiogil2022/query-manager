package com.vmetrix.querymanager.model.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityMetadata {

    private Long entityId;
    /** Logical alias used in API requests (e.g. "transaction", "counterparty") */
    private String alias;
    /** Physical table name in the database (e.g. "TRANSACTION", "PARTY") */
    private String tableName;
    /** Short SQL alias used in generated queries (e.g. "t", "cp") */
    private String sqlAlias;
    private String description;

    /** fieldName (camelCase) → FieldMetadata */
    private Map<String, FieldMetadata> fields;
}
