package io.catalog.catalog.dto.pojo.TaxRule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxRule {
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
