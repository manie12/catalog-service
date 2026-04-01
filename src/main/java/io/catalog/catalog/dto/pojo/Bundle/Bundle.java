package io.catalog.catalog.dto.pojo.Bundle;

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
public class Bundle {
    private UUID bundleProductId;
    private String pricingStrategy;
    private String fulfillmentStrategy;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
