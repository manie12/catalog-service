package io.catalog.catalog.dto.pojo.Tenant;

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
public class Tenant {
    private String code;
    private String name;
    private String description;
    private RecordStatus status;
    private Boolean isActive;
    private String defaultCurrencyCode;
    private String defaultCountryCode;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
