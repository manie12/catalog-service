package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.ProductEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductRepository extends ReactiveCrudRepository<ProductEntity, UUID> {

    Mono<ProductEntity> findByCode(String code);

    Flux<ProductEntity> findByProductTypeId(UUID productTypeId);

    Flux<ProductEntity> findByParentProductId(UUID parentProductId);

    Flux<ProductEntity> findByStatus(RecordStatus status);

    Flux<ProductEntity> findByIsActiveTrue();

    Flux<ProductEntity> findByIsSellableTrue();

    Mono<Boolean> existsByCode(String code);
}