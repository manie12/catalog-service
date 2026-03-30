package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.TaxRuleEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface TaxRuleRepository extends ReactiveCrudRepository<TaxRuleEntity, UUID> {

    Mono<TaxRuleEntity> findByCode(String code);

    Flux<TaxRuleEntity> findByTaxClassId(UUID taxClassId);

    Flux<TaxRuleEntity> findByTaxClassIdOrderByPriorityAsc(UUID taxClassId);

    Flux<TaxRuleEntity> findByStatus(RecordStatus status);

    @Query("""
        SELECT *
        FROM tax_rules
        WHERE tax_class_id = :taxClassId
          AND status = 'ACTIVE'
          AND (effective_from <= :businessTime)
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY priority ASC, created_at ASC
    """)
    Flux<TaxRuleEntity> findActiveByTaxClassId(UUID taxClassId, OffsetDateTime businessTime);
}