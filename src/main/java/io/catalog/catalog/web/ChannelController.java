package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.Channel.*;
import io.catalog.catalog.service.ChannelService;
import io.catalog.catalog.util.ChannelValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/channels", produces = MediaType.APPLICATION_JSON_VALUE)
public class ChannelController {
    private final ChannelValidator validator;
    private final ChannelService service;

    public ChannelController(ChannelValidator validator, ChannelService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ChannelResponse>>> create(
            @Valid @RequestBody ChannelCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createChannel] requestId={} code={}", requestId, request.getCode());
        return service.createChannel(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ChannelResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody ChannelUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateChannel] requestId={} id={}", requestId, id);
        return service.updateChannel(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<ChannelResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getChannel] requestId={} id={}", requestId, id);
        return service.getChannel(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
