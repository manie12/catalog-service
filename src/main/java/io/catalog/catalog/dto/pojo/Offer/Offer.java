package io.catalog.catalog.dto.pojo.Offer;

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
public class Offer {
    private String code;
    private String name;
    private UUID productId;
    private UUID productVariantId;
    private UUID channelId;
    private UUID marketSegmentId;
    private RecordStatus status;
    private Boolean isActive;
    private Boolean isSellable;
    private OffsetDateTime salesStartAt;
    private OffsetDateTime salesEndAt;
    private OffsetDateTime usageStartAt;
    private OffsetDateTime usageEndAt;
    private Integer minQuantity;
    private Integer maxQuantity;
    private String currencyCode;
    private Integer priority;
    private String externalReference;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
