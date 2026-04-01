package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeCreateRequest;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeResponse;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductTypeEntity;
import io.catalog.catalog.repository.ProductTypeRepository;
import io.catalog.catalog.service.ProductTypeService;
import io.catalog.catalog.util.ProductTypeValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductTypeServiceImpl implements ProductTypeService {

    private final SharedUtils sharedUtils;
    private final ProductTypeRepository productTypeRepository;
    private final ReactiveTx reactiveTx;
    private final ProductTypeValidator productTypeValidator;

    public ProductTypeServiceImpl(SharedUtils sharedUtils,
                                  ProductTypeRepository productTypeRepository,
                                  ReactiveTx reactiveTx,
                                  ProductTypeValidator productTypeValidator) {
        this.sharedUtils = sharedUtils;
        this.productTypeRepository = productTypeRepository;
        this.reactiveTx = reactiveTx;
        this.productTypeValidator = productTypeValidator;
    }

    @Override
    public Mono<ProductTypeResponse> createProductType(String requestId, ProductTypeCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        return productTypeValidator.ensureUniqueCode(normalizedCode, null)
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        productTypeRepository.save(toNewEntity(request, normalizedCode))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createProductType] Start requestId={} code={} name={}",
                        requestId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[createProductType] Success requestId={} productTypeId={} code={}",
                        requestId,
                        resp != null ? resp.getId() : null,
                        resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createProductType] Failed requestId={} code={} error={}",
                        requestId, normalizedCode, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductTypeResponse> updateProductType(String requestId, UUID productTypeId, ProductTypeUpdateRequest request) {
        if (productTypeId == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        return productTypeValidator.loadProductType(productTypeId)
                .flatMap(existing -> productTypeValidator.ensureUniqueCode(normalizedCode, productTypeId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                productTypeRepository.save(applyUpdates(existing, request, normalizedCode))
                        )))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateProductType] Start requestId={} productTypeId={} code={} name={}",
                        requestId, productTypeId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[updateProductType] Success requestId={} productTypeId={} code={}",
                        requestId,
                        resp != null ? resp.getId() : null,
                        resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateProductType] Failed requestId={} productTypeId={} error={}",
                        requestId, productTypeId, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductTypeResponse> getProductType(String requestId, UUID productTypeId) {
        return productTypeValidator.loadProductType(productTypeId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getProductType] Start requestId={} productTypeId={}",
                        requestId, productTypeId))
                .doOnSuccess(resp -> log.info("[getProductType] Success requestId={} productTypeId={} code={}",
                        requestId,
                        resp != null ? resp.getId() : null,
                        resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getProductType] Failed requestId={} productTypeId={} error={}",
                        requestId, productTypeId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Mappers
    // ---------------------------------------------------------

    private ProductTypeEntity toNewEntity(ProductTypeCreateRequest request, String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ProductTypeEntity.builder()
                .code(normalizedCode)
                .name(sharedUtils.normalizeText(request.getName()))
                .description(sharedUtils.normalizeText(request.getDescription()))
                .requiresVariant(sharedUtils.defaultBoolean(request.getRequiresVariant(), false))
                .supportsBundles(sharedUtils.defaultBoolean(request.getSupportsBundles(), false))
                .supportsPricing(sharedUtils.defaultBoolean(request.getSupportsPricing(), false))
                .supportsTax(sharedUtils.defaultBoolean(request.getSupportsTax(), false))
                .supportsContent(sharedUtils.defaultBoolean(request.getSupportsContent(), false))
                .status(request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private ProductTypeEntity applyUpdates(ProductTypeEntity entity,
                                           ProductTypeUpdateRequest request,
                                           String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        entity.setCode(normalizedCode);
        entity.setName(sharedUtils.normalizeText(request.getName()));
        entity.setDescription(sharedUtils.normalizeText(request.getDescription()));
        entity.setRequiresVariant(sharedUtils.defaultBoolean(request.getRequiresVariant(), entity.getRequiresVariant()));
        entity.setSupportsBundles(sharedUtils.defaultBoolean(request.getSupportsBundles(), entity.getSupportsBundles()));
        entity.setSupportsPricing(sharedUtils.defaultBoolean(request.getSupportsPricing(), entity.getSupportsPricing()));
        entity.setSupportsTax(sharedUtils.defaultBoolean(request.getSupportsTax(), entity.getSupportsTax()));
        entity.setSupportsContent(sharedUtils.defaultBoolean(request.getSupportsContent(), entity.getSupportsContent()));
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }
        entity.setUpdatedAt(now);
        return entity;
    }

    private ProductTypeResponse toResponse(ProductTypeEntity entity) {
        return ProductTypeResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .requiresVariant(entity.getRequiresVariant())
                .supportsBundles(entity.getSupportsBundles())
                .supportsPricing(entity.getSupportsPricing())
                .supportsTax(entity.getSupportsTax())
                .supportsContent(entity.getSupportsContent())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private RecordStatus defaultStatus(RecordStatus status) {
        return status != null ? status : RecordStatus.ACTIVE;
    }
}
