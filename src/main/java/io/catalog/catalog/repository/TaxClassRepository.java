package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.TaxClassEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TaxClassRepository extends ReactiveCrudRepository<TaxClassEntity, UUID> {

    Mono<TaxClassEntity> findByCode(String code);

    Flux<TaxClassEntity> findByStatus(RecordStatus status);

    Mono<Boolean> existsByCode(String code);
}