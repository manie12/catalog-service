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
@Table("product_types")
public class ProductTypeEntity {
    @Id
    private UUID id;

    private String code;
    private String name;
    private String description;

    @Column("requires_variant")
    private Boolean requiresVariant;

    @Column("supports_bundles")
    private Boolean supportsBundles;

    @Column("supports_pricing")
    private Boolean supportsPricing;

    @Column("supports_tax")
    private Boolean supportsTax;

    @Column("supports_content")
    private Boolean supportsContent;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}