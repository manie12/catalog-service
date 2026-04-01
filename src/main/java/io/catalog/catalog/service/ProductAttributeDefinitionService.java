package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductAttributeDefinitionService {

    Mono<ProductAttributeDefinitionResponse> createAttributeDefinition(String requestId, ProductAttributeDefinitionCreateRequest request);

    Mono<ProductAttributeDefinitionResponse> updateAttributeDefinition(String requestId, UUID attributeDefinitionId, ProductAttributeDefinitionUpdateRequest request);

    Mono<ProductAttributeDefinitionResponse> getAttributeDefinition(String requestId, UUID attributeDefinitionId);
}
