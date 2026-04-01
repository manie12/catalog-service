package io.catalog.catalog.dto.pojo.ProductEligibilityAssignment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEligibilityAssignmentUpdateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @Future(message = "Effective from date must be in the future")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;
}
