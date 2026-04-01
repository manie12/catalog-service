package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.AvailabilityPolicy.AvailabilityPolicyCreateRequest;
import io.catalog.catalog.dto.pojo.AvailabilityPolicy.AvailabilityPolicyResponse;
import io.catalog.catalog.dto.pojo.AvailabilityPolicy.AvailabilityPolicyUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface AvailabilityPolicyService {
    Mono<AvailabilityPolicyResponse> createPolicy(String requestId, AvailabilityPolicyCreateRequest request);
    Mono<AvailabilityPolicyResponse> updatePolicy(String requestId, UUID id, AvailabilityPolicyUpdateRequest request);
    Mono<AvailabilityPolicyResponse> getPolicy(String requestId, UUID id);
}
