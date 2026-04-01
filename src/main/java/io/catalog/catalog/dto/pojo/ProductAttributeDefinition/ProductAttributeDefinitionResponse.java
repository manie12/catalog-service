package io.catalog.catalog.dto.pojo.ProductAttributeDefinition;

import io.catalog.catalog.datatype.AttributeDataType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeDefinitionResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private AttributeDataType dataType;
    private ProductScopeType appliesTo;
    private Boolean isRequired;
    private Boolean isFilterable;
    private Boolean isSearchable;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
