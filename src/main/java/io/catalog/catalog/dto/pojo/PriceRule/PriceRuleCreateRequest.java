package io.catalog.catalog.dto.pojo.PriceRule;

import io.catalog.catalog.datatype.PriceRuleType;
import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PriceRuleCreateRequest {
    @Size(max = 50) private String requestId;
    @NotNull private UUID priceListId;
    private UUID offerId;
    private UUID productId;
    private UUID productVariantId;
    @NotNull private PriceRuleType ruleType;
    @Size(max = 100) private String ruleName;
    @NotNull @DecimalMin("0.0") private BigDecimal basePrice;
    @Min(1) private Integer minQuantity;
    @Min(1) private Integer maxQuantity;
    @Future private OffsetDateTime saleStartAt;
    @Future private OffsetDateTime saleEndAt;
    @Future private OffsetDateTime usageStartAt;
    @Future private OffsetDateTime usageEndAt;
    @Size(max = 50) private String dayOfWeekMask;
    @Min(0) @Max(9999) private Integer priority;
    private Boolean stopFurtherProcessing;
    private String conditionExpression;
    @Size(max = 1000) private String notes;
    private RecordStatus status;
}
