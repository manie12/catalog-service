package io.catalog.catalog.dto.pojo.TaxRule;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TaxRuleCreateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 50) @Pattern(regexp = "^[a-zA-Z0-9_-]+$") private String code;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @NotNull private UUID taxClassId;
    @NotBlank @Size(max = 10) private String countryCode;
    @Size(max = 20) private String regionCode;
    @Size(max = 20) private String cityCode;
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") private BigDecimal taxRate;
    @NotNull private TaxApplicationMode applicationMode;
    private UUID channelId;
    private UUID marketSegmentId;
    @Future private OffsetDateTime effectiveFrom;
    @Future private OffsetDateTime effectiveTo;
    @Min(0) @Max(9999) private Integer priority;
    private String conditionExpression;
    private RecordStatus status;
}
