package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Product.ProductCreateRequest;
import io.catalog.catalog.dto.pojo.Product.ProductResponse;
import io.catalog.catalog.dto.pojo.Product.ProductUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEntity;
import io.catalog.catalog.repository.ProductRepository;
import io.catalog.catalog.service.ProductService;
import io.catalog.catalog.util.CatalogValidator;
import io.catalog.catalog.util.ProductValidators;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {
    private final CatalogValidator catalogValidator;
    private final SharedUtils sharedUtils;
    private final ProductRepository productRepository;
    private final ReactiveTx reactiveTx;
    private final ProductValidators productValidators;

    public ProductServiceImpl(CatalogValidator catalogValidator, SharedUtils sharedUtils, ProductRepository productRepository, ReactiveTx reactiveTx, ProductValidators productValidators) {
        this.catalogValidator = catalogValidator;
        this.sharedUtils = sharedUtils;
        this.productRepository = productRepository;
        this.reactiveTx = reactiveTx;
        this.productValidators = productValidators;
    }

    @Override
    public Mono<ProductResponse> createProduct(String requestId, ProductCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_REQUIRED));
        }

        String normalizedCode = this.sharedUtils.normalizeCode(request.getCode());
        return this.productValidators.ensureUniqueCode(normalizedCode, null)
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        productRepository.save(toNewEntity(request, normalizedCode))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createProduct] Start requestId={} code={} name={}",
                        requestId, normalizedCode, this.sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[createProduct] Success requestId={} productId={} code={}",
                        requestId,
                        resp != null ? resp.getId() : null,
                        resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createProduct] Failed requestId={} code={} error={}",
                        requestId, normalizedCode, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductResponse> updateProduct(String requestId,
                                               UUID productId,
                                               ProductUpdateRequest request) {
        if (this.sharedUtils.isNullOrEmptyOrBlank(productId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_REQUIRED));
        }

        String normalizedCode = this.sharedUtils.normalizeCode(request.getCode());
        return this.productValidators.loadProduct(productId)
                .flatMap(existing -> this.productValidators.ensureUniqueCode(normalizedCode, productId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                productRepository.save(applyUpdates(existing, request, normalizedCode))
                        )))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateProduct] Start requestId={} productId={} code={} name={}",
                        requestId, productId, normalizedCode, this.sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[updateProduct] Success requestId={} productId={} code={}",
                        requestId,
                        resp != null ? resp.getId() : null,
                        resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateProduct] Failed requestId={} productId={} error={}",
                        requestId, productId, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductResponse> getProduct(String requestId, UUID productId) {
        return this.productValidators.loadProduct(productId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getProduct] Start requestId={} productId={}",
                        requestId, productId))
                .doOnSuccess(resp -> log.info("[getProduct] Success requestId={} productId={} code={}",
                        requestId,
                        resp != null ? resp.getId() : null,
                        resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getProduct] Failed requestId={} productId={} error={}",
                        requestId, productId, ex.getMessage(), ex));
    }




    private ProductEntity toNewEntity(ProductCreateRequest request, String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        ProductEntity entity = new ProductEntity();
        entity.setCode(normalizedCode);
        entity.setName(this.sharedUtils.normalizeText(request.getName()));
        entity.setProductTypeId(request.getProductTypeId());
        entity.setParentProductId(request.getParentProductId());
        entity.setStatus(defaultStatus(request.getStatus()));
        entity.setIsActive(this.sharedUtils.defaultBoolean(request.getIsActive(), true));
        entity.setIsSellable(this.sharedUtils.defaultBoolean(request.getIsSellable(), true));
        entity.setIsBundle(this.sharedUtils.defaultBoolean(request.getIsBundle(), false));
        entity.setIsVariantOnly(this.sharedUtils.defaultBoolean(request.getIsVariantOnly(), false));
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        entity.setOwnerDomain(this.sharedUtils.normalizeText(request.getOwnerDomain()));
        entity.setFulfillmentMode(this.sharedUtils.normalizeText(request.getFulfillmentMode()));
        entity.setVersionNo(request.getVersionNo() != null ? request.getVersionNo() : 1);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    private ProductEntity applyUpdates(ProductEntity entity,
                                       ProductUpdateRequest request,
                                       String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        entity.setCode(normalizedCode);
        entity.setName(this.sharedUtils.normalizeText(request.getName()));
        entity.setProductTypeId(request.getProductTypeId());
        entity.setParentProductId(request.getParentProductId());
        entity.setStatus(defaultStatus(request.getStatus()));
        entity.setIsActive(this.sharedUtils.defaultBoolean(request.getIsActive(), true));
        entity.setIsSellable(this.sharedUtils.defaultBoolean(request.getIsSellable(), true));
        entity.setIsBundle(this.sharedUtils.defaultBoolean(request.getIsBundle(), false));
        entity.setIsVariantOnly(this.sharedUtils.defaultBoolean(request.getIsVariantOnly(), false));
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        entity.setOwnerDomain(this.sharedUtils.normalizeText(request.getOwnerDomain()));
        entity.setFulfillmentMode(this.sharedUtils.normalizeText(request.getFulfillmentMode()));
        entity.setVersionNo(request.getVersionNo() != null ? request.getVersionNo() : entity.getVersionNo());
        entity.setUpdatedAt(now);
        return entity;
    }

    private ProductResponse toResponse(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        return ProductResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .productTypeId(entity.getProductTypeId())
                .parentProductId(entity.getParentProductId())
                .status(entity.getStatus())
                .isActive(entity.getIsActive())
                .isSellable(entity.getIsSellable())
                .isBundle(entity.getIsBundle())
                .isVariantOnly(entity.getIsVariantOnly())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .ownerDomain(entity.getOwnerDomain())
                .fulfillmentMode(entity.getFulfillmentMode())
                .versionNo(entity.getVersionNo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private RecordStatus defaultStatus(RecordStatus status) {
        return status != null ? status : RecordStatus.DRAFT;
    }


}
