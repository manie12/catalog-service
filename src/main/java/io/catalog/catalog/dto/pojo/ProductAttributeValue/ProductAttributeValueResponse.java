package io.catalog.catalog.dto.pojo.ProductAttributeValue;

import io.catalog.catalog.datatype.ProductScopeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeValueResponse {
    private UUID id;
    private UUID attributeDefinitionId;
    private ProductScopeType scopeType;
    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;
    private String valueString;
    private String valueText;
    private Long valueInteger;
    private BigDecimal valueDecimal;
    private Boolean valueBoolean;
    private LocalDate valueDate;
    private OffsetDateTime valueTimestamp;
    private String valueJson;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
