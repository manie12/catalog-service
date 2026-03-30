package io.catalog.catalog.model;

import io.catalog.catalog.datatype.MediaType;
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
@Table("product_media")
public class ProductMediaEntity {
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

    @Column("media_type")
    private MediaType mediaType;

    @Column("channel_id")
    private UUID channelId;

    @Column("language_code")
    private String languageCode;

    @Column("asset_url")
    private String assetUrl;

    @Column("alt_text")
    private String altText;

    private String title;

    @Column("mime_type")
    private String mimeType;

    @Column("sort_order")
    private Integer sortOrder;

    @Column("is_primary")
    private Boolean isPrimary;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}