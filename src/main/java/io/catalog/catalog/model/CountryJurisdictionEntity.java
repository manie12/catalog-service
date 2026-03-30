package io.catalog.catalog.model;

import io.catalog.catalog.datatype.RecordStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("country_jurisdictions")
public class CountryJurisdictionEntity {

    @Id
    private UUID id;

    @Column("country_code")
    private String countryCode;

    @Column("region_code")
    private String regionCode;

    @Column("city_code")
    private String cityCode;

    private String name;

    private String description;

    @Column("is_enabled")
    private Boolean isEnabled;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}