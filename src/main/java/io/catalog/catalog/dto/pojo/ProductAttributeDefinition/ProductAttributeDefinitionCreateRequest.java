package io.catalog.catalog.dto.pojo.ProductAttributeDefinition;

import io.catalog.catalog.datatype.AttributeDataType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeDefinitionCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotBlank(message = "Attribute definition code is required")
    @Size(min = 2, max = 50, message = "Attribute definition code must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Attribute definition code must contain only alphanumeric characters, hyphens, or underscores")
    private String code;

    @NotBlank(message = "Attribute definition name is required")
    @Size(min = 2, max = 100, message = "Attribute definition name must be between 2 and 100 characters")
    private String name;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotNull(message = "Attribute data type is required")
    private AttributeDataType dataType;

    @NotNull(message = "Attribute scope (applies to) is required")
    private ProductScopeType appliesTo;

    private Boolean isRequired;
    private Boolean isFilterable;
    private Boolean isSearchable;
    private RecordStatus status;
}
