package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.PriceListEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PriceListRepository extends ReactiveCrudRepository<PriceListEntity, UUID> {

    Mono<PriceListEntity> findByCode(String code);

    Flux<PriceListEntity> findByChannelId(UUID channelId);

    Flux<PriceListEntity> findByMarketSegmentId(UUID marketSegmentId);

    Flux<PriceListEntity> findByCurrencyCode(String currencyCode);

    Flux<PriceListEntity> findByStatus(RecordStatus status);

    Flux<PriceListEntity> findByChannelIdAndMarketSegmentId(UUID channelId, UUID marketSegmentId);

    Flux<PriceListEntity> findByChannelIdAndCurrencyCode(UUID channelId, String currencyCode);

    Flux<PriceListEntity> findByMarketSegmentIdAndCurrencyCode(UUID marketSegmentId, String currencyCode);

    Mono<Boolean> existsByCode(String code);
}