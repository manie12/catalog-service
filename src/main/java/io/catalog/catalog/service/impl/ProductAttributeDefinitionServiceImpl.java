package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductAttributeDefinitionEntity;
import io.catalog.catalog.repository.ProductAttributeDefinitionRepository;
import io.catalog.catalog.service.ProductAttributeDefinitionService;
import io.catalog.catalog.util.ProductAttributeDefinitionValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductAttributeDefinitionServiceImpl implements ProductAttributeDefinitionService {

    private final SharedUtils sharedUtils;
    private final ProductAttributeDefinitionRepository attributeDefinitionRepository;
    private final ReactiveTx reactiveTx;
    private final ProductAttributeDefinitionValidator attributeDefinitionValidator;

    public ProductAttributeDefinitionServiceImpl(SharedUtils sharedUtils,
                                                 ProductAttributeDefinitionRepository attributeDefinitionRepository,
                                                 ReactiveTx reactiveTx,
                                                 ProductAttributeDefinitionValidator attributeDefinitionValidator) {
        this.sharedUtils = sharedUtils;
        this.attributeDefinitionRepository = attributeDefinitionRepository;
        this.reactiveTx = reactiveTx;
        this.attributeDefinitionValidator = attributeDefinitionValidator;
    }

    @Override
    public Mono<ProductAttributeDefinitionResponse> createAttributeDefinition(String requestId, ProductAttributeDefinitionCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        return attributeDefinitionValidator.ensureUniqueCode(normalizedCode, null)
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        attributeDefinitionRepository.save(toNewEntity(request, normalizedCode))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAttributeDefinition] Start requestId={} code={} name={}",
                        requestId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[createAttributeDefinition] Success requestId={} attributeDefinitionId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createAttributeDefinition] Failed requestId={} code={} error={}",
                        requestId, normalizedCode, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductAttributeDefinitionResponse> updateAttributeDefinition(String requestId, UUID attributeDefinitionId, ProductAttributeDefinitionUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        return attributeDefinitionValidator.loadAttributeDefinition(attributeDefinitionId)
                .flatMap(existing -> attributeDefinitionValidator.ensureUniqueCode(normalizedCode, attributeDefinitionId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                attributeDefinitionRepository.save(applyUpdates(existing, request, normalizedCode))
                        )))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAttributeDefinition] Start requestId={} attributeDefinitionId={} code={} name={}",
                        requestId, attributeDefinitionId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[updateAttributeDefinition] Success requestId={} attributeDefinitionId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateAttributeDefinition] Failed requestId={} attributeDefinitionId={} error={}",
                        requestId, attributeDefinitionId, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductAttributeDefinitionResponse> getAttributeDefinition(String requestId, UUID attributeDefinitionId) {
        return attributeDefinitionValidator.loadAttributeDefinition(attributeDefinitionId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAttributeDefinition] Start requestId={} attributeDefinitionId={}",
                        requestId, attributeDefinitionId))
                .doOnSuccess(resp -> log.info("[getAttributeDefinition] Success requestId={} attributeDefinitionId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getAttributeDefinition] Failed requestId={} attributeDefinitionId={} error={}",
                        requestId, attributeDefinitionId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Mappers
    // ---------------------------------------------------------

    private ProductAttributeDefinitionEntity toNewEntity(ProductAttributeDefinitionCreateRequest request, String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ProductAttributeDefinitionEntity.builder()
                .code(normalizedCode)
                .name(sharedUtils.normalizeText(request.getName()))
                .description(sharedUtils.normalizeText(request.getDescription()))
                .dataType(request.getDataType())
                .appliesTo(request.getAppliesTo())
                .isRequired(sharedUtils.defaultBoolean(request.getIsRequired(), false))
                .isFilterable(sharedUtils.defaultBoolean(request.getIsFilterable(), false))
                .isSearchable(sharedUtils.defaultBoolean(request.getIsSearchable(), false))
                .status(request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private ProductAttributeDefinitionEntity applyUpdates(ProductAttributeDefinitionEntity entity,
                                                          ProductAttributeDefinitionUpdateRequest request,
                                                          String normalizedCode) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        entity.setCode(normalizedCode);
        entity.setName(sharedUtils.normalizeText(request.getName()));
        entity.setDescription(sharedUtils.normalizeText(request.getDescription()));
        entity.setDataType(request.getDataType());
        entity.setAppliesTo(request.getAppliesTo());
        entity.setIsRequired(sharedUtils.defaultBoolean(request.getIsRequired(), entity.getIsRequired()));
        entity.setIsFilterable(sharedUtils.defaultBoolean(request.getIsFilterable(), entity.getIsFilterable()));
        entity.setIsSearchable(sharedUtils.defaultBoolean(request.getIsSearchable(), entity.getIsSearchable()));
        if (request.getStatus() != null) entity.setStatus(request.getStatus());
        entity.setUpdatedAt(now);
        return entity;
    }

    private ProductAttributeDefinitionResponse toResponse(ProductAttributeDefinitionEntity entity) {
        return ProductAttributeDefinitionResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .dataType(entity.getDataType())
                .appliesTo(entity.getAppliesTo())
                .isRequired(entity.getIsRequired())
                .isFilterable(entity.getIsFilterable())
                .isSearchable(entity.getIsSearchable())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
