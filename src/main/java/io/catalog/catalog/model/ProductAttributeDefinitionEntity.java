package io.catalog.catalog.model;

import io.catalog.catalog.datatype.AttributeDataType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("product_attribute_definitions")
public class ProductAttributeDefinitionEntity {
    @Id
    private UUID id;

    private String code;
    private String name;
    private String description;

    @Column("data_type")
    private AttributeDataType dataType;

    @Column("applies_to")
    private ProductScopeType appliesTo;

    @Column("is_required")
    private Boolean isRequired;

    @Column("is_filterable")
    private Boolean isFilterable;

    @Column("is_searchable")
    private Boolean isSearchable;

    private RecordStatus status;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}