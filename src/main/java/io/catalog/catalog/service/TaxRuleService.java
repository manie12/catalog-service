package io.catalog.catalog.service;
import io.catalog.catalog.dto.pojo.TaxRule.TaxRuleCreateRequest;
import io.catalog.catalog.dto.pojo.TaxRule.TaxRuleResponse;
import io.catalog.catalog.dto.pojo.TaxRule.TaxRuleUpdateRequest;
import reactor.core.publisher.Mono;
import java.util.UUID;
public interface TaxRuleService {
    Mono<TaxRuleResponse> createTaxRule(String requestId, TaxRuleCreateRequest request);
    Mono<TaxRuleResponse> updateTaxRule(String requestId, UUID id, TaxRuleUpdateRequest request);
    Mono<TaxRuleResponse> getTaxRule(String requestId, UUID id);
}
