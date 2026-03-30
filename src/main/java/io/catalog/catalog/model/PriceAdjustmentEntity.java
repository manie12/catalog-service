package io.catalog.catalog.model;

import io.catalog.catalog.datatype.AdjustmentType;
import io.catalog.catalog.datatype.AdjustmentValueType;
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
@Table("price_adjustments")
public class PriceAdjustmentEntity {
    @Id
    private UUID id;

    @Column("price_rule_id")
    private UUID priceRuleId;

    @Column("adjustment_type")
    private AdjustmentType adjustmentType;

    @Column("value_type")
    private AdjustmentValueType valueType;

    @Column("adjustment_value")
    private BigDecimal adjustmentValue;

    @Column("adjustment_name")
    private String adjustmentName;

    @Column("reason_code")
    private String reasonCode;

    @Column("condition_expression")
    private String conditionExpression;

    private Integer priority;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}