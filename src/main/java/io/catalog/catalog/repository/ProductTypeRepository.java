package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.ProductTypeEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductTypeRepository extends ReactiveCrudRepository<ProductTypeEntity, UUID> {

    Mono<ProductTypeEntity> findByCode(String code);

    Flux<ProductTypeEntity> findByStatus(RecordStatus status);

    Mono<Boolean> existsByCode(String code);
}
