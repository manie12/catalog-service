package io.catalog.catalog.model;

import io.catalog.catalog.datatype.ProductScopeType;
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
@Table("product_availability_assignments")
public class ProductAvailabilityAssignmentEntity {
    @Id
    private UUID id;

    @Column("scope_type")
    private ProductScopeType scopeType;

    @Column("product_id")
    private UUID productId;

    @Column("product_variant_id")
    private UUID productVariantId;

    @Column("offer_id")
    private UUID offerId;

    @Column("availability_policy_id")
    private UUID availabilityPolicyId;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    @Column("created_at")
    private OffsetDateTime createdAt;
}