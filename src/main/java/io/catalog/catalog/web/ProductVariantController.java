package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantCreateRequest;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantResponse;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantUpdateRequest;
import io.catalog.catalog.service.ProductVariantService;
import io.catalog.catalog.util.ProductVariantValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/products/{productId}/variants", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductVariantController {

    private final ProductVariantValidator productVariantValidator;
    private final ProductVariantService productVariantService;

    public ProductVariantController(ProductVariantValidator productVariantValidator,
                                    ProductVariantService productVariantService) {
        this.productVariantValidator = productVariantValidator;
        this.productVariantService = productVariantService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductVariantResponse>>> createVariant(
            @PathVariable("productId") UUID productId,
            @Valid @RequestBody ProductVariantCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productVariantValidator.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createVariant", requestId, productId, null, request.getCode());
        return productVariantService.createVariant(requestId, productId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{variantId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductVariantResponse>>> updateVariant(
            @PathVariable("productId") UUID productId,
            @PathVariable("variantId") UUID variantId,
            @Valid @RequestBody ProductVariantUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productVariantValidator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateVariant", requestId, productId, variantId, request != null ? request.getCode() : null);
        return productVariantService.updateVariant(requestId, productId, variantId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{variantId}")
    public Mono<ResponseEntity<HttpResponse<ProductVariantResponse>>> getVariant(
            @PathVariable("productId") UUID productId,
            @PathVariable("variantId") UUID variantId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productVariantValidator.resolveRequestId(headerRequestId, null);
        logRequest("getVariant", requestId, productId, variantId, null);
        return productVariantService.getVariant(requestId, productId, variantId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID productId, UUID variantId, String code) {
        log.info("[{}] Received requestId={} productId={} variantId={} code={}", operation, requestId, productId, variantId, code);
    }
}
