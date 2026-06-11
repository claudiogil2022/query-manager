package com.vmetrix.querymanager.model.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationshipMetadata {

    private Long relationshipId;
    private String fromEntityAlias;
    private String toEntityAlias;

    /** Column in the FROM entity table */
    private String fromColumn;

    /** Column in the TO entity table */
    private String toColumn;

    /** JOIN type: INNER | LEFT | RIGHT */
    private String joinType;

    public String getOtherEntity(String entityAlias) {
        if (fromEntityAlias.equals(entityAlias)) {
            return toEntityAlias;
        }
        if (toEntityAlias.equals(entityAlias)) {
            return fromEntityAlias;
        }
        throw new IllegalArgumentException(
                "Entity '" + entityAlias + "' is not part of this relationship");
    }

    /**
     * Builds the ON clause using metadata SQL aliases.
     *
     * @param childEntityAlias  entity being joined now
     * @param parentEntityAlias entity already present in FROM/JOIN chain
     */
    public String buildJoinCondition(String childEntityAlias, String parentEntityAlias, MetadataCache cache) {
        EntityMetadata child = cache.getEntities().get(childEntityAlias);
        EntityMetadata parent = cache.getEntities().get(parentEntityAlias);
        if (child == null || parent == null) {
            throw new IllegalArgumentException("Unknown entity in relationship join condition");
        }

        String childSql = child.getSqlAlias();
        String parentSql = parent.getSqlAlias();

        if (fromEntityAlias.equals(parentEntityAlias) && toEntityAlias.equals(childEntityAlias)) {
            return parentSql + "." + fromColumn + " = " + childSql + "." + toColumn;
        }
        if (toEntityAlias.equals(parentEntityAlias) && fromEntityAlias.equals(childEntityAlias)) {
            return parentSql + "." + toColumn + " = " + childSql + "." + fromColumn;
        }

        throw new IllegalArgumentException("Invalid relationship direction for aliases "
                + childEntityAlias + " and " + parentEntityAlias);
    }
}
