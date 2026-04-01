package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.Offer.OfferCreateRequest;
import io.catalog.catalog.dto.pojo.Offer.OfferResponse;
import io.catalog.catalog.dto.pojo.Offer.OfferUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface OfferService {
    Mono<OfferResponse> createOffer(String requestId, OfferCreateRequest request);
    Mono<OfferResponse> updateOffer(String requestId, UUID id, OfferUpdateRequest request);
    Mono<OfferResponse> getOffer(String requestId, UUID id);
}
