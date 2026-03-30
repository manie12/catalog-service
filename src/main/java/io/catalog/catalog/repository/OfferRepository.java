package io.catalog.catalog.repository;


import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.OfferEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface OfferRepository extends ReactiveCrudRepository<OfferEntity, UUID> {

    Mono<OfferEntity> findByCode(String code);

    Flux<OfferEntity> findByProductId(UUID productId);

    Flux<OfferEntity> findByProductVariantId(UUID productVariantId);

    Flux<OfferEntity> findByChannelId(UUID channelId);

    Flux<OfferEntity> findByMarketSegmentId(UUID marketSegmentId);

    Flux<OfferEntity> findByProductIdAndStatus(UUID productId, RecordStatus status);

    Flux<OfferEntity> findByProductIdAndIsActiveTrue(UUID productId);

    Flux<OfferEntity> findByProductIdAndProductVariantId(UUID productId, UUID productVariantId);

    Mono<Boolean> existsByCode(String code);
}