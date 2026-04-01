package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.BundleEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BundleRepository extends ReactiveCrudRepository<BundleEntity, UUID> {
    Mono<BundleEntity> findByBundleProductId(UUID bundleProductId);
    Flux<BundleEntity> findByStatus(RecordStatus status);
    Mono<Boolean> existsByBundleProductId(UUID bundleProductId);
}
