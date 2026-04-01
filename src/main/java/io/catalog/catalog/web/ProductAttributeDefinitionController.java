package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionUpdateRequest;
import io.catalog.catalog.service.ProductAttributeDefinitionService;
import io.catalog.catalog.util.ProductAttributeDefinitionValidator;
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
@RequestMapping(path = "/api/v1/products/attribute-definitions", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductAttributeDefinitionController {

    private final ProductAttributeDefinitionValidator attributeDefinitionValidator;
    private final ProductAttributeDefinitionService attributeDefinitionService;

    public ProductAttributeDefinitionController(ProductAttributeDefinitionValidator attributeDefinitionValidator,
                                                ProductAttributeDefinitionService attributeDefinitionService) {
        this.attributeDefinitionValidator = attributeDefinitionValidator;
        this.attributeDefinitionService = attributeDefinitionService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductAttributeDefinitionResponse>>> createAttributeDefinition(
            @Valid @RequestBody ProductAttributeDefinitionCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = attributeDefinitionValidator.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createAttributeDefinition", requestId, null, request.getCode());
        return attributeDefinitionService.createAttributeDefinition(requestId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{attributeDefinitionId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductAttributeDefinitionResponse>>> updateAttributeDefinition(
            @PathVariable("attributeDefinitionId") UUID attributeDefinitionId,
            @Valid @RequestBody ProductAttributeDefinitionUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = attributeDefinitionValidator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateAttributeDefinition", requestId, attributeDefinitionId, request != null ? request.getCode() : null);
        return attributeDefinitionService.updateAttributeDefinition(requestId, attributeDefinitionId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{attributeDefinitionId}")
    public Mono<ResponseEntity<HttpResponse<ProductAttributeDefinitionResponse>>> getAttributeDefinition(
            @PathVariable("attributeDefinitionId") UUID attributeDefinitionId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = attributeDefinitionValidator.resolveRequestId(headerRequestId, null);
        logRequest("getAttributeDefinition", requestId, attributeDefinitionId, null);
        return attributeDefinitionService.getAttributeDefinition(requestId, attributeDefinitionId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID attributeDefinitionId, String code) {
        log.info("[{}] Received requestId={} attributeDefinitionId={} code={}", operation, requestId, attributeDefinitionId, code);
    }
}
