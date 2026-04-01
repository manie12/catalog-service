package io.catalog.catalog.dto.pojo.CatalogItemRequest;

import io.catalog.catalog.datatype.AvailabilityMode;
import io.catalog.catalog.datatype.ContentType;
import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.MediaType;
import io.catalog.catalog.datatype.PriceRuleType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogItemRequest {
    private String requestId;
    private UUID tenantId;
    private String channelCode;
    private String countryCode;
    private String regionCode;
    private String cityCode;
    private ProductPayload product;
    private VariantPayload variant;
    private OfferPayload offer;
    private PriceListPayload priceList;
    private PriceRulePayload priceRule;
    private TaxPayload tax;
    private AvailabilityPayload availability;
    private List<EligibilityPayload> eligibility;
    private List<ContentPayload> content;
    private List<MediaPayload> media;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductPayload {
        private String code;
        private String name;
        private String productTypeCode;
        private RecordStatus status;
        private Boolean isActive;
        private Boolean isSellable;
        private Boolean isBundle;
        private Boolean isVariantOnly;
        private OffsetDateTime effectiveFrom;
        private OffsetDateTime effectiveTo;
        private String ownerDomain;
        private String fulfillmentMode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariantPayload {
        private String code;
        private String name;
        private String sku;
        private RecordStatus status;
        private Boolean isDefault;
        private Boolean isActive;
        private OffsetDateTime effectiveFrom;
        private OffsetDateTime effectiveTo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OfferPayload {
        private String code;
        private String name;
        private String marketSegmentCode;
        private RecordStatus status;
        private Boolean isActive;
        private Boolean isSellable;
        private OffsetDateTime salesStartAt;
        private OffsetDateTime salesEndAt;
        private OffsetDateTime usageStartAt;
        private OffsetDateTime usageEndAt;
        private Integer minQuantity;
        private Integer maxQuantity;
        private String currencyCode;
        private Integer priority;
        private String externalReference;
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceListPayload {
        private String code;
        private String name;
        private String currencyCode;
        private RecordStatus status;
        private Integer priority;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceRulePayload {
        private PriceRuleType ruleType;
        private String ruleName;
        private BigDecimal basePrice;
        private Integer minQuantity;
        private Integer maxQuantity;
        private OffsetDateTime saleStartAt;
        private OffsetDateTime saleEndAt;
        private OffsetDateTime usageStartAt;
        private OffsetDateTime usageEndAt;
        private String dayOfWeekMask;
        private Integer priority;
        private Boolean stopFurtherProcessing;
        private Map<String, Object> conditionExpression;
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxPayload {
        private String taxClassCode;
        private String countryCode;
        private String regionCode;
        private String cityCode;
        private BigDecimal taxRate;
        private TaxApplicationMode applicationMode;
        private Integer priority;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailabilityPayload {
        private String policyCode;
        private String name;
        private AvailabilityMode availabilityMode;
        private String sourceDomain;
        private String sourceReference;
        private OffsetDateTime saleStartAt;
        private OffsetDateTime saleEndAt;
        private OffsetDateTime usageStartAt;
        private OffsetDateTime usageEndAt;
        private Map<String, Object> conditionExpression;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EligibilityPayload {
        private String code;
        private String name;
        private String factName;
        private EligibilityOperator operator;
        private ComparisonValue comparisonValue;
        private Integer priority;
        private RecordStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComparisonValue {
        private Object value;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentPayload {
        private ProductScopeType scopeType;
        private ContentType contentType;
        private String languageCode;
        private String title;
        private String subtitle;
        private String shortDescription;
        private String longDescription;
        private String seoTitle;
        private String seoDescription;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MediaPayload {
        private ProductScopeType scopeType;
        private MediaType mediaType;
        private String languageCode;
        private String assetUrl;
        private String altText;
        private String title;
        private String mimeType;
        private Integer sortOrder;
        private Boolean isPrimary;
        private RecordStatus status;
    }
}
