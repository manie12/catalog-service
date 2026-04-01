package io.catalog.catalog.dto.pojo.AvailabilityPolicy;

import io.catalog.catalog.datatype.AvailabilityMode;
import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AvailabilityPolicyCreateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 50) @Pattern(regexp = "^[a-zA-Z0-9_-]+$") private String code;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @NotNull private AvailabilityMode availabilityMode;
    @Size(max = 255) private String description;
    @Size(max = 100) private String sourceDomain;
    @Size(max = 255) private String sourceReference;
    @Future private OffsetDateTime saleStartAt;
    @Future private OffsetDateTime saleEndAt;
    @Future private OffsetDateTime usageStartAt;
    @Future private OffsetDateTime usageEndAt;
    private String conditionExpression;
    private RecordStatus status;
}
