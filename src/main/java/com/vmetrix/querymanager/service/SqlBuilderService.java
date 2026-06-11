package com.vmetrix.querymanager.service;

import com.vmetrix.querymanager.engine.FilterProcessor;
import com.vmetrix.querymanager.engine.JoinResolver;
import com.vmetrix.querymanager.engine.SqlGenerator;
import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.response.BuildQueryResponse;
import com.vmetrix.querymanager.model.response.ValidateResponse;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class SqlBuilderService {

    private final ValidationService validationService;
    private final MetadataService metadataService;
    private final SqlGenerator sqlGenerator;

    public SqlBuilderService(ValidationService validationService,
                             MetadataService metadataService) {
        this.validationService = validationService;
        this.metadataService = metadataService;
        this.sqlGenerator = new SqlGenerator(new JoinResolver(), new FilterProcessor());
    }

    public BuildQueryResponse build(QueryRequest request) {
        validationService.validateOrThrow(request);
        return sqlGenerator.generate(request, metadataService.getCache());
    }

    public ValidateResponse validate(QueryRequest request) {
        List<String> errors = validationService.validate(request);
        return ValidateResponse.builder()
                .valid(errors.isEmpty())
                .errors(errors.isEmpty() ? Collections.emptyList() : errors)
                .build();
    }
}
