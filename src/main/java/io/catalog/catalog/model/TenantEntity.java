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
@Table("tenants")
public class TenantEntity {

    @Id
    private UUID id;

    private String code;

    private String name;

    private String description;

    private RecordStatus status;

    @Column("is_active")
    private Boolean isActive;

    @Column("default_currency_code")
    private String defaultCurrencyCode;

    @Column("default_country_code")
    private String defaultCountryCode;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}