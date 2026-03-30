package io.catalog.catalog.model;

import io.catalog.catalog.datatype.AvailabilityMode;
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
@Table("availability_policies")
public class AvailabilityPolicyEntity {
    @Id
    private UUID id;

    private String code;
    private String name;

    @Column("availability_mode")
    private AvailabilityMode availabilityMode;

    private String description;

    @Column("source_domain")
    private String sourceDomain;

    @Column("source_reference")
    private String sourceReference;

    @Column("sale_start_at")
    private OffsetDateTime saleStartAt;

    @Column("sale_end_at")
    private OffsetDateTime saleEndAt;

    @Column("usage_start_at")
    private OffsetDateTime usageStartAt;

    @Column("usage_end_at")
    private OffsetDateTime usageEndAt;

    @Column("condition_expression")
    private String conditionExpression;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}