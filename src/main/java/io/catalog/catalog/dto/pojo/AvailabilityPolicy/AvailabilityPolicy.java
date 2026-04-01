package io.catalog.catalog.dto.pojo.AvailabilityPolicy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;
import java.util.UUID;
import io.catalog.catalog.datatype.AvailabilityMode;
import io.catalog.catalog.datatype.RecordStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityPolicy {
    private String code;
    private String name;
    private AvailabilityMode availabilityMode;
    private String description;
    private String sourceDomain;
    private String sourceReference;
    private OffsetDateTime saleStartAt;
    private OffsetDateTime saleEndAt;
    private OffsetDateTime usageStartAt;
    private OffsetDateTime usageEndAt;
    private String conditionExpression;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
