package io.catalog.catalog.model;

import io.catalog.catalog.datatype.BundleItemMode;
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
@Table("bundle_items")
public class BundleItemEntity {
    @Id
    private UUID id;

    @Column("bundle_id")
    private UUID bundleId;

    @Column("child_product_id")
    private UUID childProductId;

    @Column("child_variant_id")
    private UUID childVariantId;

    @Column("item_mode")
    private BundleItemMode itemMode;

    private BigDecimal quantity;

    @Column("sort_order")
    private Integer sortOrder;

    @Column("is_price_included")
    private Boolean isPriceIncluded;

    @Column("created_at")
    private OffsetDateTime createdAt;
}