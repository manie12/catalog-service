package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.PriceAdjustment.PriceAdjustmentCreateRequest;
import io.catalog.catalog.dto.pojo.PriceAdjustment.PriceAdjustmentResponse;
import io.catalog.catalog.dto.pojo.PriceAdjustment.PriceAdjustmentUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface PriceAdjustmentService {
    Mono<PriceAdjustmentResponse> createAdjustment(String requestId, PriceAdjustmentCreateRequest request);
    Mono<PriceAdjustmentResponse> updateAdjustment(String requestId, UUID id, PriceAdjustmentUpdateRequest request);
    Mono<PriceAdjustmentResponse> getAdjustment(String requestId, UUID id);
}
