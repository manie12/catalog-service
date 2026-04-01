package io.catalog.catalog.dto.pojo.PriceList;

import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PriceListResponse {
    private UUID id;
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
