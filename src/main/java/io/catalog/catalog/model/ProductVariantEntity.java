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
@Table("product_variants")
public class ProductVariantEntity {
    @Id
    private UUID id;

    @Column("product_id")
    private UUID productId;

    private String code;
    private String name;
    private String sku;

    @Column("sort_order")
    private Integer sortOrder;

    private RecordStatus status;

    @Column("is_default")
    private Boolean isDefault;

    @Column("is_active")
    private Boolean isActive;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    @Column("version_no")
    private Integer versionNo;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}