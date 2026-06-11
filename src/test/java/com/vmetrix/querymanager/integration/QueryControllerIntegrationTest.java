package com.vmetrix.querymanager.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vmetrix.querymanager.model.request.FilterNode;
import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.request.SelectField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class QueryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void buildEndpointReturnsSqlAndParameters() throws Exception {
        QueryRequest request = QueryRequest.builder()
                .select(Arrays.asList(
                        SelectField.builder().entity("transaction").field("txnDate").build(),
                        SelectField.builder().entity("counterparty").field("partyName").alias("counterpartyName").build()))
                .filters(FilterNode.builder().entity("transaction").field("status").comparator("equals").value("SETTLED").build())
                .maxResults(5)
                .build();

        mockMvc.perform(post("/api/query/build")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sql").exists())
                .andExpect(jsonPath("$.parameters.p1").value("SETTLED"))
                .andExpect(jsonPath("$.resolvedTables").isArray())
                .andExpect(jsonPath("$.metadata.columnCount").value(2));
    }

    @Test
    void validateEndpointReturns400ForInvalidComparator() throws Exception {
        QueryRequest request = QueryRequest.builder()
                .select(Collections.singletonList(SelectField.builder().entity("transaction").field("amount").build()))
                .filters(FilterNode.builder().entity("transaction").field("amount").comparator("like").value("100").build())
                .build();

        mockMvc.perform(post("/api/query/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void metadataEntitiesEndpointReturnsConfiguredEntities() throws Exception {
        mockMvc.perform(get("/api/metadata/entities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.entity=='transaction')]").exists())
                .andExpect(jsonPath("$[?(@.entity=='instrument')]").exists())
                .andExpect(jsonPath("$[?(@.entity=='counterparty')]").exists());
    }

    @Test
    void metadataComparatorsEndpointReturnsGroups() throws Exception {
        mockMvc.perform(get("/api/metadata/comparators"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.string").isArray())
                .andExpect(jsonPath("$.number").isArray())
                .andExpect(jsonPath("$.date").isArray());
    }
}
