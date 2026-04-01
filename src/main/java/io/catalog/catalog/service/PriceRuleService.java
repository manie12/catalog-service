package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.PriceRule.PriceRuleCreateRequest;
import io.catalog.catalog.dto.pojo.PriceRule.PriceRuleResponse;
import io.catalog.catalog.dto.pojo.PriceRule.PriceRuleUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface PriceRuleService {
    Mono<PriceRuleResponse> createRule(String requestId, PriceRuleCreateRequest request);
    Mono<PriceRuleResponse> updateRule(String requestId, UUID id, PriceRuleUpdateRequest request);
    Mono<PriceRuleResponse> getRule(String requestId, UUID id);
}
