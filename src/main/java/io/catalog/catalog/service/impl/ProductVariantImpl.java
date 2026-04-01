package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantCreateRequest;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantResponse;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductVariantEntity;
import io.catalog.catalog.repository.ProductVariantRepository;
import io.catalog.catalog.service.ProductVariantService;
import io.catalog.catalog.util.ProductValidators;
import io.catalog.catalog.util.ProductVariantValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductVariantImpl implements ProductVariantService {

    private final SharedUtils sharedUtils;
    private final ProductVariantRepository productVariantRepository;
    private final ReactiveTx reactiveTx;
    private final ProductVariantValidator productVariantValidator;
    private final ProductValidators productValidators;

    public ProductVariantImpl(SharedUtils sharedUtils,
                              ProductVariantRepository productVariantRepository,
                              ReactiveTx reactiveTx,
                              ProductVariantValidator productVariantValidator,
                              ProductValidators productValidators) {
        this.sharedUtils = sharedUtils;
        this.productVariantRepository = productVariantRepository;
        this.reactiveTx = reactiveTx;
        this.productVariantValidator = productVariantValidator;
        this.productValidators = productValidators;
    }

    @Override
    public Mono<ProductVariantResponse> createVariant(String requestId, UUID productId, ProductVariantCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_INVALID));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        return productValidators.loadProduct(productId)
                .then(productVariantValidator.ensureUniqueCode(normalizedCode, null))
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        productVariantRepository.save(toNewEntity(request, productId, normalizedCode))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createVariant] Start requestId={} productId={} code={}",
                        requestId, productId, normalizedCode))
                .doOnSuccess(resp -> log.info("[createVariant] Success requestId={} variantId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createVariant] Failed requestId={} productId={} code={} error={}",
                        requestId, productId, normalizedCode, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductVariantResponse> updateVariant(String requestId, UUID productId, UUID variantId, ProductVariantUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_INVALID));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        return productValidators.loadProduct(productId)
                .then(productVariantValidator.loadVariantByProduct(variantId, productId))
                .flatMap(existing -> productVariantValidator.ensureUniqueCode(normalizedCode, variantId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                productVariantRepository.save(applyUpdates(existing, request, normalizedCode))
                        )))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateVariant] Start requestId={} productId={} variantId={} code={}",
                        requestId, productId, variantId, normalizedCode))
                .doOnSuccess(resp -> log.info("[updateVariant] Success requestId={} variantId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateVariant] Failed requestId={} productId={} variantId={} error={}",
                        requestId, productId, variantId, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductVariantResponse> getVariant(String requestId, UUID productId, UUID variantId) {
        return productValidators.loadProduct(productId)
                .then(productVariantValidator.loadVariantByProduct(variantId, productId))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getVariant] Start requestId={} productId={} variantId={}",
                        requestId, productId, variantId))
                .doOnSuccess(resp -> log.info("[getVariant] Success requestId={} variantId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getVariant] Failed requestId={} productId={} variantId={} error={}",
                        requestId, productId, variantId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Mappers
    // ---------------------------------------------------------

    private ProductVariantEntity toNewEntity(ProductVariantCreateRequest request, UUID productId, String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ProductVariantEntity.builder()
                .productId(productId)
                .code(normalizedCode)
                .name(sharedUtils.normalizeText(request.getName()))
                .sku(sharedUtils.normalizeText(request.getSku()))
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .status(request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE)
                .isDefault(sharedUtils.defaultBoolean(request.getIsDefault(), false))
                .isActive(sharedUtils.defaultBoolean(request.getIsActive(), true))
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .versionNo(request.getVersionNo() != null ? request.getVersionNo() : 1)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private ProductVariantEntity applyUpdates(ProductVariantEntity entity,
                                              ProductVariantUpdateRequest request,
                                              String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        entity.setCode(normalizedCode);
        entity.setName(sharedUtils.normalizeText(request.getName()));
        entity.setSku(sharedUtils.normalizeText(request.getSku()));
        entity.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : entity.getSortOrder());
        if (request.getStatus() != null) entity.setStatus(request.getStatus());
        entity.setIsDefault(sharedUtils.defaultBoolean(request.getIsDefault(), entity.getIsDefault()));
        entity.setIsActive(sharedUtils.defaultBoolean(request.getIsActive(), entity.getIsActive()));
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        entity.setVersionNo(request.getVersionNo() != null ? request.getVersionNo() : entity.getVersionNo());
        entity.setUpdatedAt(now);
        return entity;
    }

    private ProductVariantResponse toResponse(ProductVariantEntity entity) {
        return ProductVariantResponse.builder()
                .id(entity.getId())
                .productId(entity.getProductId())
                .code(entity.getCode())
                .name(entity.getName())
                .sku(entity.getSku())
                .sortOrder(entity.getSortOrder())
                .status(entity.getStatus())
                .isDefault(entity.getIsDefault())
                .isActive(entity.getIsActive())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .versionNo(entity.getVersionNo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
