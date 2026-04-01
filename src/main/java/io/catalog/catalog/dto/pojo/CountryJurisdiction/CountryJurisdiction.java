package io.catalog.catalog.dto.pojo.CountryJurisdiction;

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
public class CountryJurisdiction {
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
