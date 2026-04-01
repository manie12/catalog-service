package io.catalog.catalog.dto.pojo.Product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private String code;
    private String name;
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
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
