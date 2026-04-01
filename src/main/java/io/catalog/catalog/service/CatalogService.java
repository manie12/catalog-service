package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.CatalogItemRequest.CatalogItemRequest;
import io.catalog.catalog.dto.pojo.CatalogItemResponse.CatalogItemResponse;
import io.catalog.catalog.dto.pojo.Product.ProductCreateRequest;
import io.catalog.catalog.dto.pojo.Product.ProductResponse;
import io.catalog.catalog.dto.pojo.Product.ProductUpdateRequest;
import io.catalog.catalog.model.ChannelEntity;
import io.catalog.catalog.model.CountryJurisdictionEntity;
import io.catalog.catalog.model.TenantEntity;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CatalogService {

    Mono<CatalogItemResponse> createCatalogItem(String requestId,
                                                CatalogItemRequest request,
                                                TenantEntity tenant,
                                                ChannelEntity channel,
                                                CountryJurisdictionEntity jurisdiction);

}
