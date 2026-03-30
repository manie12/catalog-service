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
@Table("bundles")
public class BundleEntity {
    @Id
    private UUID id;

    @Column("bundle_product_id")
    private UUID bundleProductId;

    @Column("pricing_strategy")
    private String pricingStrategy;

    @Column("fulfillment_strategy")
    private String fulfillmentStrategy;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}