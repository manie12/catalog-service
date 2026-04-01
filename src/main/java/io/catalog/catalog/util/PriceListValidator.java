package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceListEntity;
import io.catalog.catalog.repository.PriceListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class PriceListValidator {
    private final SharedUtils sharedUtils;
    private final PriceListRepository repository;

    public Mono<Void> ensureUniqueCode(String code, UUID ignoreId) {
        if (sharedUtils.isNullOrEmptyOrBlank(code)) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_CODE_REQUIRED));
        return repository.findByCode(code).flatMap(e -> {
            if (ignoreId != null && ignoreId.equals(e.getId())) return Mono.empty();
            return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_ALREADY_EXISTS));
        }).then();
    }

    public Mono<PriceListEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_NOT_FOUND)));
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
