package io.catalog.catalog.repository;

import io.catalog.catalog.model.PriceRuleEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface PriceRuleRepository extends ReactiveCrudRepository<PriceRuleEntity, UUID> {
    Mono<PriceRuleEntity> findApplicableByOfferId(UUID offerId, OffsetDateTime businessTime);
    Flux<PriceRuleEntity> findByPriceListId(UUID priceListId);
}
