package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.PriceList.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceListEntity;
import io.catalog.catalog.repository.PriceListRepository;
import io.catalog.catalog.service.PriceListService;
import io.catalog.catalog.util.PriceListValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class PriceListServiceImpl implements PriceListService {
    private final SharedUtils sharedUtils;
    private final PriceListRepository repository;
    private final ReactiveTx reactiveTx;
    private final PriceListValidator validator;

    public PriceListServiceImpl(SharedUtils sharedUtils, PriceListRepository repository, ReactiveTx reactiveTx, PriceListValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<PriceListResponse> createPriceList(String requestId, PriceListCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createPriceList] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createPriceList] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createPriceList] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<PriceListResponse> updatePriceList(String requestId, UUID id, PriceListUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updatePriceList] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updatePriceList] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<PriceListResponse> getPriceList(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getPriceList] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getPriceList] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private PriceListEntity toNew(PriceListCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return PriceListEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .channelId(r.getChannelId()).marketSegmentId(r.getMarketSegmentId()).currencyCode(r.getCurrencyCode())
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE)
                .priority(r.getPriority() != null ? r.getPriority() : 0)
                .effectiveFrom(r.getEffectiveFrom()).effectiveTo(r.getEffectiveTo()).notes(r.getNotes())
                .createdAt(now).updatedAt(now).build();
    }

    private PriceListEntity applyUpdates(PriceListEntity e, PriceListUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setChannelId(r.getChannelId());
        e.setMarketSegmentId(r.getMarketSegmentId());
        if (r.getCurrencyCode() != null) e.setCurrencyCode(r.getCurrencyCode());
        if (r.getStatus() != null) e.setStatus(r.getStatus());
        if (r.getPriority() != null) e.setPriority(r.getPriority());
        e.setEffectiveFrom(r.getEffectiveFrom()); e.setEffectiveTo(r.getEffectiveTo()); e.setNotes(r.getNotes());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private PriceListResponse toResponse(PriceListEntity e) {
        return PriceListResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .channelId(e.getChannelId()).marketSegmentId(e.getMarketSegmentId()).currencyCode(e.getCurrencyCode())
                .status(e.getStatus()).priority(e.getPriority()).effectiveFrom(e.getEffectiveFrom())
                .effectiveTo(e.getEffectiveTo()).notes(e.getNotes()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
