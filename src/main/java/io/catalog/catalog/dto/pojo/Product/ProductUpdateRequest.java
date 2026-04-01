package io.catalog.catalog.dto.pojo.Product;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ProductUpdateRequest {
    private String requestId;

    @NotBlank(message = "Product code is required")
    private String code;

    @NotBlank(message = "Product name is required")
    private String name;

    @NotNull(message = "Product type is required")
    private UUID productTypeId;

    private UUID parentProductId;
    private RecordStatus status;
    private Boolean isActive;
    private Boolean isSellable;
    private Boolean isBundle;
    private Boolean isVariantOnly;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private String ownerDomain;
    private String fulfillmentMode;
    private Integer versionNo;
}
