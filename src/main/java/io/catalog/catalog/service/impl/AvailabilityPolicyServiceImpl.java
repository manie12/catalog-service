package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.AvailabilityPolicy.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.AvailabilityPolicyEntity;
import io.catalog.catalog.repository.AvailabilityPolicyRepository;
import io.catalog.catalog.service.AvailabilityPolicyService;
import io.catalog.catalog.util.AvailabilityPolicyValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class AvailabilityPolicyServiceImpl implements AvailabilityPolicyService {
    private final SharedUtils sharedUtils;
    private final AvailabilityPolicyRepository repository;
    private final ReactiveTx reactiveTx;
    private final AvailabilityPolicyValidator validator;

    public AvailabilityPolicyServiceImpl(SharedUtils sharedUtils, AvailabilityPolicyRepository repository, ReactiveTx reactiveTx, AvailabilityPolicyValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<AvailabilityPolicyResponse> createPolicy(String requestId, AvailabilityPolicyCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_POLICY_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createPolicy] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createPolicy] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createPolicy] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<AvailabilityPolicyResponse> updatePolicy(String requestId, UUID id, AvailabilityPolicyUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_POLICY_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updatePolicy] requestId={} id={}", requestId, id))
                .doOnSuccess(r -> log.info("[updatePolicy] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[updatePolicy] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<AvailabilityPolicyResponse> getPolicy(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getPolicy] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getPolicy] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private AvailabilityPolicyEntity toNew(AvailabilityPolicyCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return AvailabilityPolicyEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .availabilityMode(r.getAvailabilityMode()).description(sharedUtils.normalizeText(r.getDescription()))
                .sourceDomain(sharedUtils.normalizeText(r.getSourceDomain())).sourceReference(sharedUtils.normalizeText(r.getSourceReference()))
                .saleStartAt(r.getSaleStartAt()).saleEndAt(r.getSaleEndAt()).usageStartAt(r.getUsageStartAt()).usageEndAt(r.getUsageEndAt())
                .conditionExpression(r.getConditionExpression()).status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE)
                .createdAt(now).updatedAt(now).build();
    }

    private AvailabilityPolicyEntity applyUpdates(AvailabilityPolicyEntity e, AvailabilityPolicyUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setAvailabilityMode(r.getAvailabilityMode());
        e.setDescription(sharedUtils.normalizeText(r.getDescription())); e.setSourceDomain(sharedUtils.normalizeText(r.getSourceDomain()));
        e.setSourceReference(sharedUtils.normalizeText(r.getSourceReference())); e.setSaleStartAt(r.getSaleStartAt());
        e.setSaleEndAt(r.getSaleEndAt()); e.setUsageStartAt(r.getUsageStartAt()); e.setUsageEndAt(r.getUsageEndAt());
        e.setConditionExpression(r.getConditionExpression()); if (r.getStatus() != null) e.setStatus(r.getStatus());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private AvailabilityPolicyResponse toResponse(AvailabilityPolicyEntity e) {
        return AvailabilityPolicyResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .availabilityMode(e.getAvailabilityMode()).description(e.getDescription()).sourceDomain(e.getSourceDomain())
                .sourceReference(e.getSourceReference()).saleStartAt(e.getSaleStartAt()).saleEndAt(e.getSaleEndAt())
                .usageStartAt(e.getUsageStartAt()).usageEndAt(e.getUsageEndAt()).conditionExpression(e.getConditionExpression())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
