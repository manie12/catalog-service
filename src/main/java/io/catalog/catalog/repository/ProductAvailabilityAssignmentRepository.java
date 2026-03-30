package io.catalog.catalog.repository;

import io.catalog.catalog.model.ProductAvailabilityAssignmentEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ProductAvailabilityAssignmentRepository extends ReactiveCrudRepository<ProductAvailabilityAssignmentEntity, UUID> {

    Flux<ProductAvailabilityAssignmentEntity> findByProductId(UUID productId);

    Flux<ProductAvailabilityAssignmentEntity> findByProductVariantId(UUID productVariantId);

    Flux<ProductAvailabilityAssignmentEntity> findByOfferId(UUID offerId);

    @Query("""
        SELECT *
        FROM product_availability_assignments
        WHERE offer_id = :offerId
          AND scope_type = 'OFFER'
          AND effective_from <= :businessTime
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY effective_from DESC, created_at DESC
        LIMIT 1
    """)
    Mono<ProductAvailabilityAssignmentEntity> findCurrentOfferAssignment(UUID offerId, OffsetDateTime businessTime);

    @Query("""
        SELECT *
        FROM product_availability_assignments
        WHERE product_variant_id = :productVariantId
          AND scope_type = 'VARIANT'
          AND effective_from <= :businessTime
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY effective_from DESC, created_at DESC
        LIMIT 1
    """)
    Mono<ProductAvailabilityAssignmentEntity> findCurrentVariantAssignment(UUID productVariantId, OffsetDateTime businessTime);

    @Query("""
        SELECT *
        FROM product_availability_assignments
        WHERE product_id = :productId
          AND scope_type = 'PRODUCT'
          AND effective_from <= :businessTime
          AND (effective_to IS NULL OR effective_to >= :businessTime)
        ORDER BY effective_from DESC, created_at DESC
        LIMIT 1
    """)
    Mono<ProductAvailabilityAssignmentEntity> findCurrentProductAssignment(UUID productId, OffsetDateTime businessTime);
}