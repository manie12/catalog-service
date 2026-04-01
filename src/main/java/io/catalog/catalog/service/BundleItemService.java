package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.BundleItem.BundleItemCreateRequest;
import io.catalog.catalog.dto.pojo.BundleItem.BundleItemResponse;
import io.catalog.catalog.dto.pojo.BundleItem.BundleItemUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface BundleItemService {
    Mono<BundleItemResponse> createItem(String requestId, BundleItemCreateRequest request);
    Mono<BundleItemResponse> updateItem(String requestId, UUID id, BundleItemUpdateRequest request);
    Mono<BundleItemResponse> getItem(String requestId, UUID id);
}
