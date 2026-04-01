package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.ContentType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.ProductContentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductContentRepository extends ReactiveCrudRepository<ProductContentEntity, UUID> {

    Flux<ProductContentEntity> findByProductId(UUID productId);

    Flux<ProductContentEntity> findByProductVariantId(UUID productVariantId);

    Flux<ProductContentEntity> findByOfferId(UUID offerId);

    Flux<ProductContentEntity> findByScopeType(ProductScopeType scopeType);

    Flux<ProductContentEntity> findByStatus(RecordStatus status);

    Mono<ProductContentEntity> findByProductIdAndContentTypeAndLanguageCode(UUID productId, ContentType contentType, String languageCode);

    Mono<ProductContentEntity> findByProductVariantIdAndContentTypeAndLanguageCode(UUID productVariantId, ContentType contentType, String languageCode);

    Mono<ProductContentEntity> findByOfferIdAndContentTypeAndLanguageCode(UUID offerId, ContentType contentType, String languageCode);
}
