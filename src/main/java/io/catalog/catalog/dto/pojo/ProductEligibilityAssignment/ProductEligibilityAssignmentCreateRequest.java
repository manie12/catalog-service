package io.catalog.catalog.dto.pojo.ProductEligibilityAssignment;

import io.catalog.catalog.datatype.ProductScopeType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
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
public class ProductEligibilityAssignmentCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotNull(message = "Scope type is required")
    private ProductScopeType scopeType;

    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;

    @NotNull(message = "Eligibility rule ID is required")
    private UUID eligibilityRuleId;

    @Future(message = "Effective from date must be in the future")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;
}
