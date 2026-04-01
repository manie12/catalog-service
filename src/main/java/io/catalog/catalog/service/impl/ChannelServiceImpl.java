package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Channel.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ChannelEntity;
import io.catalog.catalog.repository.ChannelRepository;
import io.catalog.catalog.service.ChannelService;
import io.catalog.catalog.util.ChannelValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class ChannelServiceImpl implements ChannelService {
    private final SharedUtils sharedUtils;
    private final ChannelRepository repository;
    private final ReactiveTx reactiveTx;
    private final ChannelValidator validator;

    public ChannelServiceImpl(SharedUtils sharedUtils, ChannelRepository repository, ReactiveTx reactiveTx, ChannelValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<ChannelResponse> createChannel(String requestId, ChannelCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.CHANNEL_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createChannel] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createChannel] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createChannel] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<ChannelResponse> updateChannel(String requestId, UUID id, ChannelUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.CHANNEL_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateChannel] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateChannel] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<ChannelResponse> getChannel(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getChannel] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getChannel] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private ChannelEntity toNew(ChannelCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ChannelEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .description(sharedUtils.normalizeText(r.getDescription()))
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE)
                .sortOrder(r.getSortOrder() != null ? r.getSortOrder() : 0).createdAt(now).updatedAt(now).build();
    }

    private ChannelEntity applyUpdates(ChannelEntity e, ChannelUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setDescription(sharedUtils.normalizeText(r.getDescription()));
        if (r.getStatus() != null) e.setStatus(r.getStatus());
        if (r.getSortOrder() != null) e.setSortOrder(r.getSortOrder());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private ChannelResponse toResponse(ChannelEntity e) {
        return ChannelResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).status(e.getStatus()).sortOrder(e.getSortOrder())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
