package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.model.ProductAttributeValueEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductAttributeValueRepository extends ReactiveCrudRepository<ProductAttributeValueEntity, UUID> {

    Flux<ProductAttributeValueEntity> findByProductId(UUID productId);

    Flux<ProductAttributeValueEntity> findByProductVariantId(UUID productVariantId);

    Flux<ProductAttributeValueEntity> findByOfferId(UUID offerId);

    Flux<ProductAttributeValueEntity> findByAttributeDefinitionId(UUID attributeDefinitionId);

    Mono<ProductAttributeValueEntity> findByAttributeDefinitionIdAndProductId(UUID attributeDefinitionId, UUID productId);

    Mono<ProductAttributeValueEntity> findByAttributeDefinitionIdAndProductVariantId(UUID attributeDefinitionId, UUID productVariantId);

    Mono<ProductAttributeValueEntity> findByAttributeDefinitionIdAndOfferId(UUID attributeDefinitionId, UUID offerId);

    Flux<ProductAttributeValueEntity> findByScopeType(ProductScopeType scopeType);
}
