package io.catalog.catalog.model;

import io.catalog.catalog.datatype.EligibilityOperator;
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
@Table("eligibility_rules")
public class EligibilityRuleEntity {
    @Id
    private UUID id;

    private String code;
    private String name;
    private String description;

    @Column("fact_name")
    private String factName;

    private EligibilityOperator operator;

    @Column("comparison_value")
    private String comparisonValue;

    private Integer priority;
    private RecordStatus status;

    @Column("effective_from")
    private OffsetDateTime effectiveFrom;

    @Column("effective_to")
    private OffsetDateTime effectiveTo;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}