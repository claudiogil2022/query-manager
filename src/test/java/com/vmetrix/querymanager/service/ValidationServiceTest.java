package com.vmetrix.querymanager.service;

import com.vmetrix.querymanager.model.metadata.ComparatorMetadata;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.FieldMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.request.FilterNode;
import com.vmetrix.querymanager.model.request.QueryRequest;
import com.vmetrix.querymanager.model.request.SelectField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {

    @Mock
    private MetadataService metadataService;

    @InjectMocks
    private ValidationService validationService;

    @BeforeEach
    void setup() {
        when(metadataService.getCache()).thenReturn(cache());
    }

    @Test
    void validRequestHasNoErrors() {
        QueryRequest request = QueryRequest.builder()
                .select(Arrays.asList(
                        SelectField.builder().entity("transaction").field("txnDate").build(),
                        SelectField.builder().entity("instrument").field("ticker").build()))
                .filters(FilterNode.builder().entity("transaction").field("status").comparator("equals").value("SETTLED").build())
                .build();

        assertThat(validationService.validate(request)).isEmpty();
    }

    @Test
    void unknownEntityReturnsError() {
        QueryRequest request = QueryRequest.builder()
                .select(Collections.singletonList(SelectField.builder().entity("unknown").field("x").build()))
                .build();

        assertThat(validationService.validate(request)).isNotEmpty();
    }

    @Test
    void invalidComparatorForTypeReturnsError() {
        QueryRequest request = QueryRequest.builder()
                .select(Collections.singletonList(SelectField.builder().entity("transaction").field("amount").build()))
                .filters(FilterNode.builder().entity("transaction").field("amount").comparator("like").value("100").build())
                .build();

        assertThat(validationService.validate(request))
                .anyMatch(m -> m.contains("not valid"));
    }

    private MetadataCache cache() {
        Map<String, FieldMetadata> txFields = new LinkedHashMap<>();
        txFields.put("txnDate", FieldMetadata.builder().fieldName("txnDate").columnName("TXN_DATE").dataType("DATE").selectable(true).filterable(true).build());
        txFields.put("status", FieldMetadata.builder().fieldName("status").columnName("STATUS").dataType("STRING").selectable(true).filterable(true).build());
        txFields.put("amount", FieldMetadata.builder().fieldName("amount").columnName("AMOUNT").dataType("NUMBER").selectable(true).filterable(true).build());

        Map<String, FieldMetadata> iFields = new LinkedHashMap<>();
        iFields.put("ticker", FieldMetadata.builder().fieldName("ticker").columnName("TICKER").dataType("STRING").selectable(true).filterable(true).build());

        Map<String, EntityMetadata> entities = new LinkedHashMap<>();
        entities.put("transaction", EntityMetadata.builder().alias("transaction").sqlAlias("t").tableName("TRANSACTION").fields(txFields).build());
        entities.put("instrument", EntityMetadata.builder().alias("instrument").sqlAlias("i").tableName("INSTRUMENT").fields(iFields).build());

        Map<String, List<ComparatorMetadata>> comparators = new LinkedHashMap<>();
        comparators.put("STRING", Arrays.asList(
                ComparatorMetadata.builder().alias("equals").operator("=").needsValue(true).build(),
                ComparatorMetadata.builder().alias("like").operator("LIKE").needsValue(true).build()));
        comparators.put("NUMBER", Collections.singletonList(
                ComparatorMetadata.builder().alias("greaterThan").operator(">").needsValue(true).build()));
        comparators.put("DATE", Collections.singletonList(
                ComparatorMetadata.builder().alias("equals").operator("=").needsValue(true).build()));

        return MetadataCache.builder()
                .entities(entities)
                .comparators(comparators)
                .relationships(Collections.emptyMap())
                .build();
    }
}
