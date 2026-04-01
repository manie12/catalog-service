package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.*;
import io.catalog.catalog.repository.*;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogValidator {

    private final SharedUtils sharedUtils;

    private final TenantRepository tenantRepository;
    private final ChannelRepository channelRepository;
    private final CountryJurisdictionRepository countryJurisdictionRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final OfferRepository offerRepository;
    private final PriceListRepository priceListRepository;
    private final PriceRuleRepository priceRuleRepository;
    private final TaxClassRepository taxClassRepository;
    private final TaxRuleRepository taxRuleRepository;
    private final ProductTaxAssignmentRepository productTaxAssignmentRepository;
    private final AvailabilityPolicyRepository availabilityPolicyRepository;
    private final ProductAvailabilityAssignmentRepository productAvailabilityAssignmentRepository;
    private final EligibilityRuleRepository eligibilityRuleRepository;
    private final ProductEligibilityAssignmentRepository productEligibilityAssignmentRepository;

    // ---------------------------------------------------------
    // Bean validation
    // ---------------------------------------------------------

    public Mono<String> validateBody(Object body) {
        log.info("[validateBody] Starting bean validation for body: {}", body != null ? body.getClass().getSimpleName() : "null");
        return Mono.fromSupplier(() -> this.validateInput(body))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public String validateInput(Object body) {
        AtomicReference<String> res = new AtomicReference<>();
        if (body != null) {
            try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
                factory.getValidator()
                        .validate(body)
                        .stream()
                        .findAny()
                        .ifPresent(e -> {
                            log.warn("[validateInput] Bean validation failed: message={}, body={}",
                                    e.getMessage(), this.sharedUtils.toJson(body, true));
                            res.set(e.getMessage());
                        });
                if (res.get() == null) {
                    log.info("[validateInput] Bean validation passed for body: {}", body.getClass().getSimpleName());
                }
            } catch (Exception e) {
                log.error("[validateInput] Bean validation threw exception for body: {}", body, e);
                res.set("Validate body error");
            }
        } else {
            log.warn("[validateInput] Request body is null");
            res.set("Request body is required");
        }
        return res.get();
    }

    // ---------------------------------------------------------
    // Tenant Validator
    // ---------------------------------------------------------

    public Mono<TenantEntity> validateTenant(@NonNull UUID tenantId) {
        log.info("[validateTenant] Validating tenant: tenantId={}", tenantId);

        return requireUuid(tenantId, CatalogErrorType.TENANT_NOT_FOUND, "tenantId")
                .then(tenantRepository.findById(tenantId))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateTenant] Tenant not found: tenantId={}", tenantId);
                    return Mono.error(CatalogException.of(CatalogErrorType.TENANT_NOT_FOUND));
                }))
                .flatMap(t -> {
                    String status = safeUpper(t.getStatus() != null ? t.getStatus().name() : null);

                    if (!RecordStatus.ACTIVE.name().equalsIgnoreCase(status)) {
                        log.warn("[validateTenant] Tenant inactive by status: tenantId={}, status={}", tenantId, status);
                        return Mono.error(CatalogException.of(CatalogErrorType.TENANT_INACTIVE));
                    }

                    if (t.getIsActive() != null && !Boolean.TRUE.equals(t.getIsActive())) {
                        log.warn("[validateTenant] Tenant inactive by flag: tenantId={}, isActive={}", tenantId, t.getIsActive());
                        return Mono.error(CatalogException.of(CatalogErrorType.TENANT_INACTIVE));
                    }

                    log.info("[validateTenant] Tenant validated successfully: tenantId={}, status={}", tenantId, status);
                    return Mono.just(t);
                })
                .doOnError(ex -> log.error("[validateTenant] Validation failed: tenantId={}, error={}", tenantId, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Channel Validator
    // ---------------------------------------------------------

    public Mono<ChannelEntity> validateChannel(@NonNull String channelCode) {
        String code = safeUpper(channelCode);
        log.info("[validateChannel] Validating channel: channelCode={}", code);

        return requireText(code, CatalogErrorType.INVALID_CHANNEL, "channelCode")
                .then(channelRepository.findByCode(code))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateChannel] Channel not found: channelCode={}", code);
                    return Mono.error(CatalogException.of(CatalogErrorType.CHANNEL_NOT_FOUND));
                }))
                .flatMap(channel -> {
                    String status = safeUpper(channel.getStatus() != null ? channel.getStatus().name() : null);

                    if (!RecordStatus.ACTIVE.name().equalsIgnoreCase(status)) {
                        log.warn("[validateChannel] Channel inactive: channelCode={}, status={}", code, status);
                        return Mono.error(CatalogException.of(CatalogErrorType.CHANNEL_INACTIVE));
                    }

                    if (!code.equals(safeUpper(channel.getCode()))) {
                        log.warn("[validateChannel] Channel code mismatch: requestCode={}, dbCode={}", code, channel.getCode());
                        return Mono.error(CatalogException.of(CatalogErrorType.INVALID_CHANNEL));
                    }

                    log.info("[validateChannel] Channel validated successfully: channelCode={}", code);
                    return Mono.just(channel);
                })
                .doOnError(ex -> log.error("[validateChannel] Validation failed: channelCode={}, error={}", code, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Country / Jurisdiction Validator
    // ---------------------------------------------------------

    public Mono<CountryJurisdictionEntity> validateCountryJurisdiction(@NonNull String countryCode,
                                                                       String regionCode,
                                                                       String cityCode) {
        String country = safeUpper(countryCode);
        String region = safeUpper(regionCode);
        String city = safeUpper(cityCode);

        log.info("[validateCountryJurisdiction] Validating jurisdiction: country={}, region={}, city={}",
                country, region, city);

        return requireText(country, CatalogErrorType.JURISDICTION_NOT_SUPPORTED, "countryCode")
                .then(countryJurisdictionRepository.findActive(country, region, city))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateCountryJurisdiction] Jurisdiction not supported: country={}, region={}, city={}",
                            country, region, city);
                    return Mono.error(CatalogException.of(CatalogErrorType.JURISDICTION_NOT_SUPPORTED));
                }))
                .flatMap(j -> {
                    if (!Boolean.TRUE.equals(j.getIsEnabled())) {
                        log.warn("[validateCountryJurisdiction] Jurisdiction disabled by flag: country={}, region={}, city={}",
                                country, region, city);
                        return Mono.error(CatalogException.of(CatalogErrorType.JURISDICTION_DISABLED));
                    }

                    if (j.getStatus() != null && j.getStatus() != RecordStatus.ACTIVE) {
                        log.warn("[validateCountryJurisdiction] Jurisdiction disabled by status: country={}, region={}, city={}, status={}",
                                country, region, city, j.getStatus());
                        return Mono.error(CatalogException.of(CatalogErrorType.JURISDICTION_DISABLED));
                    }

                    log.info("[validateCountryJurisdiction] Jurisdiction validated successfully: country={}, region={}, city={}",
                            country, region, city);
                    return Mono.just(j);
                })
                .doOnError(ex -> log.error("[validateCountryJurisdiction] Validation failed: country={}, region={}, city={}, error={}",
                        country, region, city, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Product / Offer Validator
    // ---------------------------------------------------------

    public Mono<OfferEntity> validateProductOffer(@NonNull UUID productId,
                                                  UUID productVariantId,
                                                  @NonNull UUID offerId,
                                                  @NonNull UUID tenantId) {
        OffsetDateTime now = OffsetDateTime.now();
        log.info("[validateProductOffer] Validating product/offer: tenantId={}, productId={}, variantId={}, offerId={}",
                tenantId, productId, productVariantId, offerId);

        Mono<ProductEntity> productMono = requireUuid(productId, CatalogErrorType.PRODUCT_NOT_FOUND, "productId")
                .then(productRepository.findById(productId))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateProductOffer] Product not found: productId={}", productId);
                    return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_NOT_FOUND));
                }))
                .flatMap(product -> {
                    if (!Boolean.TRUE.equals(product.getIsActive())
                            || !Boolean.TRUE.equals(product.getIsSellable())
                            || product.getStatus() != RecordStatus.ACTIVE) {
                        log.warn("[validateProductOffer] Product inactive or not sellable: productId={}, status={}, isActive={}, isSellable={}",
                                productId, product.getStatus(), product.getIsActive(), product.getIsSellable());
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_INACTIVE));
                    }

                    if (Boolean.TRUE.equals(product.getIsVariantOnly()) && productVariantId == null) {
                        log.warn("[validateProductOffer] Product requires variant but none provided: productId={}", productId);
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_NOT_FOUND));
                    }

                    if (!isWithinWindow(now, product.getEffectiveFrom(), product.getEffectiveTo())) {
                        log.warn("[validateProductOffer] Product outside effective window: productId={}", productId);
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_NOT_EFFECTIVE));
                    }

                    return Mono.just(product);
                });

        Mono<ProductVariantEntity> variantMono = productVariantId == null
                ? Mono.empty()
                : requireUuid(productVariantId, CatalogErrorType.PRODUCT_VARIANT_NOT_FOUND, "productVariantId")
                .then(productVariantRepository.findById(productVariantId))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateProductOffer] Product variant not found: variantId={}", productVariantId);
                    return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_NOT_FOUND));
                }))
                .flatMap(variant -> {
                    if (!variant.getProductId().equals(productId)) {
                        log.warn("[validateProductOffer] Variant does not belong to product: productId={}, variantId={}",
                                productId, productVariantId);
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_MISMATCH));
                    }

                    if (!Boolean.TRUE.equals(variant.getIsActive()) || variant.getStatus() != RecordStatus.ACTIVE) {
                        log.warn("[validateProductOffer] Variant inactive: variantId={}, status={}", productVariantId, variant.getStatus());
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_INACTIVE));
                    }

                    if (!isWithinWindow(now, variant.getEffectiveFrom(), variant.getEffectiveTo())) {
                        log.warn("[validateProductOffer] Variant outside effective window: variantId={}", productVariantId);
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_NOT_EFFECTIVE));
                    }

                    return Mono.just(variant);
                });

        Mono<OfferEntity> offerMono = requireUuid(offerId, CatalogErrorType.OFFER_NOT_FOUND, "offerId")
                .then(offerRepository.findById(offerId))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateProductOffer] Offer not found: offerId={}", offerId);
                    return Mono.error(CatalogException.of(CatalogErrorType.OFFER_NOT_FOUND));
                }))
                .flatMap(offer -> {
                    if (!offer.getProductId().equals(productId)) {
                        log.warn("[validateProductOffer] Offer product mismatch: offerId={}, offerProductId={}, requestProductId={}",
                                offerId, offer.getProductId(), productId);
                        return Mono.error(CatalogException.of(CatalogErrorType.OFFER_PRODUCT_MISMATCH));
                    }

                    if (productVariantId != null && !productVariantId.equals(offer.getProductVariantId())) {
                        log.warn("[validateProductOffer] Offer variant mismatch: offerId={}, offerVariantId={}, requestVariantId={}",
                                offerId, offer.getProductVariantId(), productVariantId);
                        return Mono.error(CatalogException.of(CatalogErrorType.OFFER_VARIANT_MISMATCH));
                    }

                    if (!Boolean.TRUE.equals(offer.getIsActive())
                            || !Boolean.TRUE.equals(offer.getIsSellable())
                            || offer.getStatus() != RecordStatus.ACTIVE) {
                        log.warn("[validateProductOffer] Offer inactive or not sellable: offerId={}, status={}", offerId, offer.getStatus());
                        return Mono.error(CatalogException.of(CatalogErrorType.OFFER_INACTIVE));
                    }

                    if (!isWithinWindow(now, offer.getSalesStartAt(), offer.getSalesEndAt())) {
                        log.warn("[validateProductOffer] Offer outside sales window: offerId={}", offerId);
                        return Mono.error(CatalogException.of(CatalogErrorType.OFFER_OUTSIDE_SALES_WINDOW));
                    }

                    if (offer.getMinQuantity() != null && offer.getMaxQuantity() != null
                            && offer.getMaxQuantity() < offer.getMinQuantity()) {
                        log.warn("[validateProductOffer] Offer quantity range invalid: offerId={}, min={}, max={}",
                                offerId, offer.getMinQuantity(), offer.getMaxQuantity());
                        return Mono.error(CatalogException.of(CatalogErrorType.OFFER_INACTIVE));
                    }

                    return Mono.just(offer);
                });

        // NOTE:
        // tenantId cannot be truly enforced against product/offer here unless tenant_id exists on those tables.

        return productMono
                .then(variantMono.switchIfEmpty(Mono.empty()))
                .then(offerMono)
                .doOnSuccess(o -> log.info("[validateProductOffer] Product/offer validated successfully: offerId={}", o.getId()))
                .doOnError(ex -> log.error("[validateProductOffer] Validation failed: tenantId={}, productId={}, variantId={}, offerId={}, error={}",
                        tenantId, productId, productVariantId, offerId, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Currency Validator
    // ---------------------------------------------------------

    public Mono<String> validateCurrency(@NonNull String requestedCurrency,
                                         @NonNull String offerCurrency,
                                         String priceListCurrency) {
        String req = safeUpper(requestedCurrency);
        String offer = safeUpper(offerCurrency);
        String priceList = safeUpper(priceListCurrency);

        log.info("[validateCurrency] Validating currency: requested={}, offer={}, priceList={}", req, offer, priceList);

        return requireText(req, CatalogErrorType.INVALID_CURRENCY, "requestedCurrency")
                .then(requireText(offer, CatalogErrorType.INVALID_CURRENCY, "offerCurrency"))
                .then(Mono.defer(() -> {
                    if (!isIsoCurrency(req) || !isIsoCurrency(offer) || (priceList != null && !isIsoCurrency(priceList))) {
                        log.warn("[validateCurrency] Unsupported currency format: requested={}, offer={}, priceList={}", req, offer, priceList);
                        return Mono.error(CatalogException.of(CatalogErrorType.INVALID_CURRENCY));
                    }

                    if (!req.equals(offer)) {
                        log.warn("[validateCurrency] Requested currency mismatch with offer currency: requested={}, offer={}", req, offer);
                        return Mono.error(CatalogException.of(CatalogErrorType.CURRENCY_MISMATCH));
                    }

                    if (priceList != null && !req.equals(priceList)) {
                        log.warn("[validateCurrency] Requested currency mismatch with price list currency: requested={}, priceList={}", req, priceList);
                        return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_CURRENCY_MISMATCH));
                    }

                    log.info("[validateCurrency] Currency validated successfully: {}", req);
                    return Mono.just(req);
                }));
    }

    // ---------------------------------------------------------
    // Price Rule Validator
    // ---------------------------------------------------------

    public Mono<PriceRuleEntity> validatePriceRule(@NonNull UUID offerId,
                                                   @NonNull String currencyCode,
                                                   @NonNull Integer quantity,
                                                   @NonNull UUID channelId,
                                                   UUID marketSegmentId,
                                                   @NonNull OffsetDateTime businessTime) {
        String currency = safeUpper(currencyCode);

        log.info("[validatePriceRule] Validating price rule: offerId={}, currency={}, quantity={}, channelId={}, marketSegmentId={}",
                offerId, currency, quantity, channelId, marketSegmentId);

        return requireUuid(offerId, CatalogErrorType.PRICE_RULE_NOT_FOUND, "offerId")
                .then(requireUuid(channelId, CatalogErrorType.CHANNEL_NOT_FOUND, "channelId"))
                .then(requireText(currency, CatalogErrorType.INVALID_CURRENCY, "currencyCode"))
                .then(Mono.defer(() -> {
                    if (!isIsoCurrency(currency)) {
                        log.warn("[validatePriceRule] Invalid currency code: {}", currency);
                        return Mono.error(CatalogException.of(CatalogErrorType.INVALID_CURRENCY));
                    }

                    if (quantity == null || quantity <= 0) {
                        log.warn("[validatePriceRule] Invalid quantity: {}", quantity);
                        return Mono.error(CatalogException.of(CatalogErrorType.INVALID_REQUEST));
                    }

                    return priceRuleRepository.findApplicableByOfferId(offerId, businessTime)
                            .filter(rule -> quantity >= safeInt(rule.getMinQuantity(), 1)
                                    && (rule.getMaxQuantity() == null || quantity <= rule.getMaxQuantity()))
                            .flatMap(rule -> priceListRepository.findById(rule.getPriceListId())
                                    .filter(pl -> pl.getStatus() == RecordStatus.ACTIVE)
                                    .filter(pl -> currency.equalsIgnoreCase(pl.getCurrencyCode()))
                                    .filter(pl -> pl.getChannelId() == null || pl.getChannelId().equals(channelId))
                                    .filter(pl -> pl.getMarketSegmentId() == null || pl.getMarketSegmentId().equals(marketSegmentId))
                                    .filter(pl -> isWithinWindow(businessTime, pl.getEffectiveFrom(), pl.getEffectiveTo()))
                                    .map(pl -> rule))
                            .switchIfEmpty(Mono.defer(() -> {
                                log.warn("[validatePriceRule] No applicable price rule found: offerId={}, currency={}, quantity={}",
                                        offerId, currency, quantity);
                                return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_NOT_FOUND));
                            }))
                            .flatMap(rule -> {
                                if (rule.getStatus() != RecordStatus.ACTIVE) {
                                    log.warn("[validatePriceRule] Price rule inactive: ruleId={}", rule.getId());
                                    return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_INACTIVE));
                                }

                                if (rule.getBasePrice() == null || rule.getBasePrice().signum() < 0) {
                                    log.warn("[validatePriceRule] Invalid base price: ruleId={}, basePrice={}", rule.getId(), rule.getBasePrice());
                                    return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_NOT_FOUND));
                                }

                                if (!isWithinWindow(businessTime, rule.getSaleStartAt(), rule.getSaleEndAt())) {
                                    log.warn("[validatePriceRule] Price rule outside sale window: ruleId={}", rule.getId());
                                    return Mono.error(CatalogException.of(CatalogErrorType.PRICE_RULE_OUTSIDE_WINDOW));
                                }

                                log.info("[validatePriceRule] Price rule validated successfully: ruleId={}", rule.getId());
                                return Mono.just(rule);
                            });
                }))
                .doOnError(ex -> log.error("[validatePriceRule] Validation failed: offerId={}, error={}", offerId, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Tax Validator
    // ---------------------------------------------------------

    public Mono<TaxRuleEntity> validateTax(@NonNull UUID offerId,
                                           @NonNull String countryCode,
                                           String regionCode,
                                           String cityCode,
                                           UUID channelId,
                                           UUID marketSegmentId,
                                           @NonNull OffsetDateTime businessTime) {
        String country = safeUpper(countryCode);
        String region = safeUpper(regionCode);
        String city = safeUpper(cityCode);

        log.info("[validateTax] Validating tax: offerId={}, country={}, region={}, city={}, channelId={}, marketSegmentId={}",
                offerId, country, region, city, channelId, marketSegmentId);

        return requireUuid(offerId, CatalogErrorType.TAX_ASSIGNMENT_NOT_FOUND, "offerId")
                .then(requireText(country, CatalogErrorType.TAX_RULE_NOT_FOUND, "countryCode"))
                .then(productTaxAssignmentRepository.findCurrentOfferAssignment(offerId, businessTime))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateTax] No tax assignment found for offer: offerId={}", offerId);
                    return Mono.error(CatalogException.of(CatalogErrorType.TAX_ASSIGNMENT_NOT_FOUND));
                }))
                .flatMap(assignment -> taxClassRepository.findById(assignment.getTaxClassId())
                        .switchIfEmpty(Mono.defer(() -> {
                            log.warn("[validateTax] Tax class not found: taxClassId={}", assignment.getTaxClassId());
                            return Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_NOT_FOUND));
                        }))
                        .flatMap(taxClass -> {
                            if (taxClass.getStatus() != RecordStatus.ACTIVE) {
                                log.warn("[validateTax] Tax class inactive: taxClassId={}", taxClass.getId());
                                return Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_NOT_FOUND));
                            }

                            return taxRuleRepository.findByTaxClassIdOrderByPriorityAsc(assignment.getTaxClassId())
                                    .filter(rule -> rule.getStatus() == RecordStatus.ACTIVE)
                                    .filter(rule -> isWithinWindow(businessTime, rule.getEffectiveFrom(), rule.getEffectiveTo()))
                                    .filter(rule -> rule.getCountryCode() == null || country.equalsIgnoreCase(rule.getCountryCode()))
                                    .filter(rule -> rule.getRegionCode() == null || region == null || region.equalsIgnoreCase(rule.getRegionCode()))
                                    .filter(rule -> rule.getCityCode() == null || city == null || city.equalsIgnoreCase(rule.getCityCode()))
                                    .filter(rule -> rule.getChannelId() == null || rule.getChannelId().equals(channelId))
                                    .filter(rule -> rule.getMarketSegmentId() == null || rule.getMarketSegmentId().equals(marketSegmentId))
                                    .filter(rule -> rule.getTaxRate() != null && rule.getTaxRate().signum() >= 0)
                                    .next();
                        }))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateTax] No applicable tax rule found for offer: offerId={}", offerId);
                    return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_NOT_FOUND));
                }))
                .doOnSuccess(rule -> log.info("[validateTax] Tax validated successfully: ruleId={}", rule.getId()))
                .doOnError(ex -> log.error("[validateTax] Validation failed: offerId={}, error={}", offerId, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Availability Validator
    // ---------------------------------------------------------

    public Mono<AvailabilityPolicyEntity> validateAvailability(@NonNull UUID offerId,
                                                               @NonNull OffsetDateTime businessTime) {
        log.info("[validateAvailability] Validating availability: offerId={}", offerId);

        return requireUuid(offerId, CatalogErrorType.AVAILABILITY_ASSIGNMENT_NOT_FOUND, "offerId")
                .then(productAvailabilityAssignmentRepository.findCurrentOfferAssignment(offerId, businessTime))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[validateAvailability] No availability assignment found: offerId={}", offerId);
                    return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_ASSIGNMENT_NOT_FOUND));
                }))
                .flatMap(assignment -> availabilityPolicyRepository.findById(assignment.getAvailabilityPolicyId())
                        .switchIfEmpty(Mono.defer(() -> {
                            log.warn("[validateAvailability] Availability policy not found: policyId={}",
                                    assignment.getAvailabilityPolicyId());
                            return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_POLICY_NOT_FOUND));
                        })))
                .flatMap(policy -> {
                    if (policy.getStatus() != RecordStatus.ACTIVE) {
                        log.warn("[validateAvailability] Availability policy inactive: policyId={}", policy.getId());
                        return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_POLICY_INACTIVE));
                    }

                    if (!isWithinWindow(businessTime, policy.getSaleStartAt(), policy.getSaleEndAt())) {
                        log.warn("[validateAvailability] Availability outside sale window: policyId={}", policy.getId());
                        return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_OUTSIDE_WINDOW));
                    }

                    if (policy.getUsageStartAt() != null || policy.getUsageEndAt() != null) {
                        if (!isWithinWindow(businessTime, policy.getUsageStartAt(), policy.getUsageEndAt())) {
                            log.warn("[validateAvailability] Availability outside usage window: policyId={}", policy.getId());
                            return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_OUTSIDE_WINDOW));
                        }
                    }

                    log.info("[validateAvailability] Availability validated successfully: policyId={}, mode={}",
                            policy.getId(), policy.getAvailabilityMode());
                    return Mono.just(policy);
                })
                .doOnError(ex -> log.error("[validateAvailability] Validation failed: offerId={}, error={}", offerId, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Eligibility Validator
    // ASSUMPTION: all active assigned rules must pass
    // ---------------------------------------------------------

    public Mono<EligibilityRuleEntity> validateEligibility(@NonNull UUID offerId,
                                                           Integer age,
                                                           String residencyStatus,
                                                           String memberStatus,
                                                           UUID marketSegmentId,
                                                           @NonNull OffsetDateTime businessTime) {
        log.info("[validateEligibility] Validating eligibility: offerId={}, age={}, residencyStatus={}, memberStatus={}, marketSegmentId={}",
                offerId, age, residencyStatus, memberStatus, marketSegmentId);

        return requireUuid(offerId, CatalogErrorType.ELIGIBILITY_FAILED, "offerId")
                .thenMany(productEligibilityAssignmentRepository.findCurrentOfferAssignments(offerId, businessTime))
                .switchIfEmpty(Flux.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_FAILED)))
                .flatMap(assignment -> eligibilityRuleRepository.findById(assignment.getEligibilityRuleId())
                        .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_FAILED))))
                .filter(rule -> rule.getStatus() == RecordStatus.ACTIVE)
                .filter(rule -> isWithinWindow(businessTime, rule.getEffectiveFrom(), rule.getEffectiveTo()))
                .collectList()
                .flatMap(rules -> {
                    if (rules.isEmpty()) {
                        log.warn("[validateEligibility] No active eligibility rules found: offerId={}", offerId);
                        return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_FAILED));
                    }

                    for (EligibilityRuleEntity rule : rules) {
                        boolean passed = evaluateEligibilityRule(rule, age, residencyStatus, memberStatus, marketSegmentId);
                        if (!passed) {
                            log.warn("[validateEligibility] Eligibility rule failed: ruleId={}, factName={}", rule.getId(), rule.getFactName());
                            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_RULE_FAILED));
                        }
                    }

                    EligibilityRuleEntity first = rules.get(0);
                    log.info("[validateEligibility] Eligibility validated successfully: offerId={}, checkedRules={}", offerId, rules.size());
                    return Mono.just(first);
                })
                .doOnError(ex -> log.error("[validateEligibility] Validation failed: offerId={}, error={}", offerId, ex.getMessage()));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private boolean evaluateEligibilityRule(EligibilityRuleEntity rule,
                                            Integer age,
                                            String residencyStatus,
                                            String memberStatus,
                                            UUID marketSegmentId) {
        String factName = safeUpper(rule.getFactName());
        String json = rule.getComparisonValue();

        try {
            return switch (factName) {
                case "AGE" -> {
                    Integer compareAge = extractIntValue(json);
                    yield compareWithInteger(age, compareAge, rule.getOperator());
                }
                case "RESIDENCY_STATUS" -> {
                    String compareResidency = extractStringValue(json);
                    yield compareWithString(residencyStatus, compareResidency, rule.getOperator());
                }
                case "MEMBER_STATUS" -> {
                    String compareMember = extractStringValue(json);
                    yield compareWithString(memberStatus, compareMember, rule.getOperator());
                }
                case "MARKET_SEGMENT_ID" -> {
                    String compareSegment = extractStringValue(json);
                    yield compareWithString(
                            marketSegmentId != null ? marketSegmentId.toString() : null,
                            compareSegment,
                            rule.getOperator()
                    );
                }
                default -> {
                    log.warn("[evaluateEligibilityRule] Unsupported factName: {}", factName);
                    yield false;
                }
            };
        } catch (Exception e) {
            log.error("[evaluateEligibilityRule] Failed evaluating rule: ruleId={}, factName={}, comparisonValue={}",
                    rule.getId(), factName, json, e);
            return false;
        }
    }

    private boolean compareWithInteger(Integer actual, Integer expected, EligibilityOperator operator) {
        if (actual == null || expected == null || operator == null) {
            return false;
        }
        return switch (operator) {
            case EQUALS -> actual.equals(expected);
            case NOT_EQUALS -> !actual.equals(expected);
            case GREATER_THAN -> actual > expected;
            case GREATER_OR_EQUAL -> actual >= expected;
            case LESS_THAN -> actual < expected;
            case LESS_OR_EQUAL -> actual <= expected;
            default -> false;
        };
    }

    private boolean compareWithString(String actual, String expected, EligibilityOperator operator) {
        String a = safeUpper(actual);
        String e = safeUpper(expected);
        if (a == null || e == null || operator == null) {
            return false;
        }
        return switch (operator) {
            case EQUALS -> a.equals(e);
            case NOT_EQUALS -> !a.equals(e);
            default -> false;
        };
    }

    private Integer extractIntValue(String json) {
        if (json == null) return null;
        String digits = json.replaceAll("[^0-9-]", "");
        return digits.isBlank() ? null : Integer.valueOf(digits);
    }

    private String extractStringValue(String json) {
        if (json == null) return null;
        return json.replaceAll("[{}\\[\\]\"]", "")
                .replace("value:", "")
                .trim();
    }

    private boolean isWithinWindow(OffsetDateTime now, OffsetDateTime from, OffsetDateTime to) {
        boolean afterFrom = from == null || !now.isBefore(from);
        boolean beforeTo = to == null || !now.isAfter(to);
        return afterFrom && beforeTo;
    }

    private String safeUpper(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private int safeInt(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private boolean isIsoCurrency(String value) {
        return value != null && value.matches("^[A-Z]{3}$");
    }

    private Mono<Void> requireUuid(UUID value, CatalogErrorType errorType, String fieldName) {
        if (value == null) {
            log.warn("[requireUuid] Required UUID missing: field={}", fieldName);
            return Mono.error(CatalogException.of(errorType));
        }
        return Mono.empty();
    }

    private Mono<Void> requireText(String value, CatalogErrorType errorType, String fieldName) {
        if (value == null || value.isBlank()) {
            log.warn("[requireText] Required text missing: field={}", fieldName);
            return Mono.error(CatalogException.of(errorType));
        }
        return Mono.empty();
    }
    public CatalogException validationError(String field, String message) {
        return new CatalogException(CatalogErrorType.VALIDATION_ERROR, Map.of(
                "field", field,
                "message", message
        ));
    }
}