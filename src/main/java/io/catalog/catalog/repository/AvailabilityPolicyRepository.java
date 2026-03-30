package io.catalog.catalog.repository;


import io.catalog.catalog.datatype.AvailabilityMode;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.AvailabilityPolicyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AvailabilityPolicyRepository extends ReactiveCrudRepository<AvailabilityPolicyEntity, UUID> {

    Mono<AvailabilityPolicyEntity> findByCode(String code);

    Flux<AvailabilityPolicyEntity> findByAvailabilityMode(AvailabilityMode availabilityMode);

    Flux<AvailabilityPolicyEntity> findByStatus(RecordStatus status);

    Flux<AvailabilityPolicyEntity> findBySourceDomain(String sourceDomain);

    Mono<Boolean> existsByCode(String code);
}