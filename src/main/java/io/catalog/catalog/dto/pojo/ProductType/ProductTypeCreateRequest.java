package io.catalog.catalog.dto.pojo.ProductType;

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
public class ProductTypeCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotBlank(message = "Product type code is required")
    @Size(min = 2, max = 50, message = "Product type code must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Product type code must contain only alphanumeric characters, hyphens, or underscores")
    private String code;

    @NotBlank(message = "Product type name is required")
    @Size(min = 2, max = 100, message = "Product type name must be between 2 and 100 characters")
    private String name;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotNull(message = "requiresVariant flag is required")
    private Boolean requiresVariant;

    @NotNull(message = "supportsBundles flag is required")
    private Boolean supportsBundles;

    @NotNull(message = "supportsPricing flag is required")
    private Boolean supportsPricing;

    @NotNull(message = "supportsTax flag is required")
    private Boolean supportsTax;

    @NotNull(message = "supportsContent flag is required")
    private Boolean supportsContent;

    private RecordStatus status;
}
