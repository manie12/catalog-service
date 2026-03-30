package io.catalog.catalog.repository;


import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.model.ChannelEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ChannelRepository extends ReactiveCrudRepository<ChannelEntity, UUID> {

    Mono<ChannelEntity> findByCode(String code);

    Flux<ChannelEntity> findByStatus(RecordStatus status);

    Mono<Boolean> existsByCode(String code);
}