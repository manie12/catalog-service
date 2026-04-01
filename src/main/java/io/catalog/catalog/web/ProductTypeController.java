package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.ProductType.ProductTypeCreateRequest;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeResponse;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeUpdateRequest;
import io.catalog.catalog.service.ProductTypeService;
import io.catalog.catalog.util.ProductTypeValidator;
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
@RequestMapping(path = "/api/v1/products/types", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductTypeController {

    private final ProductTypeValidator productTypeValidator;
    private final ProductTypeService productTypeService;

    public ProductTypeController(ProductTypeValidator productTypeValidator,
                                 ProductTypeService productTypeService) {
        this.productTypeValidator = productTypeValidator;
        this.productTypeService = productTypeService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductTypeResponse>>> createProductType(
            @Valid @RequestBody ProductTypeCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productTypeValidator.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createProductType", requestId, null, request.getCode());
        return productTypeService.createProductType(requestId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{productTypeId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductTypeResponse>>> updateProductType(
            @PathVariable("productTypeId") UUID productTypeId,
            @Valid @RequestBody ProductTypeUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productTypeValidator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateProductType", requestId, productTypeId, request != null ? request.getCode() : null);
        return productTypeService.updateProductType(requestId, productTypeId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{productTypeId}")
    public Mono<ResponseEntity<HttpResponse<ProductTypeResponse>>> getProductType(
            @PathVariable("productTypeId") UUID productTypeId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productTypeValidator.resolveRequestId(headerRequestId, null);
        logRequest("getProductType", requestId, productTypeId, null);
        return productTypeService.getProductType(requestId, productTypeId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID productTypeId, String code) {
        log.info("[{}] Received requestId={} productTypeId={} code={}", operation, requestId, productTypeId, code);
    }
}
