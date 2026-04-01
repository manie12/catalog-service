package io.catalog.catalog.dto.pojo.ProductAttributeValue;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeValueUpdateRequest {

    @Size(max = 50, message = "Request ID must not exceed 50 characters")
    private String requestId;

    @Size(max = 500, message = "String value must not exceed 500 characters")
    private String valueString;

    private String valueText;
    private Long valueInteger;
    private BigDecimal valueDecimal;
    private Boolean valueBoolean;
    private LocalDate valueDate;
    private OffsetDateTime valueTimestamp;
    private String valueJson;

    @Future(message = "Effective from date must be in the future")
    private OffsetDateTime effectiveFrom;

    @Future(message = "Effective to date must be in the future")
    private OffsetDateTime effectiveTo;
}
