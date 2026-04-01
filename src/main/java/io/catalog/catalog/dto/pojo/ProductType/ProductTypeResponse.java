package io.catalog.catalog.dto.pojo.ProductType;

import io.catalog.catalog.datatype.RecordStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTypeResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private Boolean requiresVariant;
    private Boolean supportsBundles;
    private Boolean supportsPricing;
    private Boolean supportsTax;
    private Boolean supportsContent;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
