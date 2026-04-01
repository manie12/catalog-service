package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Offer.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.OfferEntity;
import io.catalog.catalog.repository.OfferRepository;
import io.catalog.catalog.service.OfferService;
import io.catalog.catalog.util.OfferValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class OfferServiceImpl implements OfferService {
    private final SharedUtils sharedUtils;
    private final OfferRepository repository;
    private final ReactiveTx reactiveTx;
    private final OfferValidator validator;

    public OfferServiceImpl(SharedUtils sharedUtils, OfferRepository repository, ReactiveTx reactiveTx, OfferValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<OfferResponse> createOffer(String requestId, OfferCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.OFFER_CRUD_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createOffer] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createOffer] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createOffer] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<OfferResponse> updateOffer(String requestId, UUID id, OfferUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.OFFER_CRUD_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateOffer] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateOffer] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<OfferResponse> getOffer(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getOffer] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getOffer] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private OfferEntity toNew(OfferCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return OfferEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .productId(r.getProductId()).productVariantId(r.getProductVariantId())
                .channelId(r.getChannelId()).marketSegmentId(r.getMarketSegmentId())
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE)
                .isActive(sharedUtils.defaultBoolean(r.getIsActive(), true))
                .isSellable(sharedUtils.defaultBoolean(r.getIsSellable(), true))
                .salesStartAt(r.getSalesStartAt()).salesEndAt(r.getSalesEndAt())
                .usageStartAt(r.getUsageStartAt()).usageEndAt(r.getUsageEndAt())
                .minQuantity(r.getMinQuantity()).maxQuantity(r.getMaxQuantity())
                .currencyCode(r.getCurrencyCode()).priority(r.getPriority() != null ? r.getPriority() : 0)
                .externalReference(r.getExternalReference()).notes(r.getNotes())
                .createdAt(now).updatedAt(now).build();
    }

    private OfferEntity applyUpdates(OfferEntity e, OfferUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setChannelId(r.getChannelId());
        e.setMarketSegmentId(r.getMarketSegmentId()); if (r.getStatus() != null) e.setStatus(r.getStatus());
        if (r.getIsActive() != null) e.setIsActive(r.getIsActive()); if (r.getIsSellable() != null) e.setIsSellable(r.getIsSellable());
        e.setSalesStartAt(r.getSalesStartAt()); e.setSalesEndAt(r.getSalesEndAt());
        e.setUsageStartAt(r.getUsageStartAt()); e.setUsageEndAt(r.getUsageEndAt());
        e.setMinQuantity(r.getMinQuantity()); e.setMaxQuantity(r.getMaxQuantity());
        if (r.getCurrencyCode() != null) e.setCurrencyCode(r.getCurrencyCode());
        if (r.getPriority() != null) e.setPriority(r.getPriority());
        e.setExternalReference(r.getExternalReference()); e.setNotes(r.getNotes());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private OfferResponse toResponse(OfferEntity e) {
        return OfferResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .productId(e.getProductId()).productVariantId(e.getProductVariantId())
                .channelId(e.getChannelId()).marketSegmentId(e.getMarketSegmentId())
                .status(e.getStatus()).isActive(e.getIsActive()).isSellable(e.getIsSellable())
                .salesStartAt(e.getSalesStartAt()).salesEndAt(e.getSalesEndAt())
                .usageStartAt(e.getUsageStartAt()).usageEndAt(e.getUsageEndAt())
                .minQuantity(e.getMinQuantity()).maxQuantity(e.getMaxQuantity())
                .currencyCode(e.getCurrencyCode()).priority(e.getPriority())
                .externalReference(e.getExternalReference()).notes(e.getNotes())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
