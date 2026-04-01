package io.catalog.catalog.repository;

import io.catalog.catalog.model.CountryJurisdictionEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CountryJurisdictionRepository extends ReactiveCrudRepository<CountryJurisdictionEntity, UUID> {

    Mono<CountryJurisdictionEntity> findByCountryCode(String countryCode);

    @Query("""
        SELECT *
        FROM country_jurisdictions
        WHERE country_code = :countryCode
          AND (:regionCode IS NULL OR region_code = :regionCode)
          AND (:cityCode IS NULL OR city_code = :cityCode)
        ORDER BY
          CASE WHEN city_code IS NOT NULL THEN 1 ELSE 2 END,
          CASE WHEN region_code IS NOT NULL THEN 1 ELSE 2 END
        LIMIT 1
    """)
    Mono<CountryJurisdictionEntity> findActive(String countryCode, String regionCode, String cityCode);
}