package io.catalog.catalog.dto.pojo.ProductVariant;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class ProductVariantCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotNull(message = "Product ID is required")
    private UUID productId;

    @NotBlank(message = "Variant code is required")
    @Size(min = 2, max = 50, message = "Variant code must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Variant code must contain only alphanumeric characters, hyphens, or underscores")
    private String code;

    @NotBlank(message = "Variant name is required")
    @Size(min = 2, max = 100, message = "Variant name must be between 2 and 100 characters")
    private String name;

    @Size(max = 100, message = "SKU must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]*$", message = "SKU must contain only alphanumeric characters, hyphens, or underscores")
    private String sku;

    @Min(value = 0, message = "Sort order must be zero or greater")
    @Max(value = 9999, message = "Sort order must not exceed 9999")
    private Integer sortOrder;

    private RecordStatus status;

    private Boolean isDefault;

    private Boolean isActive;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;

    @Min(value = 1, message = "Version number must be at least 1")
    @Max(value = 9999, message = "Version number must not exceed 9999")
    private Integer versionNo;
}
