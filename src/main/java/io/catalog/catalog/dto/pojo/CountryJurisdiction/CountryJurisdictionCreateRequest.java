package io.catalog.catalog.dto.pojo.CountryJurisdiction;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CountryJurisdictionCreateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(max = 10) private String countryCode;
    @Size(max = 20) private String regionCode;
    @Size(max = 20) private String cityCode;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @Size(max = 255) private String description;
    private Boolean isEnabled;
    private RecordStatus status;
}
