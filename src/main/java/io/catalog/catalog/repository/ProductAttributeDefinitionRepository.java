package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.ProductAttributeDefinitionEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductAttributeDefinitionRepository extends ReactiveCrudRepository<ProductAttributeDefinitionEntity, UUID> {

    Mono<ProductAttributeDefinitionEntity> findByCode(String code);

    Flux<ProductAttributeDefinitionEntity> findByStatus(RecordStatus status);

    Flux<ProductAttributeDefinitionEntity> findByAppliesTo(ProductScopeType appliesTo);

    Mono<Boolean> existsByCode(String code);
}
