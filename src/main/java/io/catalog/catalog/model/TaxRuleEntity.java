package io.catalog.catalog.model;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;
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
@Table("tax_rules")
public class TaxRuleEntity {
    @Id
    private UUID id;

    private String code;
    private String name;

    @Column("tax_class_id")
    private UUID taxClassId;

    @Column("country_code")
    private String countryCode;

    @Column("region_code")
    private String regionCode;

    @Column("city_code")
    private String cityCode;

    @Column("tax_rate")
    private BigDecimal taxRate;

    @Column("application_mode")
    private TaxApplicationMode applicationMode;

    @Column("channel_id")
    private UUID channelId;

    @Column("market_segment_id")
    private UUID marketSegmentId;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    private Integer priority;

    @Column("condition_expression")
    private String conditionExpression;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}