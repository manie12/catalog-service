package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductAttributeValueEntity;
import io.catalog.catalog.repository.ProductAttributeValueRepository;
import io.catalog.catalog.service.ProductAttributeValueService;
import io.catalog.catalog.util.ProductAttributeDefinitionValidator;
import io.catalog.catalog.util.ProductAttributeValueValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductAttributeValueServiceImpl implements ProductAttributeValueService {

    private final SharedUtils sharedUtils;
    private final ProductAttributeValueRepository attributeValueRepository;
    private final ReactiveTx reactiveTx;
    private final ProductAttributeValueValidator attributeValueValidator;
    private final ProductAttributeDefinitionValidator attributeDefinitionValidator;

    public ProductAttributeValueServiceImpl(SharedUtils sharedUtils,
                                            ProductAttributeValueRepository attributeValueRepository,
                                            ReactiveTx reactiveTx,
                                            ProductAttributeValueValidator attributeValueValidator,
                                            ProductAttributeDefinitionValidator attributeDefinitionValidator) {
        this.sharedUtils = sharedUtils;
        this.attributeValueRepository = attributeValueRepository;
        this.reactiveTx = reactiveTx;
        this.attributeValueValidator = attributeValueValidator;
        this.attributeDefinitionValidator = attributeDefinitionValidator;
    }

    @Override
    public Mono<ProductAttributeValueResponse> createAttributeValue(String requestId, ProductAttributeValueCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_REQUEST_REQUIRED));
        }

        return attributeDefinitionValidator.loadAttributeDefinition(request.getAttributeDefinitionId())
                .then(attributeValueValidator.validateScopeId(request))
                .then(attributeValueValidator.ensureUniqueValue(request, null))
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        attributeValueRepository.save(toNewEntity(request))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAttributeValue] Start requestId={} definitionId={} scopeType={}",
                        requestId, request.getAttributeDefinitionId(), request.getScopeType()))
                .doOnSuccess(resp -> log.info("[createAttributeValue] Success requestId={} attributeValueId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[createAttributeValue] Failed requestId={} definitionId={} error={}",
                        requestId, request.getAttributeDefinitionId(), ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductAttributeValueResponse> updateAttributeValue(String requestId, UUID attributeValueId, ProductAttributeValueUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_REQUEST_REQUIRED));
        }

        return attributeValueValidator.loadAttributeValue(attributeValueId)
                .flatMap(existing -> Mono.defer(() -> reactiveTx.required(() ->
                        attributeValueRepository.save(applyUpdates(existing, request))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAttributeValue] Start requestId={} attributeValueId={}",
                        requestId, attributeValueId))
                .doOnSuccess(resp -> log.info("[updateAttributeValue] Success requestId={} attributeValueId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[updateAttributeValue] Failed requestId={} attributeValueId={} error={}",
                        requestId, attributeValueId, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductAttributeValueResponse> getAttributeValue(String requestId, UUID attributeValueId) {
        return attributeValueValidator.loadAttributeValue(attributeValueId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAttributeValue] Start requestId={} attributeValueId={}",
                        requestId, attributeValueId))
                .doOnSuccess(resp -> log.info("[getAttributeValue] Success requestId={} attributeValueId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[getAttributeValue] Failed requestId={} attributeValueId={} error={}",
                        requestId, attributeValueId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Mappers
    // ---------------------------------------------------------

    private ProductAttributeValueEntity toNewEntity(ProductAttributeValueCreateRequest request) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ProductAttributeValueEntity.builder()
                .attributeDefinitionId(request.getAttributeDefinitionId())
                .scopeType(request.getScopeType())
                .productId(request.getProductId())
                .productVariantId(request.getProductVariantId())
                .offerId(request.getOfferId())
                .valueString(request.getValueString())
                .valueText(request.getValueText())
                .valueInteger(request.getValueInteger())
                .valueDecimal(request.getValueDecimal())
                .valueBoolean(request.getValueBoolean())
                .valueDate(request.getValueDate())
                .valueTimestamp(request.getValueTimestamp())
                .valueJson(request.getValueJson())
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private ProductAttributeValueEntity applyUpdates(ProductAttributeValueEntity entity,
                                                     ProductAttributeValueUpdateRequest request) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        entity.setValueString(request.getValueString());
        entity.setValueText(request.getValueText());
        entity.setValueInteger(request.getValueInteger());
        entity.setValueDecimal(request.getValueDecimal());
        entity.setValueBoolean(request.getValueBoolean());
        entity.setValueDate(request.getValueDate());
        entity.setValueTimestamp(request.getValueTimestamp());
        entity.setValueJson(request.getValueJson());
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        entity.setUpdatedAt(now);
        return entity;
    }

    private ProductAttributeValueResponse toResponse(ProductAttributeValueEntity entity) {
        return ProductAttributeValueResponse.builder()
                .id(entity.getId())
                .attributeDefinitionId(entity.getAttributeDefinitionId())
                .scopeType(entity.getScopeType())
                .productId(entity.getProductId())
                .productVariantId(entity.getProductVariantId())
                .offerId(entity.getOfferId())
                .valueString(entity.getValueString())
                .valueText(entity.getValueText())
                .valueInteger(entity.getValueInteger())
                .valueDecimal(entity.getValueDecimal())
                .valueBoolean(entity.getValueBoolean())
                .valueDate(entity.getValueDate())
                .valueTimestamp(entity.getValueTimestamp())
                .valueJson(entity.getValueJson())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
