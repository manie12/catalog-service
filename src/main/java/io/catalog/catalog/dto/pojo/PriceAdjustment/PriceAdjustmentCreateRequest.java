package io.catalog.catalog.dto.pojo.PriceAdjustment;

import io.catalog.catalog.datatype.AdjustmentType;
import io.catalog.catalog.datatype.AdjustmentValueType;
import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PriceAdjustmentCreateRequest {
    @Size(max = 50) private String requestId;
    @NotNull private UUID priceRuleId;
    @NotNull private AdjustmentType adjustmentType;
    @NotNull private AdjustmentValueType valueType;
    @NotNull @DecimalMin("0.0") private BigDecimal adjustmentValue;
    @Size(max = 100) private String adjustmentName;
    @Size(max = 50) private String reasonCode;
    private String conditionExpression;
    @Min(0) @Max(9999) private Integer priority;
    @Future private OffsetDateTime effectiveFrom;
    @Future private OffsetDateTime effectiveTo;
    private RecordStatus status;
}
