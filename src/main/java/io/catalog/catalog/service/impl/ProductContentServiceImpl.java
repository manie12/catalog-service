package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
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
import lombok.extern.slf4j.Slf4j;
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

    public ProductContentServiceImpl(SharedUtils sharedUtils,
                                     ProductContentRepository productContentRepository,
                                     ReactiveTx reactiveTx,
                                     ProductContentValidator productContentValidator) {
        this.sharedUtils = sharedUtils;
        this.productContentRepository = productContentRepository;
        this.reactiveTx = reactiveTx;
        this.productContentValidator = productContentValidator;
    }

    @Override
    public Mono<ProductContentResponse> createContent(String requestId, ProductContentCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_REQUEST_REQUIRED));
        }

        return productContentValidator.validateScopeId(request)
                .then(productContentValidator.ensureUniqueContent(request, null))
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        productContentRepository.save(toNewEntity(request))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createContent] Start requestId={} scopeType={} contentType={} language={}",
                        requestId, request.getScopeType(), request.getContentType(), request.getLanguageCode()))
                .doOnSuccess(resp -> log.info("[createContent] Success requestId={} contentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[createContent] Failed requestId={} scopeType={} error={}",
                        requestId, request.getScopeType(), ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductContentResponse> updateContent(String requestId, UUID contentId, ProductContentUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_REQUEST_REQUIRED));
        }

        return productContentValidator.loadContent(contentId)
                .flatMap(existing -> Mono.defer(() -> reactiveTx.required(() ->
                        productContentRepository.save(applyUpdates(existing, request))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateContent] Start requestId={} contentId={}",
                        requestId, contentId))
                .doOnSuccess(resp -> log.info("[updateContent] Success requestId={} contentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[updateContent] Failed requestId={} contentId={} error={}",
                        requestId, contentId, ex.getMessage(), ex));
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
    // Mappers
    // ---------------------------------------------------------

    private ProductContentEntity toNewEntity(ProductContentCreateRequest request) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ProductContentEntity.builder()
                .scopeType(request.getScopeType())
                .productId(request.getProductId())
                .productVariantId(request.getProductVariantId())
                .offerId(request.getOfferId())
                .contentType(request.getContentType())
                .languageCode(sharedUtils.normalizeText(request.getLanguageCode()))
                .channelId(request.getChannelId())
                .title(sharedUtils.normalizeText(request.getTitle()))
                .subtitle(sharedUtils.normalizeText(request.getSubtitle()))
                .shortDescription(sharedUtils.normalizeText(request.getShortDescription()))
                .longDescription(request.getLongDescription())
                .seoTitle(sharedUtils.normalizeText(request.getSeoTitle()))
                .seoDescription(sharedUtils.normalizeText(request.getSeoDescription()))
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .status(request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private ProductContentEntity applyUpdates(ProductContentEntity entity, ProductContentUpdateRequest request) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        entity.setContentType(request.getContentType());
        entity.setLanguageCode(sharedUtils.normalizeText(request.getLanguageCode()));
        entity.setChannelId(request.getChannelId());
        entity.setTitle(sharedUtils.normalizeText(request.getTitle()));
        entity.setSubtitle(sharedUtils.normalizeText(request.getSubtitle()));
        entity.setShortDescription(sharedUtils.normalizeText(request.getShortDescription()));
        entity.setLongDescription(request.getLongDescription());
        entity.setSeoTitle(sharedUtils.normalizeText(request.getSeoTitle()));
        entity.setSeoDescription(sharedUtils.normalizeText(request.getSeoDescription()));
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        if (request.getStatus() != null) entity.setStatus(request.getStatus());
        entity.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : entity.getSortOrder());
        entity.setUpdatedAt(now);
        return entity;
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
}
