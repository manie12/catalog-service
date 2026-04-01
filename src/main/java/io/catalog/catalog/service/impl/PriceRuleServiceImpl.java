package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.PriceRule.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceRuleEntity;
import io.catalog.catalog.repository.PriceRuleRepository;
import io.catalog.catalog.service.PriceRuleService;
import io.catalog.catalog.util.PriceRuleValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class PriceRuleServiceImpl implements PriceRuleService {
    private final SharedUtils sharedUtils;
    private final PriceRuleRepository repository;
    private final ReactiveTx reactiveTx;
    private final PriceRuleValidator validator;

    public PriceRuleServiceImpl(SharedUtils sharedUtils, PriceRuleRepository repository, ReactiveTx reactiveTx, PriceRuleValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<PriceRuleResponse> createRule(String requestId, PriceRuleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_CRUD_REQUEST_REQUIRED));
        return validator.validatePriceList(request.getPriceListId())
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createRule] requestId={} priceListId={}", requestId, request.getPriceListId()))
                .doOnSuccess(r -> log.info("[createRule] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createRule] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<PriceRuleResponse> updateRule(String requestId, UUID id, PriceRuleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_CRUD_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<PriceRuleResponse> getRule(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private PriceRuleEntity toNew(PriceRuleCreateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return PriceRuleEntity.builder().priceListId(r.getPriceListId()).offerId(r.getOfferId())
                .productId(r.getProductId()).productVariantId(r.getProductVariantId()).ruleType(r.getRuleType())
                .ruleName(r.getRuleName()).basePrice(r.getBasePrice()).minQuantity(r.getMinQuantity()).maxQuantity(r.getMaxQuantity())
                .saleStartAt(r.getSaleStartAt()).saleEndAt(r.getSaleEndAt()).usageStartAt(r.getUsageStartAt()).usageEndAt(r.getUsageEndAt())
                .dayOfWeekMask(r.getDayOfWeekMask()).priority(r.getPriority() != null ? r.getPriority() : 0)
                .stopFurtherProcessing(sharedUtils.defaultBoolean(r.getStopFurtherProcessing(), false))
                .conditionExpression(r.getConditionExpression()).notes(r.getNotes())
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE).createdAt(now).updatedAt(now).build();
    }

    private PriceRuleEntity applyUpdates(PriceRuleEntity e, PriceRuleUpdateRequest r) {
        e.setOfferId(r.getOfferId()); e.setProductId(r.getProductId()); e.setProductVariantId(r.getProductVariantId());
        if (r.getRuleType() != null) e.setRuleType(r.getRuleType()); if (r.getRuleName() != null) e.setRuleName(r.getRuleName());
        if (r.getBasePrice() != null) e.setBasePrice(r.getBasePrice()); e.setMinQuantity(r.getMinQuantity()); e.setMaxQuantity(r.getMaxQuantity());
        e.setSaleStartAt(r.getSaleStartAt()); e.setSaleEndAt(r.getSaleEndAt()); e.setUsageStartAt(r.getUsageStartAt()); e.setUsageEndAt(r.getUsageEndAt());
        if (r.getDayOfWeekMask() != null) e.setDayOfWeekMask(r.getDayOfWeekMask()); if (r.getPriority() != null) e.setPriority(r.getPriority());
        if (r.getStopFurtherProcessing() != null) e.setStopFurtherProcessing(r.getStopFurtherProcessing());
        if (r.getConditionExpression() != null) e.setConditionExpression(r.getConditionExpression()); if (r.getNotes() != null) e.setNotes(r.getNotes());
        if (r.getStatus() != null) e.setStatus(r.getStatus()); e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private PriceRuleResponse toResponse(PriceRuleEntity e) {
        return PriceRuleResponse.builder().id(e.getId()).priceListId(e.getPriceListId()).offerId(e.getOfferId())
                .productId(e.getProductId()).productVariantId(e.getProductVariantId()).ruleType(e.getRuleType())
                .ruleName(e.getRuleName()).basePrice(e.getBasePrice()).minQuantity(e.getMinQuantity()).maxQuantity(e.getMaxQuantity())
                .saleStartAt(e.getSaleStartAt()).saleEndAt(e.getSaleEndAt()).usageStartAt(e.getUsageStartAt()).usageEndAt(e.getUsageEndAt())
                .dayOfWeekMask(e.getDayOfWeekMask()).priority(e.getPriority()).stopFurtherProcessing(e.getStopFurtherProcessing())
                .conditionExpression(e.getConditionExpression()).notes(e.getNotes()).status(e.getStatus())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
