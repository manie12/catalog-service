package io.catalog.catalog.dto.pojo.ProductVariant;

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
public class ProductVariant {
    private UUID productId;
    private String code;
    private String name;
    private String sku;
    private Integer sortOrder;
    private RecordStatus status;
    private Boolean isDefault;
    private Boolean isActive;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private Integer versionNo;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
