package io.catalog.catalog.dto.pojo.ProductContent;

import io.catalog.catalog.datatype.ContentType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class ProductContentCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotNull(message = "Scope type is required")
    private ProductScopeType scopeType;

    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;

    @NotNull(message = "Content type is required")
    private ContentType contentType;

    @NotBlank(message = "Language code is required")
    @Size(max = 10, message = "Language code must not exceed 10 characters")
    private String languageCode;

    private UUID channelId;

    @NotBlank(message = "Content title is required")
    @Size(max = 255, message = "Content title must not exceed 255 characters")
    private String title;

    @Size(max = 255, message = "Content subtitle must not exceed 255 characters")
    private String subtitle;

    @Size(max = 500, message = "Short description must not exceed 500 characters")
    private String shortDescription;

    private String longDescription;

    @Size(max = 255, message = "SEO title must not exceed 255 characters")
    private String seoTitle;

    @Size(max = 500, message = "SEO description must not exceed 500 characters")
    private String seoDescription;

    @Future(message = "Effective from date must be in the future")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;

    private RecordStatus status;

    @Min(value = 0, message = "Sort order must be zero or greater")
    @Max(value = 9999, message = "Sort order must not exceed 9999")
    private Integer sortOrder;
}
