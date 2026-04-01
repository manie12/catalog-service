package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.EligibilityRule.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.EligibilityRuleEntity;
import io.catalog.catalog.repository.EligibilityRuleRepository;
import io.catalog.catalog.service.EligibilityRuleService;
import io.catalog.catalog.util.EligibilityRuleValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class EligibilityRuleServiceImpl implements EligibilityRuleService {
    private final SharedUtils sharedUtils;
    private final EligibilityRuleRepository repository;
    private final ReactiveTx reactiveTx;
    private final EligibilityRuleValidator validator;

    public EligibilityRuleServiceImpl(SharedUtils sharedUtils, EligibilityRuleRepository repository, ReactiveTx reactiveTx, EligibilityRuleValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<EligibilityRuleResponse> createRule(String requestId, EligibilityRuleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_RULE_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createRule] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createRule] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createRule] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<EligibilityRuleResponse> updateRule(String requestId, UUID id, EligibilityRuleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_RULE_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<EligibilityRuleResponse> getRule(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private EligibilityRuleEntity toNew(EligibilityRuleCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return EligibilityRuleEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .description(sharedUtils.normalizeText(r.getDescription())).factName(r.getFactName())
                .operator(r.getOperator()).comparisonValue(r.getComparisonValue())
                .priority(r.getPriority() != null ? r.getPriority() : 0)
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE)
                .effectiveFrom(r.getEffectiveFrom()).effectiveTo(r.getEffectiveTo()).createdAt(now).updatedAt(now).build();
    }

    private EligibilityRuleEntity applyUpdates(EligibilityRuleEntity e, EligibilityRuleUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setDescription(sharedUtils.normalizeText(r.getDescription()));
        if (r.getOperator() != null) e.setOperator(r.getOperator());
        if (r.getComparisonValue() != null) e.setComparisonValue(r.getComparisonValue());
        if (r.getPriority() != null) e.setPriority(r.getPriority());
        if (r.getStatus() != null) e.setStatus(r.getStatus());
        e.setEffectiveFrom(r.getEffectiveFrom()); e.setEffectiveTo(r.getEffectiveTo());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private EligibilityRuleResponse toResponse(EligibilityRuleEntity e) {
        return EligibilityRuleResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).factName(e.getFactName()).operator(e.getOperator())
                .comparisonValue(e.getComparisonValue()).priority(e.getPriority()).status(e.getStatus())
                .effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
