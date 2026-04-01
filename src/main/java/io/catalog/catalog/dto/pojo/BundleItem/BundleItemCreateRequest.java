package io.catalog.catalog.dto.pojo.BundleItem;

import io.catalog.catalog.datatype.BundleItemMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BundleItemCreateRequest {
    @Size(max = 50) private String requestId;
    @NotNull private UUID bundleId;
    @NotNull private UUID childProductId;
    private UUID childVariantId;
    @NotNull private BundleItemMode itemMode;
    @NotNull @DecimalMin("0.01") private BigDecimal quantity;
    @Min(0) @Max(9999) private Integer sortOrder;
    private Boolean isPriceIncluded;
}
