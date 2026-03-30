package io.catalog.catalog.datatype;

import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

/**
 * Expanded Ticketing business error catalog (50+).
 * <p>
 * Conventions:
 * - code: stable external/business code (string)
 * - statusMessage: internal/ops friendly
 * - customerMessage: safe for UI/customer (no sensitive details)
 * <p>
 * Notes:
 * - Keep codes stable once released.
 * - Prefer category prefixes for easier analytics.
 */
@Slf4j
@ToString
@Getter
public enum CatalogErrorType {

    // -------------------------------------------------
    // Generic
    // -------------------------------------------------
    INVALID_REQUEST("CAT_400_001", "Invalid request", "The request is invalid."),
    INTERNAL_ERROR("CAT_500_001", "Internal error", "An internal error occurred."),
    VALIDATION_ERROR("400", "Validation error", "Validation failed"),
    GENERIC_ERROR("500", "Generic error", "Something went wrong"),

    // -------------------------------------------------
    // Tenant
    // -------------------------------------------------
    TENANT_NOT_FOUND("CAT_404_001", "Tenant not found", "The tenant was not found."),
    TENANT_INACTIVE("CAT_403_001", "Tenant inactive", "The tenant is inactive."),

    // -------------------------------------------------
    // Channel
    // -------------------------------------------------
    CHANNEL_NOT_FOUND("CAT_404_010", "Channel not found", "The channel was not found."),
    CHANNEL_INACTIVE("CAT_403_010", "Channel inactive", "The channel is inactive."),
    INVALID_CHANNEL("CAT_400_010", "Invalid channel", "The channel is invalid."),

    // -------------------------------------------------
    // Jurisdiction
    // -------------------------------------------------
    JURISDICTION_NOT_SUPPORTED("CAT_404_020", "Jurisdiction not supported", "The jurisdiction is not supported."),
    JURISDICTION_DISABLED("CAT_403_020", "Jurisdiction disabled", "The jurisdiction is disabled."),

    // -------------------------------------------------
    // Product / Variant / Offer
    // -------------------------------------------------
    PRODUCT_NOT_FOUND("CAT_404_100", "Product not found", "The product was not found."),
    PRODUCT_INACTIVE("CAT_403_100", "Product inactive", "The product is inactive."),
    PRODUCT_NOT_EFFECTIVE("CAT_403_101", "Product not effective", "The product is outside its effective period."),

    PRODUCT_VARIANT_NOT_FOUND("CAT_404_110", "Product variant not found", "The product variant was not found."),
    PRODUCT_VARIANT_MISMATCH("CAT_400_111", "Product variant mismatch", "The product variant does not belong to the product."),
    PRODUCT_VARIANT_INACTIVE("CAT_403_112", "Product variant inactive", "The product variant is inactive."),
    PRODUCT_VARIANT_NOT_EFFECTIVE("CAT_403_113", "Product variant not effective", "The product variant is outside its effective period."),

    OFFER_NOT_FOUND("CAT_404_120", "Offer not found", "The offer was not found."),
    OFFER_PRODUCT_MISMATCH("CAT_400_121", "Offer product mismatch", "The offer does not belong to the selected product."),
    OFFER_VARIANT_MISMATCH("CAT_400_122", "Offer variant mismatch", "The offer does not belong to the selected variant."),
    OFFER_INACTIVE("CAT_403_123", "Offer inactive", "The offer is inactive."),
    OFFER_OUTSIDE_SALES_WINDOW("CAT_403_124", "Offer outside sales window", "The offer is outside its sales window."),

    // -------------------------------------------------
    // Currency / Pricing
    // -------------------------------------------------
    INVALID_CURRENCY("CAT_400_200", "Invalid currency", "The currency is invalid."),
    CURRENCY_MISMATCH("CAT_400_201", "Currency mismatch", "The requested currency does not match the offer currency."),
    PRICE_LIST_CURRENCY_MISMATCH("CAT_400_202", "Price list currency mismatch", "The requested currency does not match the price list currency."),

    PRICE_RULE_NOT_FOUND("CAT_404_210", "Price rule not found", "No applicable price rule was found."),
    PRICE_RULE_INACTIVE("CAT_403_211", "Price rule inactive", "The price rule is inactive."),
    PRICE_RULE_OUTSIDE_WINDOW("CAT_403_212", "Price rule outside window", "The price rule is outside its active window."),

    // -------------------------------------------------
    // Tax
    // -------------------------------------------------
    TAX_ASSIGNMENT_NOT_FOUND("CAT_404_300", "Tax assignment not found", "No tax assignment was found."),
    TAX_CLASS_NOT_FOUND("CAT_404_301", "Tax class not found", "The tax class was not found."),
    TAX_RULE_NOT_FOUND("CAT_404_302", "Tax rule not found", "No applicable tax rule was found."),

    // -------------------------------------------------
    // Availability
    // -------------------------------------------------
    AVAILABILITY_ASSIGNMENT_NOT_FOUND("CAT_404_400", "Availability assignment not found", "No availability assignment was found."),
    AVAILABILITY_POLICY_NOT_FOUND("CAT_404_401", "Availability policy not found", "The availability policy was not found."),
    AVAILABILITY_POLICY_INACTIVE("CAT_403_402", "Availability policy inactive", "The availability policy is inactive."),
    AVAILABILITY_OUTSIDE_WINDOW("CAT_403_403", "Availability outside window", "The item is outside its availability window."),

    // -------------------------------------------------
    // Eligibility
    // -------------------------------------------------
    ELIGIBILITY_RULE_FAILED("CAT_403_500", "Eligibility rule failed", "The eligibility rule failed."),
    ELIGIBILITY_FAILED("CAT_403_501", "Eligibility failed", "The item is not eligible for this request.");

    private final String code;
    private final String statusMessage;
    private final String customerMessage;

    CatalogErrorType(String code, String statusMessage, String customerMessage) {
        this.code = code;
        this.statusMessage = statusMessage;
        this.customerMessage = customerMessage;
    }

    public String formatCustomerMessage(Object... args) {
        try {
            return String.format(this.customerMessage, args);
        } catch (Exception e) {
            log.warn("Failed to format customer message for code={} template={}", code, customerMessage, e);
            return this.customerMessage;
        }
    }

    public String formatStatusMessage(Object... args) {
        try {
            return String.format(this.statusMessage, args);
        } catch (Exception e) {
            log.warn("Failed to format status message for code={} template={}", code, statusMessage, e);
            return this.statusMessage;
        }
    }
}