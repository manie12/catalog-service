package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.TaxRule.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.TaxRuleEntity;
import io.catalog.catalog.repository.TaxRuleRepository;
import io.catalog.catalog.service.TaxRuleService;
import io.catalog.catalog.util.SharedUtils;
import io.catalog.catalog.util.TaxRuleValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class TaxRuleServiceImpl implements TaxRuleService {
    private final SharedUtils sharedUtils;
    private final TaxRuleRepository repository;
    private final ReactiveTx reactiveTx;
    private final TaxRuleValidator validator;

    public TaxRuleServiceImpl(SharedUtils sharedUtils, TaxRuleRepository repository, ReactiveTx reactiveTx, TaxRuleValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<TaxRuleResponse> createTaxRule(String requestId, TaxRuleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(validator.validateTaxClass(request.getTaxClassId()))
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createTaxRule] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createTaxRule] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createTaxRule] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<TaxRuleResponse> updateTaxRule(String requestId, UUID id, TaxRuleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateTaxRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateTaxRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<TaxRuleResponse> getTaxRule(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getTaxRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getTaxRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private TaxRuleEntity toNew(TaxRuleCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return TaxRuleEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .taxClassId(r.getTaxClassId()).countryCode(r.getCountryCode()).regionCode(r.getRegionCode())
                .cityCode(r.getCityCode()).taxRate(r.getTaxRate()).applicationMode(r.getApplicationMode())
                .channelId(r.getChannelId()).marketSegmentId(r.getMarketSegmentId())
                .effectiveFrom(r.getEffectiveFrom()).effectiveTo(r.getEffectiveTo())
                .priority(r.getPriority() != null ? r.getPriority() : 0).conditionExpression(r.getConditionExpression())
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE).createdAt(now).updatedAt(now).build();
    }

    private TaxRuleEntity applyUpdates(TaxRuleEntity e, TaxRuleUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); if (r.getTaxClassId() != null) e.setTaxClassId(r.getTaxClassId());
        if (r.getRegionCode() != null) e.setRegionCode(r.getRegionCode()); if (r.getCityCode() != null) e.setCityCode(r.getCityCode());
        if (r.getTaxRate() != null) e.setTaxRate(r.getTaxRate()); if (r.getApplicationMode() != null) e.setApplicationMode(r.getApplicationMode());
        e.setChannelId(r.getChannelId()); e.setMarketSegmentId(r.getMarketSegmentId());
        e.setEffectiveFrom(r.getEffectiveFrom()); e.setEffectiveTo(r.getEffectiveTo());
        if (r.getPriority() != null) e.setPriority(r.getPriority()); if (r.getConditionExpression() != null) e.setConditionExpression(r.getConditionExpression());
        if (r.getStatus() != null) e.setStatus(r.getStatus()); e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private TaxRuleResponse toResponse(TaxRuleEntity e) {
        return TaxRuleResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .taxClassId(e.getTaxClassId()).countryCode(e.getCountryCode()).regionCode(e.getRegionCode())
                .cityCode(e.getCityCode()).taxRate(e.getTaxRate()).applicationMode(e.getApplicationMode())
                .channelId(e.getChannelId()).marketSegmentId(e.getMarketSegmentId())
                .effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo()).priority(e.getPriority())
                .conditionExpression(e.getConditionExpression()).status(e.getStatus())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
