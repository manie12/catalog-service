package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.CountryJurisdictionEntity;
import io.catalog.catalog.repository.CountryJurisdictionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class CountryJurisdictionValidator {
    private final SharedUtils sharedUtils;
    private final CountryJurisdictionRepository repository;

    public Mono<Void> ensureUniqueCountryCode(String countryCode, UUID ignoreId) {
        if (sharedUtils.isNullOrEmptyOrBlank(countryCode)) return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_CODE_REQUIRED));
        return repository.findByCountryCode(countryCode).flatMap(e -> {
            if (ignoreId != null && ignoreId.equals(e.getId())) return Mono.empty();
            return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_ALREADY_EXISTS));
        }).then();
    }

    public Mono<CountryJurisdictionEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_NOT_FOUND)));
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
