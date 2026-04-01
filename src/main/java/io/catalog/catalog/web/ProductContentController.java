package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.ProductContent.ProductContentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentResponse;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentUpdateRequest;
import io.catalog.catalog.service.ProductContentService;
import io.catalog.catalog.util.ProductContentValidator;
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
@RequestMapping(path = "/api/v1/products/contents", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductContentController {

    private final ProductContentValidator productContentValidator;
    private final ProductContentService productContentService;

    public ProductContentController(ProductContentValidator productContentValidator,
                                    ProductContentService productContentService) {
        this.productContentValidator = productContentValidator;
        this.productContentService = productContentService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductContentResponse>>> createContent(
            @Valid @RequestBody ProductContentCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productContentValidator.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createContent", requestId, null, request.getScopeType() != null ? request.getScopeType().name() : null);
        return productContentService.createContent(requestId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{contentId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductContentResponse>>> updateContent(
            @PathVariable("contentId") UUID contentId,
            @Valid @RequestBody ProductContentUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productContentValidator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateContent", requestId, contentId, null);
        return productContentService.updateContent(requestId, contentId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{contentId}")
    public Mono<ResponseEntity<HttpResponse<ProductContentResponse>>> getContent(
            @PathVariable("contentId") UUID contentId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = productContentValidator.resolveRequestId(headerRequestId, null);
        logRequest("getContent", requestId, contentId, null);
        return productContentService.getContent(requestId, contentId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID contentId, String scopeType) {
        log.info("[{}] Received requestId={} contentId={} scopeType={}", operation, requestId, contentId, scopeType);
    }
}
