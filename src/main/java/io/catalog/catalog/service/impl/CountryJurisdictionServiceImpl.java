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
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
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
    private final DatabaseClient db;

    public CountryJurisdictionServiceImpl(SharedUtils sharedUtils, CountryJurisdictionRepository repository,
                                          ReactiveTx reactiveTx, CountryJurisdictionValidator validator,
                                          DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<CountryJurisdictionResponse> createJurisdiction(String requestId, CountryJurisdictionCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_REQUEST_REQUIRED));
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;
        boolean isEnabled = sharedUtils.defaultBoolean(request.getIsEnabled(), true);

        return validator.ensureUniqueCountryCode(request.getCountryCode(), null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertJurisdiction(request, status, isEnabled, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createJurisdiction] requestId={} countryCode={}", requestId, request.getCountryCode()))
                .doOnSuccess(r -> log.info("[createJurisdiction] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createJurisdiction] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<CountryJurisdictionEntity> insertJurisdiction(CountryJurisdictionCreateRequest r,
                                                               RecordStatus status, boolean isEnabled,
                                                               OffsetDateTime now) {
        String name = sharedUtils.normalizeText(r.getName());
        String description = sharedUtils.normalizeText(r.getDescription());
        return db.sql("""
                INSERT INTO country_jurisdictions
                    (country_code, region_code, city_code, name, description, is_enabled, status, created_at, updated_at)
                VALUES
                    (:countryCode, :regionCode, :cityCode, :name, :description, :isEnabled,
                     CAST(:status AS record_status), :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("countryCode", r.getCountryCode())
                .bind("regionCode", r.getRegionCode() != null ? r.getRegionCode() : "")
                .bind("cityCode", r.getCityCode() != null ? r.getCityCode() : "")
                .bind("name", name != null ? name : "")
                .bind("description", description != null ? description : "")
                .bind("isEnabled", isEnabled)
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map(this::mapRow)
                .one();
    }

    @Override
    public Mono<CountryJurisdictionResponse> updateJurisdiction(String requestId, UUID id, CountryJurisdictionUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.COUNTRY_JURISDICTION_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateJurisdiction(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateJurisdiction] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateJurisdiction] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<CountryJurisdictionEntity> updateJurisdiction(CountryJurisdictionEntity e, CountryJurisdictionUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : e.getStatus();
        boolean isEnabled = r.getIsEnabled() != null ? r.getIsEnabled() : e.getIsEnabled();
        String name = sharedUtils.normalizeText(r.getName());
        String description = sharedUtils.normalizeText(r.getDescription());

        return db.sql("""
                UPDATE country_jurisdictions
                SET name        = :name,
                    description = :description,
                    is_enabled  = :isEnabled,
                    status      = CAST(:status AS record_status),
                    updated_at  = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", name != null ? name : e.getName())
                .bind("description", description != null ? description : "")
                .bind("isEnabled", isEnabled)
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", e.getId())
                .map(this::mapRow)
                .one();
    }

    @Override
    public Mono<CountryJurisdictionResponse> getJurisdiction(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getJurisdiction] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getJurisdiction] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private CountryJurisdictionEntity mapRow(Row row, RowMetadata meta) {
        return CountryJurisdictionEntity.builder()
                .id(row.get("id", UUID.class))
                .countryCode(row.get("country_code", String.class))
                .regionCode(row.get("region_code", String.class))
                .cityCode(row.get("city_code", String.class))
                .name(row.get("name", String.class))
                .description(row.get("description", String.class))
                .isEnabled(row.get("is_enabled", Boolean.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private CountryJurisdictionResponse toResponse(CountryJurisdictionEntity e) {
        return CountryJurisdictionResponse.builder()
                .id(e.getId())
                .countryCode(e.getCountryCode())
                .regionCode(e.getRegionCode())
                .cityCode(e.getCityCode())
                .name(e.getName())
                .description(e.getDescription())
                .isEnabled(e.getIsEnabled())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
