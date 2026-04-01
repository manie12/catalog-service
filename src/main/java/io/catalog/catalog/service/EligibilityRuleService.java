package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.EligibilityRule.EligibilityRuleCreateRequest;
import io.catalog.catalog.dto.pojo.EligibilityRule.EligibilityRuleResponse;
import io.catalog.catalog.dto.pojo.EligibilityRule.EligibilityRuleUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface EligibilityRuleService {
    Mono<EligibilityRuleResponse> createRule(String requestId, EligibilityRuleCreateRequest request);
    Mono<EligibilityRuleResponse> updateRule(String requestId, UUID id, EligibilityRuleUpdateRequest request);
    Mono<EligibilityRuleResponse> getRule(String requestId, UUID id);
}
