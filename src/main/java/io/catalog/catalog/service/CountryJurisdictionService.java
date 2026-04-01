package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.CountryJurisdiction.CountryJurisdictionCreateRequest;
import io.catalog.catalog.dto.pojo.CountryJurisdiction.CountryJurisdictionResponse;
import io.catalog.catalog.dto.pojo.CountryJurisdiction.CountryJurisdictionUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface CountryJurisdictionService {
    Mono<CountryJurisdictionResponse> createJurisdiction(String requestId, CountryJurisdictionCreateRequest request);
    Mono<CountryJurisdictionResponse> updateJurisdiction(String requestId, UUID id, CountryJurisdictionUpdateRequest request);
    Mono<CountryJurisdictionResponse> getJurisdiction(String requestId, UUID id);
}
