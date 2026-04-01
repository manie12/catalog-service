package io.catalog.catalog.dto.pojo.PriceAdjustment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.AdjustmentType;
import io.catalog.catalog.datatype.AdjustmentValueType;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceAdjustment {
    private UUID priceRuleId;
    private AdjustmentType adjustmentType;
    private AdjustmentValueType valueType;
    private BigDecimal adjustmentValue;
    private String adjustmentName;
    private String reasonCode;
    private String conditionExpression;
    private Integer priority;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
