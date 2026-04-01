package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.Bundle.BundleCreateRequest;
import io.catalog.catalog.dto.pojo.Bundle.BundleResponse;
import io.catalog.catalog.dto.pojo.Bundle.BundleUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface BundleService {
    Mono<BundleResponse> createBundle(String requestId, BundleCreateRequest request);
    Mono<BundleResponse> updateBundle(String requestId, UUID id, BundleUpdateRequest request);
    Mono<BundleResponse> getBundle(String requestId, UUID id);
}
