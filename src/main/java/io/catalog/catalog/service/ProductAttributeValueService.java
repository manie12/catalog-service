package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductAttributeValueService {

    Mono<ProductAttributeValueResponse> createAttributeValue(String requestId, ProductAttributeValueCreateRequest request);

    Mono<ProductAttributeValueResponse> updateAttributeValue(String requestId, UUID attributeValueId, ProductAttributeValueUpdateRequest request);

    Mono<ProductAttributeValueResponse> getAttributeValue(String requestId, UUID attributeValueId);
}
