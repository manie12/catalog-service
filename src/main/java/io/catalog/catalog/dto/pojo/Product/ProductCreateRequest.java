package io.catalog.catalog.dto.pojo.Product;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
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
public class ProductCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotBlank(message = "Product code is required")
    @Size(min = 2, max = 50, message = "Product code must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Product code must contain only alphanumeric characters, hyphens, or underscores")
    private String code;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @NotNull(message = "Product type is required")
    private UUID productTypeId;

    private UUID parentProductId;

    @NotNull(message = "Product status is required")
    private RecordStatus status;

    @NotNull(message = "isActive flag is required")
    private Boolean isActive;

    @NotNull(message = "isSellable flag is required")
    private Boolean isSellable;

    @NotNull(message = "isBundle flag is required")
    private Boolean isBundle;

    @NotNull(message = "isVariantOnly flag is required")
    private Boolean isVariantOnly;

    @NotNull(message = "Effective from date is required")
    @PastOrPresent(message = "Effective from date must be in the past or present")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;

    @Size(max = 100, message = "Owner domain must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]*$", message = "Owner domain must contain only valid domain characters")
    private String ownerDomain;

    @Size(max = 50, message = "Fulfillment mode must not exceed 50 characters")
    private String fulfillmentMode;

    @Min(value = 1, message = "Version number must be at least 1")
    @Max(value = 9999, message = "Version number must not exceed 9999")
    private Integer versionNo;
}
