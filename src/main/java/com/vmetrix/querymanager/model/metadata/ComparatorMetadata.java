package com.vmetrix.querymanager.model.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComparatorMetadata {

    private Long comparatorId;

    /** Data type this comparator applies to: STRING | NUMBER | DATE */
    private String dataType;

    /** Logical alias used in API requests (e.g. "gte", "like", "in") */
    private String alias;

    /** Physical SQL operator (e.g. ">=", "LIKE", "IN") */
    private String operator;

    private String description;

    /** Whether this comparator requires a value (false for IS NULL / IS NOT NULL) */
    private boolean needsValue;

    /** Whether this comparator uses multiple values (IN, NOT IN, BETWEEN) */
    private boolean multiValue;
}

