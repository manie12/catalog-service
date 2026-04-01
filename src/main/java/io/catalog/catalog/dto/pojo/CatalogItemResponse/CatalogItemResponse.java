package io.catalog.catalog.dto.pojo.CatalogItemResponse;

import io.catalog.catalog.datatype.AvailabilityMode;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogItemResponse {
    private UUID tenantId;
    private String channelCode;
    private ProductSummary product;
    private VariantSummary variant;
    private OfferSummary offer;
    private PriceListSummary priceList;
    private PriceRuleSummary priceRule;
    private TaxRuleSummary taxRule;
    private AvailabilityPolicySummary availabilityPolicy;
    private List<EligibilityRuleSummary> eligibilityRules;
    private Integer contentCount;
    private Integer mediaCount;
    private OffsetDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSummary {
        private String code;
        private String name;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariantSummary {
        private String code;
        private String name;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OfferSummary {
        private String code;
        private String name;
        private String currencyCode;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceListSummary {
        private String code;
        private String currencyCode;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceRuleSummary {
        private String ruleName;
        private BigDecimal basePrice;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxRuleSummary {
        private BigDecimal taxRate;
        private TaxApplicationMode applicationMode;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailabilityPolicySummary {
        private String code;
        private AvailabilityMode availabilityMode;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EligibilityRuleSummary {
        private String code;
        private RecordStatus status;
    }
}
