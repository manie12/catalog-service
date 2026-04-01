package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.CountryJurisdiction.*;
import io.catalog.catalog.service.CountryJurisdictionService;
import io.catalog.catalog.util.CountryJurisdictionValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/country-jurisdictions", produces = MediaType.APPLICATION_JSON_VALUE)
public class CountryJurisdictionController {
    private final CountryJurisdictionValidator validator;
    private final CountryJurisdictionService service;

    public CountryJurisdictionController(CountryJurisdictionValidator validator, CountryJurisdictionService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<CountryJurisdictionResponse>>> create(
            @Valid @RequestBody CountryJurisdictionCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createJurisdiction] requestId={} countryCode={}", requestId, request.getCountryCode());
        return service.createJurisdiction(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<CountryJurisdictionResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody CountryJurisdictionUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateJurisdiction] requestId={} id={}", requestId, id);
        return service.updateJurisdiction(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<CountryJurisdictionResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getJurisdiction] requestId={} id={}", requestId, id);
        return service.getJurisdiction(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
