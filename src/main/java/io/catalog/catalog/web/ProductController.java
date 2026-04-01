package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.Product.ProductCreateRequest;
import io.catalog.catalog.dto.pojo.Product.ProductResponse;
import io.catalog.catalog.dto.pojo.Product.ProductUpdateRequest;
import io.catalog.catalog.service.ProductService;
import io.catalog.catalog.util.ProductValidators;
import io.catalog.catalog.util.SharedUtils;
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
@RequestMapping(path = "/api/v1/products", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductController {
    private final ProductValidators productValidators;
    private final SharedUtils sharedUtils;
    private final ProductService productService;

    public ProductController(ProductValidators productValidators, SharedUtils sharedUtils, ProductService productService) {
        this.productValidators = productValidators;
        this.sharedUtils = sharedUtils;
        this.productService = productService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductResponse>>> createProduct(
            @Valid @RequestBody ProductCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = this.productValidators.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createProduct", requestId, null, request.getCode());
        return productService.createProduct(requestId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{productId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductResponse>>> updateProduct(
            @PathVariable("productId") UUID productId,
            @Valid @RequestBody ProductUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = this.productValidators.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateProduct", requestId, productId, request != null ? request.getCode() : null);
        return productService.updateProduct(requestId, productId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{productId}")
    public Mono<ResponseEntity<HttpResponse<ProductResponse>>> getProduct(
            @PathVariable("productId") UUID productId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = this.productValidators.resolveRequestId(headerRequestId, null);
        logRequest("getProduct", requestId, productId, null);
        return productService.getProduct(requestId, productId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID productId, String code) {
        log.info("[{}] Received requestId={} productId={} code={}", operation, requestId, productId, code);
    }


}
