package com.vmetrix.querymanager.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataReloadResponse {

    private boolean success;
    private String message;
    private int entityCount;
    private int relationshipCount;
    private int comparatorCount;

    @Builder.Default
    private LocalDateTime reloadedAt = LocalDateTime.now();
}

