package io.catalog.catalog.dto.pojo.CountryJurisdiction;

import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CountryJurisdictionResponse {
    private UUID id;
    private String countryCode;
    private String regionCode;
    private String cityCode;
    private String name;
    private String description;
    private Boolean isEnabled;
    private RecordStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
