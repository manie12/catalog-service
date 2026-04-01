package io.catalog.catalog.dto.pojo.MarketSegment;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MarketSegmentUpdateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @Size(max = 255) private String description;
    private RecordStatus status;
    @Min(0) @Max(9999) private Integer sortOrder;
}
