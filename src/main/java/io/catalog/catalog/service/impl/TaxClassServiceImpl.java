package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.TaxClass.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.TaxClassEntity;
import io.catalog.catalog.repository.TaxClassRepository;
import io.catalog.catalog.service.TaxClassService;
import io.catalog.catalog.util.SharedUtils;
import io.catalog.catalog.util.TaxClassValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class TaxClassServiceImpl implements TaxClassService {
    private final SharedUtils sharedUtils;
    private final TaxClassRepository repository;
    private final ReactiveTx reactiveTx;
    private final TaxClassValidator validator;

    public TaxClassServiceImpl(SharedUtils sharedUtils, TaxClassRepository repository, ReactiveTx reactiveTx, TaxClassValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<TaxClassResponse> createTaxClass(String requestId, TaxClassCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createTaxClass] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createTaxClass] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createTaxClass] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<TaxClassResponse> updateTaxClass(String requestId, UUID id, TaxClassUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateTaxClass] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateTaxClass] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<TaxClassResponse> getTaxClass(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getTaxClass] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getTaxClass] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private TaxClassEntity toNew(TaxClassCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return TaxClassEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .description(sharedUtils.normalizeText(r.getDescription()))
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE).createdAt(now).updatedAt(now).build();
    }

    private TaxClassEntity applyUpdates(TaxClassEntity e, TaxClassUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setDescription(sharedUtils.normalizeText(r.getDescription()));
        if (r.getStatus() != null) e.setStatus(r.getStatus()); e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private TaxClassResponse toResponse(TaxClassEntity e) {
        return TaxClassResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
