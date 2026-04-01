package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.CatalogItemRequest.CatalogItemRequest;
import io.catalog.catalog.dto.pojo.CatalogItemResponse.CatalogItemResponse;
import io.catalog.catalog.model.ChannelEntity;
import io.catalog.catalog.model.CountryJurisdictionEntity;
import io.catalog.catalog.model.TenantEntity;
import io.catalog.catalog.service.CatalogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class CatalogServiceImpl implements CatalogService {

    private final ReactiveTx reactiveTx;

    public CatalogServiceImpl(ReactiveTx reactiveTx) {
        this.reactiveTx = reactiveTx;
    }

    @Override
    public Mono<CatalogItemResponse> createCatalogItem(String requestId,
                                                       CatalogItemRequest request,
                                                       TenantEntity tenant,
                                                       ChannelEntity channel,
                                                       CountryJurisdictionEntity jurisdiction) {
        return reactiveTx.required(() -> Mono.fromSupplier(() -> buildResponse(request, tenant, channel)))
                .doOnSubscribe(s -> log.info("[createCatalogItem] TX start requestId={} tenantId={} channelCode={} jurisdiction={}",
                        requestId,
                        tenant != null ? tenant.getId() : null,
                        channel != null ? channel.getCode() : null,
                        jurisdiction != null ? jurisdiction.getCountryCode() : null))
                .doOnSuccess(resp -> log.info("[createCatalogItem] TX success requestId={} tenantId={} productCode={} offerCode={}",
                        requestId,
                        tenant != null ? tenant.getId() : null,
                        resp != null && resp.getProduct() != null ? resp.getProduct().getCode() : null,
                        resp != null && resp.getOffer() != null ? resp.getOffer().getCode() : null))
                .doOnError(ex -> log.error("[createCatalogItem] TX failed requestId={} tenantId={} error={}",
                        requestId,
                        tenant != null ? tenant.getId() : null,
                        ex.getMessage(), ex));
    }

    private CatalogItemResponse buildResponse(CatalogItemRequest request,
                                              TenantEntity tenant,
                                              ChannelEntity channel) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (request == null) {
            return CatalogItemResponse.builder()
                    .tenantId(tenant != null ? tenant.getId() : null)
                    .channelCode(channel != null ? channel.getCode() : null)
                    .createdAt(now)
                    .build();
        }

        return CatalogItemResponse.builder()
                .tenantId(tenant != null ? tenant.getId() : null)
                .channelCode(channel != null ? channel.getCode() : null)
                .product(toProductSummary(request.getProduct()))
                .variant(toVariantSummary(request.getVariant()))
                .offer(toOfferSummary(request.getOffer()))
                .priceList(toPriceListSummary(request.getPriceList()))
                .priceRule(toPriceRuleSummary(request.getPriceRule()))
                .taxRule(toTaxRuleSummary(request.getTax()))
                .availabilityPolicy(toAvailabilitySummary(request.getAvailability()))
                .eligibilityRules(toEligibilitySummaries(request.getEligibility()))
                .contentCount(request.getContent() != null ? request.getContent().size() : 0)
                .mediaCount(request.getMedia() != null ? request.getMedia().size() : 0)
                .createdAt(now)
                .build();
    }

    private CatalogItemResponse.ProductSummary toProductSummary(CatalogItemRequest.ProductPayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.ProductSummary.builder()
                .code(payload.getCode())
                .name(payload.getName())
                .status(defaultStatus(payload.getStatus()))
                .build();
    }

    private CatalogItemResponse.VariantSummary toVariantSummary(CatalogItemRequest.VariantPayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.VariantSummary.builder()
                .code(payload.getCode())
                .name(payload.getName())
                .status(defaultStatus(payload.getStatus()))
                .build();
    }

    private CatalogItemResponse.OfferSummary toOfferSummary(CatalogItemRequest.OfferPayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.OfferSummary.builder()
                .code(payload.getCode())
                .name(payload.getName())
                .currencyCode(payload.getCurrencyCode())
                .status(defaultStatus(payload.getStatus()))
                .build();
    }

    private CatalogItemResponse.PriceListSummary toPriceListSummary(CatalogItemRequest.PriceListPayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.PriceListSummary.builder()
                .code(payload.getCode())
                .currencyCode(payload.getCurrencyCode())
                .status(defaultStatus(payload.getStatus()))
                .build();
    }

    private CatalogItemResponse.PriceRuleSummary toPriceRuleSummary(CatalogItemRequest.PriceRulePayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.PriceRuleSummary.builder()
                .ruleName(payload.getRuleName())
                .basePrice(payload.getBasePrice())
                .status(RecordStatus.ACTIVE)
                .build();
    }

    private CatalogItemResponse.TaxRuleSummary toTaxRuleSummary(CatalogItemRequest.TaxPayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.TaxRuleSummary.builder()
                .taxRate(payload.getTaxRate())
                .applicationMode(payload.getApplicationMode())
                .status(RecordStatus.ACTIVE)
                .build();
    }

    private CatalogItemResponse.AvailabilityPolicySummary toAvailabilitySummary(CatalogItemRequest.AvailabilityPayload payload) {
        if (payload == null) {
            return null;
        }
        return CatalogItemResponse.AvailabilityPolicySummary.builder()
                .code(payload.getPolicyCode())
                .availabilityMode(payload.getAvailabilityMode())
                .status(defaultStatus(payload.getStatus()))
                .build();
    }

    private List<CatalogItemResponse.EligibilityRuleSummary> toEligibilitySummaries(List<CatalogItemRequest.EligibilityPayload> payloads) {
        if (payloads == null || payloads.isEmpty()) {
            return Collections.emptyList();
        }
        return payloads.stream()
                .map(rule -> CatalogItemResponse.EligibilityRuleSummary.builder()
                        .code(rule.getCode())
                        .status(defaultStatus(rule.getStatus()))
                        .build())
                .toList();
    }

    private RecordStatus defaultStatus(RecordStatus status) {
        return status != null ? status : RecordStatus.ACTIVE;
    }
}
