package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.CountryJurisdiction.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.CountryJurisdictionEntity;
import io.catalog.catalog.repository.CountryJurisdictionRepository;
import io.catalog.catalog.service.CountryJurisdictionService;
import io.catalog.catalog.util.CountryJurisdictionValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class CountryJurisdictionServiceImpl implements CountryJurisdictionService {
    private final SharedUtils sharedUtils;
    private final CountryJurisdictionRepository repository;
    private final ReactiveTx reactiveTx;
    private final CountryJurisdictionValidator validator;

    public CountryJurisdictionServiceImpl(SharedUtils sharedUtils, CountryJurisdictionRepository repository, ReactiveTx reactiveTx, CountryJurisdictionValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<CountryJurisdictionResponse> createJurisdiction(String requestId, CountryJurisdictionCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_REQUEST_REQUIRED));
        return validator.ensureUniqueCountryCode(request.getCountryCode(), null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createJurisdiction] requestId={} countryCode={}", requestId, request.getCountryCode()))
                .doOnSuccess(r -> log.info("[createJurisdiction] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createJurisdiction] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<CountryJurisdictionResponse> updateJurisdiction(String requestId, UUID id, CountryJurisdictionUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateJurisdiction] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateJurisdiction] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<CountryJurisdictionResponse> getJurisdiction(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getJurisdiction] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getJurisdiction] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private CountryJurisdictionEntity toNew(CountryJurisdictionCreateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return CountryJurisdictionEntity.builder().countryCode(r.getCountryCode()).regionCode(r.getRegionCode())
                .cityCode(r.getCityCode()).name(sharedUtils.normalizeText(r.getName()))
                .description(sharedUtils.normalizeText(r.getDescription()))
                .isEnabled(sharedUtils.defaultBoolean(r.getIsEnabled(), true))
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE).createdAt(now).updatedAt(now).build();
    }

    private CountryJurisdictionEntity applyUpdates(CountryJurisdictionEntity e, CountryJurisdictionUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setDescription(sharedUtils.normalizeText(r.getDescription()));
        if (r.getIsEnabled() != null) e.setIsEnabled(r.getIsEnabled());
        if (r.getStatus() != null) e.setStatus(r.getStatus());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private CountryJurisdictionResponse toResponse(CountryJurisdictionEntity e) {
        return CountryJurisdictionResponse.builder().id(e.getId()).countryCode(e.getCountryCode())
                .regionCode(e.getRegionCode()).cityCode(e.getCityCode()).name(e.getName())
                .description(e.getDescription()).isEnabled(e.getIsEnabled()).status(e.getStatus())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
