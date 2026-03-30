package io.catalog.catalog.model;

import io.catalog.catalog.datatype.PriceRuleType;
import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("price_rules")
public class PriceRuleEntity {
    @Id
    private UUID id;

    @Column("price_list_id")
    private UUID priceListId;

    @Column("offer_id")
    private UUID offerId;

    @Column("product_id")
    private UUID productId;

    @Column("product_variant_id")
    private UUID productVariantId;

    @Column("rule_type")
    private PriceRuleType ruleType;

    @Column("rule_name")
    private String ruleName;

    @Column("base_price")
    private BigDecimal basePrice;

    @Column("min_quantity")
    private Integer minQuantity;

    @Column("max_quantity")
    private Integer maxQuantity;

    @Column("sale_start_at")
    private OffsetDateTime saleStartAt;

    @Column("sale_end_at")
    private OffsetDateTime saleEndAt;

    @Column("usage_start_at")
    private OffsetDateTime usageStartAt;

    @Column("usage_end_at")
    private OffsetDateTime usageEndAt;

    @Column("day_of_week_mask")
    private String dayOfWeekMask;

    private Integer priority;

    @Column("stop_further_processing")
    private Boolean stopFurtherProcessing;

    @Column("condition_expression")
    private String conditionExpression;

    private String notes;
    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}