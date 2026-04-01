package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.TaxClass.TaxClassCreateRequest;
import io.catalog.catalog.dto.pojo.TaxClass.TaxClassResponse;
import io.catalog.catalog.dto.pojo.TaxClass.TaxClassUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface TaxClassService {
    Mono<TaxClassResponse> createTaxClass(String requestId, TaxClassCreateRequest request);
    Mono<TaxClassResponse> updateTaxClass(String requestId, UUID id, TaxClassUpdateRequest request);
    Mono<TaxClassResponse> getTaxClass(String requestId, UUID id);
}
