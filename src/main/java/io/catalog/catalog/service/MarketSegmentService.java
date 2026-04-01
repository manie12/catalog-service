package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.MarketSegment.MarketSegmentCreateRequest;
import io.catalog.catalog.dto.pojo.MarketSegment.MarketSegmentResponse;
import io.catalog.catalog.dto.pojo.MarketSegment.MarketSegmentUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface MarketSegmentService {
    Mono<MarketSegmentResponse> createSegment(String requestId, MarketSegmentCreateRequest request);
    Mono<MarketSegmentResponse> updateSegment(String requestId, UUID id, MarketSegmentUpdateRequest request);
    Mono<MarketSegmentResponse> getSegment(String requestId, UUID id);
}
