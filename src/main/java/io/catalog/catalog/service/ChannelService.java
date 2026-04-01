package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.Channel.ChannelCreateRequest;
import io.catalog.catalog.dto.pojo.Channel.ChannelResponse;
import io.catalog.catalog.dto.pojo.Channel.ChannelUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface ChannelService {
    Mono<ChannelResponse> createChannel(String requestId, ChannelCreateRequest request);
    Mono<ChannelResponse> updateChannel(String requestId, UUID id, ChannelUpdateRequest request);
    Mono<ChannelResponse> getChannel(String requestId, UUID id);
}
