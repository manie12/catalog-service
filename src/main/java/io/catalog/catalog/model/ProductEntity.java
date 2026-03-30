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
@Table("products")
public class ProductEntity {
    @Id
    private UUID id;

    private String code;
    private String name;

    @Column("product_type_id")
    private UUID productTypeId;

    @Column("parent_product_id")
    private UUID parentProductId;

    private RecordStatus status;

    @Column("is_active")
    private Boolean isActive;

    @Column("is_sellable")
    private Boolean isSellable;

    @Column("is_bundle")
    private Boolean isBundle;

    @Column("is_variant_only")
    private Boolean isVariantOnly;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    @Column("owner_domain")
    private String ownerDomain;

    @Column("fulfillment_mode")
    private String fulfillmentMode;

    @Column("version_no")
    private Integer versionNo;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}