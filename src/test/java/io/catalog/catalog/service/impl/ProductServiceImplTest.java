package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Product.ProductCreateRequest;
import io.catalog.catalog.dto.pojo.Product.ProductUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEntity;
import io.catalog.catalog.repository.ProductRepository;
import io.catalog.catalog.util.CatalogValidator;
import io.catalog.catalog.util.ProductValidators;
import io.catalog.catalog.util.SharedUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {
    @Mock
    private SharedUtils sharedUtils;
    @Mock
    private CatalogValidator catalogValidator;
    @Mock
    private ProductValidators productValidators;


    @Mock
    private ProductRepository productRepository;

    @Mock
    private ReactiveTx reactiveTx;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(catalogValidator, sharedUtils, productRepository, reactiveTx, productValidators);
        lenient().when(reactiveTx.required(any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Supplier<Mono<?>> supplier = invocation.getArgument(0);
            return supplier.get();
        });
    }

    @Test
    void createProduct_persistsEntity() {
        UUID productTypeId = UUID.randomUUID();
        ProductCreateRequest request = ProductCreateRequest.builder()
                .code("PROD-001")
                .name("Starter Pack")
                .productTypeId(productTypeId)
                .build();

        when(productRepository.findByCode("PROD-001")).thenReturn(Mono.empty());
        when(productRepository.save(any(ProductEntity.class))).thenAnswer(invocation -> {
            ProductEntity toSave = invocation.getArgument(0);
            toSave.setId(UUID.randomUUID());
            return Mono.just(toSave);
        });

        StepVerifier.create(productService.createProduct("req-1", request))
                .assertNext(response -> {
                    assertNotNull(response.getId());
                    assertEquals("PROD-001", response.getCode());
                    assertEquals(productTypeId, response.getProductTypeId());
                })
                .verifyComplete();
    }

    @Test
    void createProduct_duplicateCodeYieldsValidationError() {
        ProductCreateRequest request = ProductCreateRequest.builder()
                .code("PROD-001")
                .name("Starter Pack")
                .productTypeId(UUID.randomUUID())
                .build();

        ProductEntity existing = ProductEntity.builder()
                .id(UUID.randomUUID())
                .code("PROD-001")
                .build();

        when(productRepository.findByCode("PROD-001")).thenReturn(Mono.just(existing));

        StepVerifier.create(productService.createProduct("req-2", request))
                .expectErrorSatisfies(ex -> {
                    assertTrue(ex instanceof CatalogException);
                    assertEquals(CatalogErrorType.VALIDATION_ERROR, ((CatalogException) ex).getErrorType());
                })
                .verify();
    }

    @Test
    void updateProduct_missingEntityYieldsNotFound() {
        UUID productId = UUID.randomUUID();
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .code("PROD-001")
                .name("Updated Pack")
                .productTypeId(UUID.randomUUID())
                .build();

        when(productRepository.findById(productId)).thenReturn(Mono.empty());

        StepVerifier.create(productService.updateProduct("req-3", productId, request))
                .expectErrorSatisfies(ex -> {
                    assertTrue(ex instanceof CatalogException);
                    assertEquals(CatalogErrorType.PRODUCT_NOT_FOUND, ((CatalogException) ex).getErrorType());
                })
                .verify();
    }

    @Test
    void getProduct_returnsMappedResponse() {
        UUID productId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        ProductEntity entity = ProductEntity.builder()
                .id(productId)
                .code("PROD-123")
                .name("Deluxe Plan")
                .productTypeId(UUID.randomUUID())
                .status(RecordStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        when(productRepository.findById(productId)).thenReturn(Mono.just(entity));

        StepVerifier.create(productService.getProduct("req-4", productId))
                .assertNext(response -> {
                    assertEquals(productId, response.getId());
                    assertEquals("PROD-123", response.getCode());
                    assertEquals(RecordStatus.ACTIVE, response.getStatus());
                })
                .verifyComplete();
    }
}
