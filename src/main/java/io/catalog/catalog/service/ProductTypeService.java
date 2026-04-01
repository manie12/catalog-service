package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.ProductType.ProductTypeCreateRequest;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeResponse;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductTypeService {

    Mono<ProductTypeResponse> createProductType(String requestId, ProductTypeCreateRequest request);

    Mono<ProductTypeResponse> updateProductType(String requestId, UUID productTypeId, ProductTypeUpdateRequest request);

    Mono<ProductTypeResponse> getProductType(String requestId, UUID productTypeId);
}
