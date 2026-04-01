package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.TaxRuleEntity;
import io.catalog.catalog.repository.TaxClassRepository;
import io.catalog.catalog.repository.TaxRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class TaxRuleValidator {
    private final SharedUtils sharedUtils;
    private final TaxRuleRepository repository;
    private final TaxClassRepository taxClassRepository;

    public Mono<Void> ensureUniqueCode(String code, UUID ignoreId) {
        if (sharedUtils.isNullOrEmptyOrBlank(code)) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_CODE_REQUIRED));
        return repository.findByCode(code).flatMap(e -> {
            if (ignoreId != null && ignoreId.equals(e.getId())) return Mono.empty();
            return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_ALREADY_EXISTS));
        }).then();
    }

    public Mono<Void> validateTaxClass(UUID taxClassId) {
        if (taxClassId == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_TAX_CLASS_ID_REQUIRED));
        return taxClassRepository.findById(taxClassId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_CRUD_NOT_FOUND))).then();
    }

    public Mono<TaxRuleEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_CRUD_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_CRUD_NOT_FOUND)));
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
