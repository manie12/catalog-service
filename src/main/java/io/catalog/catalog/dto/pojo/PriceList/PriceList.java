package io.catalog.catalog.dto.pojo.PriceList;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceList {
    private String code;
    private String name;
    private UUID channelId;
    private UUID marketSegmentId;
    private String currencyCode;
    private RecordStatus status;
    private Integer priority;
    private OffsetDateTime effectiveFrom;
    private OffsetDateTime effectiveTo;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
