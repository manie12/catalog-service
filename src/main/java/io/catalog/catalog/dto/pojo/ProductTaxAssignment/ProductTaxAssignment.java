package io.catalog.catalog.dto.pojo.ProductTaxAssignment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.ProductScopeType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTaxAssignment {
    private ProductScopeType scopeType;
    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;
    private UUID taxClassId;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private OffsetDateTime createdAt;
}
