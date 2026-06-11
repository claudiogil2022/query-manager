package com.vmetrix.querymanager.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response returned by POST /api/query/execute.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecuteQueryResponse {

    /** The SQL that was executed */
    private String sql;

    /** The bind parameters used */
    private Map<String, Object> parameters;

    /** Rows returned as a list of column-alias → value maps */
    private List<Map<String, Object>> results;

    /** Number of rows returned */
    private int rowCount;

    /** Query execution time in milliseconds */
    private long executionTimeMs;
}

