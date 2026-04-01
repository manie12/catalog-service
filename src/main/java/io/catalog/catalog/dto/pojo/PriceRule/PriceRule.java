package io.catalog.catalog.dto.pojo.PriceRule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.PriceRuleType;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceRule {
    private UUID priceListId;
    private UUID offerId;
    private UUID productId;
    private UUID productVariantId;
    private PriceRuleType ruleType;
    private String ruleName;
    private BigDecimal basePrice;
    private Integer minQuantity;
    private Integer maxQuantity;
    private OffsetDateTime saleStartAt;
    private OffsetDateTime saleEndAt;
    private OffsetDateTime usageStartAt;
    private OffsetDateTime usageEndAt;
    private String dayOfWeekMask;
    private Integer priority;
    private Boolean stopFurtherProcessing;
    private String conditionExpression;
    private String notes;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
