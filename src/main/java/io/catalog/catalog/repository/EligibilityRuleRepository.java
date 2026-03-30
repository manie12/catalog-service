package io.catalog.catalog.repository;


import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.EligibilityRuleEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface EligibilityRuleRepository extends ReactiveCrudRepository<EligibilityRuleEntity, UUID> {

    Mono<EligibilityRuleEntity> findByCode(String code);

    Flux<EligibilityRuleEntity> findByFactName(String factName);

    Flux<EligibilityRuleEntity> findByOperator(EligibilityOperator operator);

    Flux<EligibilityRuleEntity> findByStatus(RecordStatus status);

    Flux<EligibilityRuleEntity> findByFactNameAndStatus(String factName, RecordStatus status);

    Mono<Boolean> existsByCode(String code);
}