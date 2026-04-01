package io.catalog.catalog.repository;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.PriceAdjustmentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface PriceAdjustmentRepository extends ReactiveCrudRepository<PriceAdjustmentEntity, UUID> {
    Flux<PriceAdjustmentEntity> findByPriceRuleId(UUID priceRuleId);
    Flux<PriceAdjustmentEntity> findByStatus(RecordStatus status);
    Flux<PriceAdjustmentEntity> findByPriceRuleIdAndStatus(UUID priceRuleId, RecordStatus status);
}
