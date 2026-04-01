package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantCreateRequest;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantResponse;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductVariantService {

    Mono<ProductVariantResponse> createVariant(String requestId, UUID productId, ProductVariantCreateRequest request);

    Mono<ProductVariantResponse> updateVariant(String requestId, UUID productId, UUID variantId, ProductVariantUpdateRequest request);

    Mono<ProductVariantResponse> getVariant(String requestId, UUID productId, UUID variantId);
}
