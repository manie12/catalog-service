package io.catalog.catalog.repository;

import io.catalog.catalog.model.BundleItemEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BundleItemRepository extends ReactiveCrudRepository<BundleItemEntity, UUID> {
    Flux<BundleItemEntity> findByBundleId(UUID bundleId);
    Flux<BundleItemEntity> findByChildProductId(UUID childProductId);
    Mono<BundleItemEntity> findByBundleIdAndChildProductId(UUID bundleId, UUID childProductId);
}
