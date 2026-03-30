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
@Table("price_lists")
public class PriceListEntity {
    @Id
    private UUID id;

    private String code;
    private String name;

    @Column("channel_id")
    private UUID channelId;

    @Column("market_segment_id")
    private UUID marketSegmentId;

    @Column("currency_code")
    private String currencyCode;

    private RecordStatus status;
    private Integer priority;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    private String notes;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}