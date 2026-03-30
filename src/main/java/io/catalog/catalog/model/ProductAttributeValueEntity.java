package io.catalog.catalog.model;

import io.catalog.catalog.datatype.ProductScopeType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("product_attribute_values")
public class ProductAttributeValueEntity {
    @Id
    private UUID id;

    @Column("attribute_definition_id")
    private UUID attributeDefinitionId;

    @Column("scope_type")
    private ProductScopeType scopeType;

    @Column("product_id")
    private UUID productId;

    @Column("product_variant_id")
    private UUID productVariantId;

    @Column("offer_id")
    private UUID offerId;

    @Column("value_string")
    private String valueString;

    @Column("value_text")
    private String valueText;

    @Column("value_integer")
    private Long valueInteger;

    @Column("value_decimal")
    private BigDecimal valueDecimal;

    @Column("value_boolean")
    private Boolean valueBoolean;

    @Column("value_date")
    private LocalDate valueDate;

    @Column("value_timestamp")
    private OffsetDateTime valueTimestamp;

    @Column("value_json")
    private String valueJson;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}