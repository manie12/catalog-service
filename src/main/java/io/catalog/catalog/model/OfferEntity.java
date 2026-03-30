package io.catalog.catalog.model;

import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("offers")
public class OfferEntity {
    @Id
    private UUID id;

    private String code;
    private String name;

    @Column("product_id")
    private UUID productId;

    @Column("product_variant_id")
    private UUID productVariantId;

    @Column("channel_id")
    private UUID channelId;

    @Column("market_segment_id")
    private UUID marketSegmentId;

    private RecordStatus status;

    @Column("is_active")
    private Boolean isActive;

    @Column("is_sellable")
    private Boolean isSellable;

    @Column("sales_start_at")
    private OffsetDateTime salesStartAt;

    @Column("sales_end_at")
    private OffsetDateTime salesEndAt;

    @Column("usage_start_at")
    private OffsetDateTime usageStartAt;

    @Column("usage_end_at")
    private OffsetDateTime usageEndAt;

    @Column("min_quantity")
    private Integer minQuantity;

    @Column("max_quantity")
    private Integer maxQuantity;

    @Column("currency_code")
    private String currencyCode;

    private Integer priority;

    @Column("external_reference")
    private String externalReference;

    private String notes;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}