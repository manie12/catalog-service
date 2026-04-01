package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceRuleEntity;
import io.catalog.catalog.repository.PriceListRepository;
import io.catalog.catalog.repository.PriceRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class PriceRuleValidator {
    private final SharedUtils sharedUtils;
    private final PriceRuleRepository repository;
    private final PriceListRepository priceListRepository;

    public Mono<Void> validatePriceList(UUID priceListId) {
        if (priceListId == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_CRUD_PRICE_LIST_ID_REQUIRED));
        return priceListRepository.findById(priceListId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_NOT_FOUND))).then();
    }

    public Mono<PriceRuleEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_CRUD_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_CRUD_NOT_FOUND)));
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
