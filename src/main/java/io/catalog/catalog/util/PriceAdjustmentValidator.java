package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceAdjustmentEntity;
import io.catalog.catalog.repository.PriceAdjustmentRepository;
import io.catalog.catalog.repository.PriceRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class PriceAdjustmentValidator {
    private final SharedUtils sharedUtils;
    private final PriceAdjustmentRepository repository;
    private final PriceRuleRepository priceRuleRepository;

    public Mono<Void> validatePriceRule(UUID priceRuleId) {
        if (priceRuleId == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_RULE_ID_REQUIRED));
        return priceRuleRepository.findById(priceRuleId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_CRUD_NOT_FOUND))).then();
    }

    public Mono<PriceAdjustmentEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_NOT_FOUND)));
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
