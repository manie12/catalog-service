package io.catalog.catalog.dto.pojo.EligibilityRule;

import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.OffsetDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EligibilityRuleUpdateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @Size(max = 255) private String description;
    private EligibilityOperator operator;
    @Size(max = 500) private String comparisonValue;
    @Min(0) @Max(9999) private Integer priority;
    private RecordStatus status;
    @Future private OffsetDateTime effectiveFrom;
    @Future private OffsetDateTime effectiveTo;
}
