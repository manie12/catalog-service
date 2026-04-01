package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.MarketSegmentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface MarketSegmentRepository extends ReactiveCrudRepository<MarketSegmentEntity, UUID> {
    Mono<MarketSegmentEntity> findByCode(String code);
    Flux<MarketSegmentEntity> findByStatus(RecordStatus status);
    Mono<Boolean> existsByCode(String code);
}
