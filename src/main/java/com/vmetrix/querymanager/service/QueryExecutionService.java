package com.vmetrix.querymanager.service;

import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.response.BuildQueryResponse;
import com.vmetrix.querymanager.model.response.ExecuteQueryResponse;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Builds the SQL and executes it against the embedded H2 database.
 */
@Service
public class QueryExecutionService {

    private final SqlBuilderService sqlBuilderService;
    private final NamedParameterJdbcTemplate namedJdbc;

    public QueryExecutionService(SqlBuilderService sqlBuilderService,
                                 NamedParameterJdbcTemplate namedJdbc) {
        this.sqlBuilderService = sqlBuilderService;
        this.namedJdbc = namedJdbc;
    }

    /**
     * Builds and executes the query, returning the results as a list of row maps.
     */
    public ExecuteQueryResponse execute(QueryRequest request) {
        BuildQueryResponse built = sqlBuilderService.build(request);

        long start = System.currentTimeMillis();
        List<Map<String, Object>> rows = namedJdbc.queryForList(
                built.getSql(), built.getParameters());
        long elapsed = System.currentTimeMillis() - start;

        return ExecuteQueryResponse.builder()
                .sql(built.getSql())
                .parameters(built.getParameters())
                .results(rows)
                .rowCount(rows.size())
                .executionTimeMs(elapsed)
                .build();
    }
}

