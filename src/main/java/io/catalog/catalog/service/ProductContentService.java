package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.ProductContent.ProductContentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentResponse;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductContentService {

    Mono<ProductContentResponse> createContent(String requestId, ProductContentCreateRequest request);

    Mono<ProductContentResponse> updateContent(String requestId, UUID contentId, ProductContentUpdateRequest request);

    Mono<ProductContentResponse> getContent(String requestId, UUID contentId);
}
