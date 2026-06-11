package com.vmetrix.querymanager.engine;

import com.vmetrix.querymanager.model.metadata.ComparatorMetadata;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.FieldMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.request.FilterNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class FilterProcessorTest {

    private FilterProcessor processor;
    private MetadataCache cache;

    @BeforeEach
    void setUp() {
        processor = new FilterProcessor();
        cache = testCache();
    }

    @Test
    void buildsSimpleCondition() {
        FilterNode node = FilterNode.builder()
                .entity("transaction")
                .field("amount")
                .comparator("greaterThan")
                .value(1000)
                .build();

        Map<String, Object> params = new LinkedHashMap<>();
        String sql = processor.process(node, cache, new AtomicInteger(0), params);

        assertThat(sql).isEqualTo("t.AMOUNT > :p1");
        assertThat(params.get("p1")).isEqualTo(new BigDecimal("1000"));
    }

    @Test
    void buildsInCondition() {
        FilterNode node = FilterNode.builder()
                .entity("transaction")
                .field("status")
                .comparator("in")
                .value(Arrays.asList("SETTLED", "PENDING"))
                .build();

        Map<String, Object> params = new LinkedHashMap<>();
        String sql = processor.process(node, cache, new AtomicInteger(0), params);

        assertThat(sql).isEqualTo("t.STATUS IN (:p1, :p2)");
        assertThat(params).containsEntry("p1", "SETTLED").containsEntry("p2", "PENDING");
    }

    @Test
    void buildsNestedGroup() {
        FilterNode root = FilterNode.builder()
                .operator("AND")
                .conditions(Arrays.asList(
                        FilterNode.builder().entity("transaction").field("status").comparator("equals").value("SETTLED").build(),
                        FilterNode.builder().entity("instrument").field("assetClass").comparator("equals").value("FIXED_INCOME").build()
                ))
                .build();

        Map<String, Object> params = new LinkedHashMap<>();
        String sql = processor.process(root, cache, new AtomicInteger(0), params);

        assertThat(sql).isEqualTo("(t.STATUS = :p1 AND i.ASSET_CLASS = :p2)");
        assertThat(params).hasSize(2);
    }

    private MetadataCache testCache() {
        Map<String, FieldMetadata> txFields = new LinkedHashMap<>();
        txFields.put("amount", FieldMetadata.builder().fieldName("amount").columnName("AMOUNT").dataType("NUMBER").build());
        txFields.put("status", FieldMetadata.builder().fieldName("status").columnName("STATUS").dataType("STRING").build());
        EntityMetadata tx = EntityMetadata.builder().alias("transaction").sqlAlias("t").tableName("TRANSACTION").fields(txFields).build();

        Map<String, FieldMetadata> insFields = new LinkedHashMap<>();
        insFields.put("assetClass", FieldMetadata.builder().fieldName("assetClass").columnName("ASSET_CLASS").dataType("STRING").build());
        EntityMetadata ins = EntityMetadata.builder().alias("instrument").sqlAlias("i").tableName("INSTRUMENT").fields(insFields).build();

        Map<String, List<ComparatorMetadata>> comps = new LinkedHashMap<>();
        comps.put("NUMBER", Collections.singletonList(
                ComparatorMetadata.builder().alias("greaterThan").operator(">").needsValue(true).multiValue(false).build()));
        comps.put("STRING", Arrays.asList(
                ComparatorMetadata.builder().alias("equals").operator("=").needsValue(true).multiValue(false).build(),
                ComparatorMetadata.builder().alias("in").operator("IN").needsValue(true).multiValue(true).build()));

        Map<String, EntityMetadata> entities = new LinkedHashMap<>();
        entities.put("transaction", tx);
        entities.put("instrument", ins);

        return MetadataCache.builder().entities(entities).relationships(Collections.emptyMap()).comparators(comps).build();
    }
}
