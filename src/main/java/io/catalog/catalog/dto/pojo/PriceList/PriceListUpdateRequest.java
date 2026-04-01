package io.catalog.catalog.dto.pojo.PriceList;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PriceListUpdateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 100) private String name;
    private UUID channelId;
    private UUID marketSegmentId;
    @Size(max = 10) private String currencyCode;
    private RecordStatus status;
    @Min(0) @Max(9999) private Integer priority;
    @Future private OffsetDateTime effectiveFrom;
    @Future private OffsetDateTime effectiveTo;
    @Size(max = 1000) private String notes;
}
