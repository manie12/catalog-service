package io.catalog.catalog.repository;

import io.catalog.catalog.model.ProductEligibilityAssignmentEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ProductEligibilityAssignmentRepository extends ReactiveCrudRepository<ProductEligibilityAssignmentEntity, UUID> {

    Flux<ProductEligibilityAssignmentEntity> findByProductId(UUID productId);

    Flux<ProductEligibilityAssignmentEntity> findByProductVariantId(UUID productVariantId);

    Flux<ProductEligibilityAssignmentEntity> findByOfferId(UUID offerId);

    @Query("""
        SELECT *
        FROM product_eligibility_assignments
        WHERE offer_id = :offerId
          AND scope_type = 'OFFER'
          AND effective_from <= :businessTime
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY effective_from DESC, created_at DESC
    """)
    Flux<ProductEligibilityAssignmentEntity> findCurrentOfferAssignments(UUID offerId, OffsetDateTime businessTime);

    @Query("""
        SELECT *
        FROM product_eligibility_assignments
        WHERE product_variant_id = :productVariantId
          AND scope_type = 'VARIANT'
          AND effective_from <= :businessTime
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY effective_from DESC, created_at DESC
    """)
    Flux<ProductEligibilityAssignmentEntity> findCurrentVariantAssignments(UUID productVariantId, OffsetDateTime businessTime);

    @Query("""
        SELECT *
        FROM product_eligibility_assignments
        WHERE product_id = :productId
          AND scope_type = 'PRODUCT'
          AND effective_from <= :businessTime
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY effective_from DESC, created_at DESC
    """)
    Flux<ProductEligibilityAssignmentEntity> findCurrentProductAssignments(UUID productId, OffsetDateTime businessTime);
}