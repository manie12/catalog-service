package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.Product.ProductCreateRequest;
import io.catalog.catalog.dto.pojo.Product.ProductResponse;
import io.catalog.catalog.dto.pojo.Product.ProductUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductService {
    Mono<ProductResponse> createProduct(String requestId, ProductCreateRequest request);

    Mono<ProductResponse> updateProduct(String requestId, UUID productId, ProductUpdateRequest request);

    Mono<ProductResponse> getProduct(String requestId, UUID productId);

}
