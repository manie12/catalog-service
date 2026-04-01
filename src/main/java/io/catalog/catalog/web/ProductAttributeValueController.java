package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueUpdateRequest;
import io.catalog.catalog.service.ProductAttributeValueService;
import io.catalog.catalog.util.ProductAttributeValueValidator;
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
@RequestMapping(path = "/api/v1/products/attribute-values", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductAttributeValueController {

    private final ProductAttributeValueValidator attributeValueValidator;
    private final ProductAttributeValueService attributeValueService;

    public ProductAttributeValueController(ProductAttributeValueValidator attributeValueValidator,
                                           ProductAttributeValueService attributeValueService) {
        this.attributeValueValidator = attributeValueValidator;
        this.attributeValueService = attributeValueService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductAttributeValueResponse>>> createAttributeValue(
            @Valid @RequestBody ProductAttributeValueCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = attributeValueValidator.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createAttributeValue", requestId, null, request.getAttributeDefinitionId());
        return attributeValueService.createAttributeValue(requestId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{attributeValueId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductAttributeValueResponse>>> updateAttributeValue(
            @PathVariable("attributeValueId") UUID attributeValueId,
            @Valid @RequestBody ProductAttributeValueUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = attributeValueValidator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateAttributeValue", requestId, attributeValueId, null);
        return attributeValueService.updateAttributeValue(requestId, attributeValueId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{attributeValueId}")
    public Mono<ResponseEntity<HttpResponse<ProductAttributeValueResponse>>> getAttributeValue(
            @PathVariable("attributeValueId") UUID attributeValueId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = attributeValueValidator.resolveRequestId(headerRequestId, null);
        logRequest("getAttributeValue", requestId, attributeValueId, null);
        return attributeValueService.getAttributeValue(requestId, attributeValueId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID attributeValueId, UUID definitionId) {
        log.info("[{}] Received requestId={} attributeValueId={} definitionId={}", operation, requestId, attributeValueId, definitionId);
    }
}
