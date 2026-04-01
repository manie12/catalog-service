package io.catalog.catalog.dto.pojo.ProductMedia;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.MediaType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductMedia {
    private ProductScopeType scopeType;
    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;
    private MediaType mediaType;
    private UUID channelId;
    private String languageCode;
    private String assetUrl;
    private String altText;
    private String title;
    private String mimeType;
    private Integer sortOrder;
    private Boolean isPrimary;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
