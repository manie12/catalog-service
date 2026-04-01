package io.catalog.catalog.dto.pojo.BundleItem;

import io.catalog.catalog.datatype.BundleItemMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BundleItemUpdateRequest {
    @Size(max = 50) private String requestId;
    private BundleItemMode itemMode;
    @DecimalMin("0.01") private BigDecimal quantity;
    @Min(0) @Max(9999) private Integer sortOrder;
    private Boolean isPriceIncluded;
}
