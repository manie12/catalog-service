package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.PriceAdjustment.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceAdjustmentEntity;
import io.catalog.catalog.repository.PriceAdjustmentRepository;
import io.catalog.catalog.service.PriceAdjustmentService;
import io.catalog.catalog.util.PriceAdjustmentValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class PriceAdjustmentServiceImpl implements PriceAdjustmentService {
    private final PriceAdjustmentRepository repository;
    private final ReactiveTx reactiveTx;
    private final PriceAdjustmentValidator validator;

    public PriceAdjustmentServiceImpl(PriceAdjustmentRepository repository, ReactiveTx reactiveTx, PriceAdjustmentValidator validator) {
        this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<PriceAdjustmentResponse> createAdjustment(String requestId, PriceAdjustmentCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_REQUEST_REQUIRED));
        return validator.validatePriceRule(request.getPriceRuleId())
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAdjustment] requestId={} ruleId={}", requestId, request.getPriceRuleId()))
                .doOnSuccess(r -> log.info("[createAdjustment] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createAdjustment] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<PriceAdjustmentResponse> updateAdjustment(String requestId, UUID id, PriceAdjustmentUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAdjustment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateAdjustment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<PriceAdjustmentResponse> getAdjustment(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAdjustment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getAdjustment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private PriceAdjustmentEntity toNew(PriceAdjustmentCreateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return PriceAdjustmentEntity.builder().priceRuleId(r.getPriceRuleId()).adjustmentType(r.getAdjustmentType())
                .valueType(r.getValueType()).adjustmentValue(r.getAdjustmentValue()).adjustmentName(r.getAdjustmentName())
                .reasonCode(r.getReasonCode()).conditionExpression(r.getConditionExpression())
                .priority(r.getPriority() != null ? r.getPriority() : 0)
                .effectiveFrom(r.getEffectiveFrom()).effectiveTo(r.getEffectiveTo())
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE).createdAt(now).updatedAt(now).build();
    }

    private PriceAdjustmentEntity applyUpdates(PriceAdjustmentEntity e, PriceAdjustmentUpdateRequest r) {
        if (r.getAdjustmentType() != null) e.setAdjustmentType(r.getAdjustmentType());
        if (r.getValueType() != null) e.setValueType(r.getValueType());
        if (r.getAdjustmentValue() != null) e.setAdjustmentValue(r.getAdjustmentValue());
        if (r.getAdjustmentName() != null) e.setAdjustmentName(r.getAdjustmentName());
        if (r.getReasonCode() != null) e.setReasonCode(r.getReasonCode());
        if (r.getConditionExpression() != null) e.setConditionExpression(r.getConditionExpression());
        if (r.getPriority() != null) e.setPriority(r.getPriority());
        e.setEffectiveFrom(r.getEffectiveFrom()); e.setEffectiveTo(r.getEffectiveTo());
        if (r.getStatus() != null) e.setStatus(r.getStatus());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private PriceAdjustmentResponse toResponse(PriceAdjustmentEntity e) {
        return PriceAdjustmentResponse.builder().id(e.getId()).priceRuleId(e.getPriceRuleId())
                .adjustmentType(e.getAdjustmentType()).valueType(e.getValueType()).adjustmentValue(e.getAdjustmentValue())
                .adjustmentName(e.getAdjustmentName()).reasonCode(e.getReasonCode())
                .conditionExpression(e.getConditionExpression()).priority(e.getPriority())
                .effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
