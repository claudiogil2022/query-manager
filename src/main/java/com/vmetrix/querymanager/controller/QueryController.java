package com.vmetrix.querymanager.controller;

import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.response.BuildQueryResponse;
import com.vmetrix.querymanager.model.response.ExecuteQueryResponse;
import com.vmetrix.querymanager.model.response.ValidateResponse;
import com.vmetrix.querymanager.service.QueryExecutionService;
import com.vmetrix.querymanager.service.SqlBuilderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/query")
@Tag(name = "Query", description = "Dynamic SQL generation and execution endpoints")
public class QueryController {

    private final SqlBuilderService sqlBuilderService;
    private final QueryExecutionService queryExecutionService;

    public QueryController(SqlBuilderService sqlBuilderService,
                           QueryExecutionService queryExecutionService) {
        this.sqlBuilderService = sqlBuilderService;
        this.queryExecutionService = queryExecutionService;
    }

    @PostMapping("/build")
    @Operation(summary = "Build SQL", description = "Returns generated SQL and bind parameters")
    public ResponseEntity<BuildQueryResponse> build(@Valid @RequestBody QueryRequest request) {
        return ResponseEntity.ok(sqlBuilderService.build(request));
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate Query", description = "Validates request without generating SQL")
    public ResponseEntity<ValidateResponse> validate(@Valid @RequestBody QueryRequest request) {
        ValidateResponse result = sqlBuilderService.validate(request);
        if (result.isValid()) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.badRequest().body(result);
    }

    // Bonus endpoint kept for execution against embedded H2.
    @PostMapping("/execute")
    @Operation(summary = "Execute Query", description = "Builds and executes SQL, returning result rows")
    public ResponseEntity<ExecuteQueryResponse> execute(@Valid @RequestBody QueryRequest request) {
        return ResponseEntity.ok(queryExecutionService.execute(request));
    }
}
