package io.catalog.catalog.dto.pojo.Offer;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OfferCreateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 50) @Pattern(regexp = "^[a-zA-Z0-9_-]+$") private String code;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @NotNull private UUID productId;
    private UUID productVariantId;
    private UUID channelId;
    private UUID marketSegmentId;
    private RecordStatus status;
    private Boolean isActive;
    private Boolean isSellable;
    @Future private OffsetDateTime salesStartAt;
    @Future private OffsetDateTime salesEndAt;
    @Future private OffsetDateTime usageStartAt;
    @Future private OffsetDateTime usageEndAt;
    @Min(1) private Integer minQuantity;
    @Min(1) private Integer maxQuantity;
    @Size(max = 10) private String currencyCode;
    @Min(0) @Max(9999) private Integer priority;
    @Size(max = 255) private String externalReference;
    @Size(max = 1000) private String notes;
}
