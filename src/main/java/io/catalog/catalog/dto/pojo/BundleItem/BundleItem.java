package io.catalog.catalog.dto.pojo.BundleItem;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.BundleItemMode;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BundleItem {
    private UUID bundleId;
    private UUID childProductId;
    private UUID childVariantId;
    private BundleItemMode itemMode;
    private BigDecimal quantity;
    private Integer sortOrder;
    private Boolean isPriceIncluded;
    private OffsetDateTime createdAt;
}
