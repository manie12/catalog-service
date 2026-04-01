package io.catalog.catalog.dto.pojo.ProductEligibilityAssignment;

import io.catalog.catalog.datatype.ProductScopeType;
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
public class ProductEligibilityAssignmentResponse {
    private UUID id;
    private ProductScopeType scopeType;
    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;
    private UUID eligibilityRuleId;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private OffsetDateTime createdAt;
}
