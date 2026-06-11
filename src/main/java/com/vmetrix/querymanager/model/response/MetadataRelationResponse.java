package com.vmetrix.querymanager.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataRelationResponse {
    private String alias;
    private String targetEntity;
    private String joinType;
    private String sourceField;
    private String targetField;
}

