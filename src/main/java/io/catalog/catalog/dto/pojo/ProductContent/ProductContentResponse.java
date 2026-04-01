package io.catalog.catalog.dto.pojo.ProductContent;

import io.catalog.catalog.datatype.ContentType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductContentResponse {
    private UUID id;
    private ProductScopeType scopeType;
    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;
    private ContentType contentType;
    private String languageCode;
    private UUID channelId;
    private String title;
    private String subtitle;
    private String shortDescription;
    private String longDescription;
    private String seoTitle;
    private String seoDescription;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private RecordStatus status;
    private Integer sortOrder;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
