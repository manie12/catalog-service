package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.CatalogItemRequest.CatalogItemRequest;
import io.catalog.catalog.dto.pojo.CatalogItemResponse.CatalogItemResponse;
import io.catalog.catalog.model.ChannelEntity;
import io.catalog.catalog.model.CountryJurisdictionEntity;
import io.catalog.catalog.model.TenantEntity;
import io.catalog.catalog.service.CatalogService;
import io.catalog.catalog.util.CatalogValidator;
import io.catalog.catalog.util.SharedUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/catalog", produces = MediaType.APPLICATION_JSON_VALUE)
public class CatalogController {
    private final SharedUtils sharedUtils;
    private final CatalogService catalogService;
    private final CatalogValidator catalogValidator;

    public CatalogController(SharedUtils sharedUtils, CatalogService catalogService, CatalogValidator catalogValidator) {
        this.sharedUtils = sharedUtils;
        this.catalogService = catalogService;
        this.catalogValidator = catalogValidator;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<CatalogItemResponse>>> createCatalogItem(
            @RequestBody @Valid CatalogItemRequest request
    ) {
        String requestId = resolveRequestId(request);
        logRequestReceived(request, requestId);

        Mono<TenantEntity> tenantMono = catalogValidator.validateTenant(request.getTenantId());
        Mono<ChannelEntity> channelMono = catalogValidator.validateChannel(request.getChannelCode());
        Mono<CountryJurisdictionEntity> jurisdictionMono = catalogValidator.validateCountryJurisdiction(
                request.getCountryCode(),
                request.getRegionCode(),
                request.getCityCode()
        );

        return Mono.zip(tenantMono, channelMono, jurisdictionMono)
                .flatMap(tuple -> catalogService.createCatalogItem(
                        requestId,
                        request,
                        tuple.getT1(),
                        tuple.getT2(),
                        tuple.getT3()
                ))
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private String resolveRequestId(CatalogItemRequest request) {
        if (request == null || this.sharedUtils.isNullOrEmptyOrBlank(request.getRequestId())) {
            return UUID.randomUUID().toString();
        }
        return request.getRequestId();
    }

    private void logRequestReceived(CatalogItemRequest request, String requestId) {
        if (request == null) {
            return;
        }
        String productCode = request.getProduct() != null ? request.getProduct().getCode() : null;
        String variantCode = request.getVariant() != null ? request.getVariant().getCode() : null;
        String offerCode = request.getOffer() != null ? request.getOffer().getCode() : null;

        log.info("[createCatalogItem] Received requestId={}, tenantId={}, channelCode={}, productCode={}, variantCode={}, offerCode={}",
                requestId,
                request.getTenantId(),
                request.getChannelCode(),
                productCode,
                variantCode,
                offerCode);
    }
}
