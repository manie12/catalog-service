package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.ProductVariantEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductVariantRepository extends ReactiveCrudRepository<ProductVariantEntity, UUID> {

    Mono<ProductVariantEntity> findByCode(String code);

    Flux<ProductVariantEntity> findByProductId(UUID productId);

    Flux<ProductVariantEntity> findByProductIdAndStatus(UUID productId, RecordStatus status);

    Flux<ProductVariantEntity> findByProductIdAndIsActiveTrue(UUID productId);

    Mono<ProductVariantEntity> findByProductIdAndIsDefaultTrue(UUID productId);

    Mono<Boolean> existsByCode(String code);
}