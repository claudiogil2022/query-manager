package com.vmetrix.querymanager.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response returned by POST /api/query/build.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildQueryResponse {

    /** The generated SQL with named bind parameters (:p1, :p2, …) */
    private String sql;

    /** Bind parameters: paramName → typed value (String, BigDecimal, Date, etc.) */
    private Map<String, Object> parameters;

    /** Physical table names referenced by the query (e.g. ["TRANSACTION", "INSTRUMENT", "PARTY"]) */
    private List<String> resolvedTables;

    /** Full JOIN clauses included in the SQL */
    private List<String> resolvedJoins;

    /** Query metadata: columnCount, filterCount, generatedAt */
    private Map<String, Object> metadata;
}
