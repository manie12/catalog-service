package io.catalog.catalog.dto.pojo.EligibilityRule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityRule {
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
