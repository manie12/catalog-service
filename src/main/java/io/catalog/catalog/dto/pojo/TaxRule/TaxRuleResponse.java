package io.catalog.catalog.dto.pojo.TaxRule;

import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TaxRuleResponse {
    private UUID id;
    private String code;
    private String name;
    private UUID taxClassId;
    private String countryCode;
    private String regionCode;
    private String cityCode;
    private BigDecimal taxRate;
    private TaxApplicationMode applicationMode;
    private UUID channelId;
    private UUID marketSegmentId;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private Integer priority;
    private String conditionExpression;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
