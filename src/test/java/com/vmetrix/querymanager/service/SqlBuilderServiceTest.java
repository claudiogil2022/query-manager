package com.vmetrix.querymanager.service;

import com.vmetrix.querymanager.model.request.FilterNode;
import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.request.SelectField;
import com.vmetrix.querymanager.model.request.SortField;
import com.vmetrix.querymanager.model.response.BuildQueryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SqlBuilderServiceTest {

    @Autowired
    private SqlBuilderService service;

    @Test
    void buildsSqlWithJoinAndWhere() {
        QueryRequest request = QueryRequest.builder()
                .select(Arrays.asList(
                        SelectField.builder().entity("transaction").field("txnDate").build(),
                        SelectField.builder().entity("instrument").field("ticker").build()))
                .filters(FilterNode.builder().entity("transaction").field("status").comparator("equals").value("SETTLED").build())
                .sorting(Collections.singletonList(SortField.builder().entity("transaction").field("txnDate").direction("DESC").build()))
                .maxResults(10)
                .build();

        BuildQueryResponse resp = service.build(request);

        assertThat(resp.getSql()).contains("FROM TRANSACTION t");
        assertThat(resp.getSql()).contains("LEFT JOIN INSTRUMENT i");
        assertThat(resp.getSql()).contains("WHERE t.STATUS = :p1");
        assertThat(resp.getSql()).contains("ORDER BY t.TXN_DATE DESC");
        assertThat(resp.getSql()).contains("FETCH FIRST 10 ROWS ONLY");
        assertThat(resp.getParameters()).containsEntry("p1", "SETTLED");
    }

    @Test
    void exposesResolvedTables() {
        QueryRequest request = QueryRequest.builder()
                .select(Arrays.asList(
                        SelectField.builder().entity("transaction").field("txnId").build(),
                        SelectField.builder().entity("counterparty").field("partyName").build()))
                .build();

        BuildQueryResponse resp = service.build(request);

        assertThat(resp.getResolvedTables()).contains("TRANSACTION", "PARTY");
        assertThat(resp.getResolvedJoins()).isNotEmpty();
        assertThat(resp.getMetadata()).containsKeys("columnCount", "filterCount", "generatedAt");
    }
}
