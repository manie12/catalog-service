package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ContentType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentResponse;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductContentEntity;
import io.catalog.catalog.repository.ProductContentRepository;
import io.catalog.catalog.service.ProductContentService;
import io.catalog.catalog.util.ProductContentValidator;
import io.catalog.catalog.util.SharedUtils;
import io.r2dbc.spi.Parameters;
import io.r2dbc.spi.R2dbcType;
import io.r2dbc.spi.Row;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductContentServiceImpl implements ProductContentService {

    private final SharedUtils sharedUtils;
    private final ProductContentRepository productContentRepository;
    private final ReactiveTx reactiveTx;
    private final ProductContentValidator productContentValidator;
    private final DatabaseClient db;

    public ProductContentServiceImpl(SharedUtils sharedUtils,
                                     ProductContentRepository productContentRepository,
                                     ReactiveTx reactiveTx,
                                     ProductContentValidator productContentValidator,
                                     DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.productContentRepository = productContentRepository;
        this.reactiveTx = reactiveTx;
        this.productContentValidator = productContentValidator;
        this.db = db;
    }

    @Override
    public Mono<ProductContentResponse> createContent(String requestId, ProductContentCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_REQUEST_REQUIRED));
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return productContentValidator.validateScopeId(request)
                .then(productContentValidator.ensureUniqueContent(request, null))
                .then(Mono.defer(() -> reactiveTx.required(() -> insertContent(request, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createContent] Start requestId={} scopeType={} contentType={} language={}",
                        requestId, request.getScopeType(), request.getContentType(), request.getLanguageCode()))
                .doOnSuccess(resp -> log.info("[createContent] Success requestId={} contentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[createContent] Failed requestId={} scopeType={} error={}",
                        requestId, request.getScopeType(), ex.getMessage(), ex));
    }

    private Mono<ProductContentEntity> insertContent(ProductContentCreateRequest r,
                                                     RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO product_contents
                    (scope_type, product_id, product_variant_id, offer_id,
                     content_type, language_code, channel_id,
                     title, subtitle, short_description, long_description,
                     seo_title, seo_description,
                     effective_from, effective_to,
                     status, sort_order, created_at, updated_at)
                VALUES
                    (CAST(:scopeType AS product_scope_type),
                     :productId, :productVariantId, :offerId,
                     CAST(:contentType AS content_type_enum), :languageCode, :channelId,
                     :title, :subtitle, :shortDescription, :longDescription,
                     :seoTitle, :seoDescription,
                     :effectiveFrom, :effectiveTo,
                     CAST(:status AS record_status), :sortOrder, :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("scopeType", r.getScopeType().name())
                .bind("productId", r.getProductId() != null
                        ? r.getProductId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("productVariantId", r.getProductVariantId() != null
                        ? r.getProductVariantId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("offerId", r.getOfferId() != null
                        ? r.getOfferId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("contentType", r.getContentType().name())
                .bind("languageCode", nvl(sharedUtils.normalizeText(r.getLanguageCode()), "en"))
                .bind("channelId", r.getChannelId() != null
                        ? r.getChannelId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("title", nvl(sharedUtils.normalizeText(r.getTitle())))
                .bind("subtitle", nvl(sharedUtils.normalizeText(r.getSubtitle())))
                .bind("shortDescription", nvl(sharedUtils.normalizeText(r.getShortDescription())))
                .bind("longDescription", r.getLongDescription() != null
                        ? r.getLongDescription() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("seoTitle", nvl(sharedUtils.normalizeText(r.getSeoTitle())))
                .bind("seoDescription", nvl(sharedUtils.normalizeText(r.getSeoDescription())))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("status", status.name())
                .bind("sortOrder", r.getSortOrder() != null ? r.getSortOrder() : 0)
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductContentResponse> updateContent(String requestId, UUID contentId,
                                                      ProductContentUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_REQUEST_REQUIRED));
        }

        return productContentValidator.loadContent(contentId)
                .flatMap(existing -> Mono.defer(() -> reactiveTx.required(() ->
                        updateContent(existing, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateContent] Start requestId={} contentId={}",
                        requestId, contentId))
                .doOnSuccess(resp -> log.info("[updateContent] Success requestId={} contentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[updateContent] Failed requestId={} contentId={} error={}",
                        requestId, contentId, ex.getMessage(), ex));
    }

    private Mono<ProductContentEntity> updateContent(ProductContentEntity existing,
                                                     ProductContentUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();
        ContentType contentType = r.getContentType() != null ? r.getContentType() : existing.getContentType();

        return db.sql("""
                UPDATE product_contents
                SET content_type      = CAST(:contentType AS content_type_enum),
                    language_code     = :languageCode,
                    channel_id        = :channelId,
                    title             = :title,
                    subtitle          = :subtitle,
                    short_description = :shortDescription,
                    long_description  = :longDescription,
                    seo_title         = :seoTitle,
                    seo_description   = :seoDescription,
                    effective_from    = :effectiveFrom,
                    effective_to      = :effectiveTo,
                    status            = CAST(:status AS record_status),
                    sort_order        = :sortOrder,
                    updated_at        = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("contentType", contentType.name())
                .bind("languageCode", nvl(sharedUtils.normalizeText(r.getLanguageCode()),
                        existing.getLanguageCode()))
                .bind("channelId", r.getChannelId() != null
                        ? r.getChannelId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("title", nvl(sharedUtils.normalizeText(r.getTitle()), existing.getTitle()))
                .bind("subtitle", nvl(sharedUtils.normalizeText(r.getSubtitle())))
                .bind("shortDescription", nvl(sharedUtils.normalizeText(r.getShortDescription())))
                .bind("longDescription", r.getLongDescription() != null
                        ? r.getLongDescription() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("seoTitle", nvl(sharedUtils.normalizeText(r.getSeoTitle())))
                .bind("seoDescription", nvl(sharedUtils.normalizeText(r.getSeoDescription())))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("status", status.name())
                .bind("sortOrder", r.getSortOrder() != null ? r.getSortOrder() : existing.getSortOrder())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductContentResponse> getContent(String requestId, UUID contentId) {
        return productContentValidator.loadContent(contentId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getContent] Start requestId={} contentId={}",
                        requestId, contentId))
                .doOnSuccess(resp -> log.info("[getContent] Success requestId={} contentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[getContent] Failed requestId={} contentId={} error={}",
                        requestId, contentId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private ProductContentEntity mapRow(Row row) {
        return ProductContentEntity.builder()
                .id(row.get("id", UUID.class))
                .scopeType(ProductScopeType.valueOf(row.get("scope_type", String.class)))
                .productId(row.get("product_id", UUID.class))
                .productVariantId(row.get("product_variant_id", UUID.class))
                .offerId(row.get("offer_id", UUID.class))
                .contentType(ContentType.valueOf(row.get("content_type", String.class)))
                .languageCode(row.get("language_code", String.class))
                .channelId(row.get("channel_id", UUID.class))
                .title(row.get("title", String.class))
                .subtitle(row.get("subtitle", String.class))
                .shortDescription(row.get("short_description", String.class))
                .longDescription(row.get("long_description", String.class))
                .seoTitle(row.get("seo_title", String.class))
                .seoDescription(row.get("seo_description", String.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .sortOrder(row.get("sort_order", Integer.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private ProductContentResponse toResponse(ProductContentEntity entity) {
        return ProductContentResponse.builder()
                .id(entity.getId())
                .scopeType(entity.getScopeType())
                .productId(entity.getProductId())
                .productVariantId(entity.getProductVariantId())
                .offerId(entity.getOfferId())
                .contentType(entity.getContentType())
                .languageCode(entity.getLanguageCode())
                .channelId(entity.getChannelId())
                .title(entity.getTitle())
                .subtitle(entity.getSubtitle())
                .shortDescription(entity.getShortDescription())
                .longDescription(entity.getLongDescription())
                .seoTitle(entity.getSeoTitle())
                .seoDescription(entity.getSeoDescription())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .status(entity.getStatus())
                .sortOrder(entity.getSortOrder())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
