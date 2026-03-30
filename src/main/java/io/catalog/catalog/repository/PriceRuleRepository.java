package io.catalog.catalog.repository;

import io.catalog.catalog.model.PriceRuleEntity;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface PriceRuleRepository
{
    Mono<PriceRuleEntity> findApplicableByOfferId(UUID offerId, OffsetDateTime businessTime);

}
