package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductAttributeDefinitionEntity;
import io.catalog.catalog.repository.ProductAttributeDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductAttributeDefinitionValidator {

    private final SharedUtils sharedUtils;
    private final ProductAttributeDefinitionRepository attributeDefinitionRepository;

    public Mono<Void> ensureUniqueCode(String normalizedCode, UUID ignoreId) {
        if (sharedUtils.isNullOrEmptyOrBlank(normalizedCode)) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_CODE_REQUIRED));
        }
        return attributeDefinitionRepository.findByCode(normalizedCode)
                .flatMap(existing -> {
                    if (ignoreId != null && ignoreId.equals(existing.getId())) {
                        return Mono.empty();
                    }
                    return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_ALREADY_EXISTS));
                })
                .then();
    }

    public Mono<ProductAttributeDefinitionEntity> loadAttributeDefinition(UUID attributeDefinitionId) {
        if (attributeDefinitionId == null || sharedUtils.isNullOrEmptyOrBlank(attributeDefinitionId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_NOT_FOUND));
        }
        return attributeDefinitionRepository.findById(attributeDefinitionId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_NOT_FOUND)));
    }

    public String resolveRequestId(String headerRequestId, String payloadRequestId) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payloadRequestId)) {
            return payloadRequestId;
        }
        if (!sharedUtils.isNullOrEmptyOrBlank(headerRequestId)) {
            return headerRequestId;
        }
        return UUID.randomUUID().toString();
    }
}
