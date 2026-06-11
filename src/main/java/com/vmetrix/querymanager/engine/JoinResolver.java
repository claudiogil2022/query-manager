package com.vmetrix.querymanager.engine;

import com.vmetrix.querymanager.exception.QueryValidationException;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.metadata.RelationshipMetadata;
import lombok.Value;

import java.util.*;

/**
 * Determines the minimal set of JOINs required to connect requested entities.
 */
public class JoinResolver {

    @Value
    public static class JoinClause {
        String entityAlias;   // child entity being joined
        String parentAlias;   // parent entity already in query
        RelationshipMetadata relationship;
        String joinType;

        public String toSql(MetadataCache cache) {
            EntityMetadata child = cache.getEntities().get(entityAlias);
            if (child == null) {
                throw new QueryValidationException("Unknown entity in join: " + entityAlias);
            }
            String onCondition = relationship.buildJoinCondition(entityAlias, parentAlias, cache);
            return joinType + " JOIN " + child.getTableName() + " " + child.getSqlAlias() + " ON " + onCondition;
        }
    }

    public List<JoinClause> resolve(List<String> requestedEntities, MetadataCache cache) {
        if (requestedEntities == null || requestedEntities.isEmpty() || requestedEntities.size() == 1) {
            return Collections.emptyList();
        }

        String root = requestedEntities.get(0);
        Map<String, List<RelationshipMetadata>> adjacency = cache.getRelationships();

        Map<String, String> parentEntity = new LinkedHashMap<>();
        Map<String, RelationshipMetadata> parentRel = new LinkedHashMap<>();
        parentEntity.put(root, null);

        Queue<String> queue = new LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            List<RelationshipMetadata> neighbours = adjacency.getOrDefault(current, Collections.emptyList());
            for (RelationshipMetadata rel : neighbours) {
                String neighbour = rel.getOtherEntity(current);
                if (!parentEntity.containsKey(neighbour)) {
                    parentEntity.put(neighbour, current);
                    parentRel.put(neighbour, rel);
                    queue.add(neighbour);
                }
            }
        }

        for (String entity : requestedEntities) {
            if (!parentEntity.containsKey(entity)) {
                throw new QueryValidationException(
                        "No relationship path found from '" + root + "' to '" + entity + "'");
            }
        }

        Set<String> neededSet = new LinkedHashSet<>();
        for (String entity : requestedEntities.subList(1, requestedEntities.size())) {
            String cursor = entity;
            while (cursor != null && !cursor.equals(root)) {
                neededSet.add(cursor);
                cursor = parentEntity.get(cursor);
            }
        }

        List<JoinClause> joins = new ArrayList<>();
        Queue<String> emitQueue = new LinkedList<>();
        emitQueue.add(root);
        Set<String> emitted = new HashSet<>();
        emitted.add(root);

        while (!emitQueue.isEmpty()) {
            String current = emitQueue.poll();
            List<RelationshipMetadata> neighbours = adjacency.getOrDefault(current, Collections.emptyList());
            for (RelationshipMetadata rel : neighbours) {
                String neighbour = rel.getOtherEntity(current);
                if (neededSet.contains(neighbour) && !emitted.contains(neighbour)
                        && current.equals(parentEntity.get(neighbour))) {
                    emitted.add(neighbour);
                    emitQueue.add(neighbour);
                    joins.add(new JoinClause(neighbour, current, rel, rel.getJoinType()));
                }
            }
        }

        return joins;
    }
}
