package io.catalog.catalog.dto.pojo.ProductAttributeValue;

import io.catalog.catalog.datatype.ProductScopeType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class ProductAttributeValueCreateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @NotNull(message = "Attribute definition ID is required")
    private UUID attributeDefinitionId;

    @NotNull(message = "Scope type is required")
    private ProductScopeType scopeType;

    private UUID productId;
    private UUID productVariantId;
    private UUID offerId;

    @Size(max = 500, message = "String value must not exceed 500 characters")
    private String valueString;

    private String valueText;
    private Long valueInteger;
    private BigDecimal valueDecimal;
    private Boolean valueBoolean;
    private LocalDate valueDate;
    private OffsetDateTime valueTimestamp;
    private String valueJson;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;
}
