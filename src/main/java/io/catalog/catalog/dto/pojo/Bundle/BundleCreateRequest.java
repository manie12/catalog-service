package io.catalog.catalog.dto.pojo.Bundle;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BundleCreateRequest {
    @Size(max = 50) private String requestId;
    @NotNull private UUID bundleProductId;
    @Size(max = 50) private String pricingStrategy;
    @Size(max = 50) private String fulfillmentStrategy;
    private RecordStatus status;
}
