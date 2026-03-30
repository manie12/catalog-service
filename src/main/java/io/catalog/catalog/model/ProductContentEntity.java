package io.catalog.catalog.model;

import io.catalog.catalog.datatype.ContentType;
import io.catalog.catalog.datatype.ProductScopeType;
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
@Table("product_contents")
public class ProductContentEntity {
    @Id
    private UUID id;

    @Column("scope_type")
    private ProductScopeType scopeType;

    @Column("product_id")
    private UUID productId;

    @Column("product_variant_id")
    private UUID productVariantId;

    @Column("offer_id")
    private UUID offerId;

    @Column("content_type")
    private ContentType contentType;

    @Column("language_code")
    private String languageCode;

    @Column("channel_id")
    private UUID channelId;

    private String title;
    private String subtitle;

    @Column("short_description")
    private String shortDescription;

    @Column("long_description")
    private String longDescription;

    @Column("seo_title")
    private String seoTitle;

    @Column("seo_description")
    private String seoDescription;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    private RecordStatus status;

    @Column("sort_order")
    private Integer sortOrder;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}