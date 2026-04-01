package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.PriceList.PriceListCreateRequest;
import io.catalog.catalog.dto.pojo.PriceList.PriceListResponse;
import io.catalog.catalog.dto.pojo.PriceList.PriceListUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface PriceListService {
    Mono<PriceListResponse> createPriceList(String requestId, PriceListCreateRequest request);
    Mono<PriceListResponse> updatePriceList(String requestId, UUID id, PriceListUpdateRequest request);
    Mono<PriceListResponse> getPriceList(String requestId, UUID id);
}
