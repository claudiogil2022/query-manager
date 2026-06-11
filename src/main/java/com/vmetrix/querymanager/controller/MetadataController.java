package com.vmetrix.querymanager.controller;

import com.vmetrix.querymanager.model.metadata.ComparatorMetadata;
import com.vmetrix.querymanager.model.metadata.EntityMetadata;
import com.vmetrix.querymanager.model.metadata.FieldMetadata;
import com.vmetrix.querymanager.model.metadata.MetadataCache;
import com.vmetrix.querymanager.model.metadata.RelationshipMetadata;
import com.vmetrix.querymanager.model.response.MetadataEntityResponse;
import com.vmetrix.querymanager.model.response.MetadataFieldResponse;
import com.vmetrix.querymanager.model.response.MetadataRelationResponse;
import com.vmetrix.querymanager.model.response.MetadataReloadResponse;
import com.vmetrix.querymanager.service.MetadataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/metadata")
@Tag(name = "Metadata", description = "Metadata discovery and cache management")
public class MetadataController {

    private final MetadataService metadataService;

    public MetadataController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @GetMapping("/entities")
    @Operation(summary = "List entities", description = "Returns available entities with fields and relationships")
    public ResponseEntity<List<MetadataEntityResponse>> entities() {
        MetadataCache cache = metadataService.getCache();
        List<MetadataEntityResponse> payload = new ArrayList<>();

        for (EntityMetadata entity : cache.getEntities().values()) {
            List<MetadataFieldResponse> fields = entity.getFields().values().stream()
                    .map(this::toFieldResponse)
                    .sorted(Comparator.comparing(MetadataFieldResponse::getName))
                    .collect(Collectors.toList());

            List<MetadataRelationResponse> relations = cache.getRelationships()
                    .getOrDefault(entity.getAlias(), Collections.<RelationshipMetadata>emptyList())
                    .stream()
                    .map(rel -> toRelationResponse(entity.getAlias(), rel))
                    .collect(Collectors.toList());

            payload.add(MetadataEntityResponse.builder()
                    .entity(entity.getAlias())
                    .physicalTable(entity.getTableName())
                    .alias(entity.getSqlAlias())
                    .fields(fields)
                    .relations(relations)
                    .build());
        }

        return ResponseEntity.ok(payload);
    }

    @GetMapping("/comparators")
    @Operation(summary = "List comparators", description = "Returns valid comparators grouped by data type")
    public ResponseEntity<Map<String, List<String>>> comparators() {
        MetadataCache cache = metadataService.getCache();
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (Map.Entry<String, List<ComparatorMetadata>> e : cache.getComparators().entrySet()) {
            out.put(e.getKey().toLowerCase(), e.getValue().stream()
                    .map(ComparatorMetadata::getAlias)
                    .collect(Collectors.toList()));
        }
        return ResponseEntity.ok(out);
    }

    @PostMapping("/reload")
    @Operation(summary = "Reload metadata", description = "Reloads metadata from META_* tables")
    public ResponseEntity<MetadataReloadResponse> reload() {
        MetadataCache fresh = metadataService.reload();
        int relCount = fresh.getRelationships().values().stream().mapToInt(List::size).sum() / 2;

        return ResponseEntity.ok(MetadataReloadResponse.builder()
                .success(true)
                .message("Metadata reloaded successfully")
                .entityCount(fresh.getEntities().size())
                .relationshipCount(relCount)
                .comparatorCount(fresh.getComparators().values().stream().mapToInt(List::size).sum())
                .build());
    }

    private MetadataFieldResponse toFieldResponse(FieldMetadata field) {
        return MetadataFieldResponse.builder()
                .name(field.getFieldName())
                .physicalName(field.getColumnName())
                .type(field.getDataType().toLowerCase())
                .primaryKey(field.isPrimaryKey())
                .filterable(field.isFilterable())
                .selectable(field.isSelectable())
                .build();
    }

    private MetadataRelationResponse toRelationResponse(String entityAlias, RelationshipMetadata rel) {
        boolean sourceIsFrom = entityAlias.equals(rel.getFromEntityAlias());
        return MetadataRelationResponse.builder()
                .alias(rel.getOtherEntity(entityAlias))
                .targetEntity(rel.getOtherEntity(entityAlias))
                .joinType(rel.getJoinType())
                .sourceField(sourceIsFrom ? rel.getFromColumn() : rel.getToColumn())
                .targetField(sourceIsFrom ? rel.getToColumn() : rel.getFromColumn())
                .build();
    }
}
