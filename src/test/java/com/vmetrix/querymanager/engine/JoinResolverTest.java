package com.vmetrix.querymanager.engine;

import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.metadata.RelationshipMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JoinResolverTest {

    private JoinResolver resolver;
    private MetadataCache cache;

    @BeforeEach
    void setup() {
        resolver = new JoinResolver();
        cache = testCache();
    }

    @Test
    void resolvesDirectJoin() {
        List<JoinResolver.JoinClause> joins = resolver.resolve(
                Arrays.asList("transaction", "instrument"), cache);

        assertThat(joins).hasSize(1);
        assertThat(joins.get(0).toSql(cache))
                .contains("LEFT JOIN INSTRUMENT i")
                .contains("t.INSTRUMENT_ID = i.INSTRUMENT_ID");
    }

    @Test
    void resolvesJoinChain() {
        List<JoinResolver.JoinClause> joins = resolver.resolve(
                Arrays.asList("transaction", "issuer"), cache);

        assertThat(joins).hasSize(2);
        assertThat(joins.get(0).getEntityAlias()).isEqualTo("instrument");
        assertThat(joins.get(1).getEntityAlias()).isEqualTo("issuer");
    }

    @Test
    void throwsWhenNoPathExists() {
        assertThatThrownBy(() -> resolver.resolve(Arrays.asList("party", "issuer"), cache))
                .hasMessageContaining("No relationship path found");
    }

    private MetadataCache testCache() {
        EntityMetadata t = EntityMetadata.builder().alias("transaction").sqlAlias("t").tableName("TRANSACTION").build();
        EntityMetadata i = EntityMetadata.builder().alias("instrument").sqlAlias("i").tableName("INSTRUMENT").build();
        EntityMetadata cp = EntityMetadata.builder().alias("counterparty").sqlAlias("cp").tableName("PARTY").build();
        EntityMetadata iss = EntityMetadata.builder().alias("issuer").sqlAlias("iss").tableName("PARTY").build();
        EntityMetadata p = EntityMetadata.builder().alias("party").sqlAlias("p").tableName("PARTY").build();

        RelationshipMetadata r1 = RelationshipMetadata.builder()
                .fromEntityAlias("transaction").toEntityAlias("instrument")
                .fromColumn("INSTRUMENT_ID").toColumn("INSTRUMENT_ID").joinType("LEFT").build();
        RelationshipMetadata r2 = RelationshipMetadata.builder()
                .fromEntityAlias("transaction").toEntityAlias("counterparty")
                .fromColumn("COUNTERPARTY_ID").toColumn("PARTY_ID").joinType("LEFT").build();
        RelationshipMetadata r3 = RelationshipMetadata.builder()
                .fromEntityAlias("instrument").toEntityAlias("issuer")
                .fromColumn("ISSUER_ID").toColumn("PARTY_ID").joinType("LEFT").build();

        Map<String, EntityMetadata> entities = new LinkedHashMap<>();
        entities.put("transaction", t);
        entities.put("instrument", i);
        entities.put("counterparty", cp);
        entities.put("issuer", iss);
        entities.put("party", p);

        Map<String, List<RelationshipMetadata>> rel = new HashMap<>();
        rel.put("transaction", Arrays.asList(r1, r2));
        rel.put("instrument", Arrays.asList(r1, r3));
        rel.put("counterparty", Collections.singletonList(r2));
        rel.put("issuer", Collections.singletonList(r3));

        return MetadataCache.builder().entities(entities).relationships(rel).comparators(Collections.emptyMap()).build();
    }
}
