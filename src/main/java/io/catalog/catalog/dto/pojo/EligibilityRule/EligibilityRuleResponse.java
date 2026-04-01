package io.catalog.catalog.dto.pojo.EligibilityRule;

import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EligibilityRuleResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String factName;
    private EligibilityOperator operator;
    private String comparisonValue;
    private Integer priority;
    private RecordStatus status;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
