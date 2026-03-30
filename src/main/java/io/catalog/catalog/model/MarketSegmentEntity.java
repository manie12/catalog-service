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
@Table("market_segments")
public class MarketSegmentEntity {
    @Id
    private UUID id;

    private String code;
    private String name;
    private String description;
    private RecordStatus status;

    @Column("sort_order")
    private Integer sortOrder;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}