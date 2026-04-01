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
    SUCCESS("00", "Success", "Success"),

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
    // Product Type
    // -------------------------------------------------
    PRODUCT_TYPE_NOT_FOUND("CAT_404_050", "Product type not found", "The product type was not found."),
    PRODUCT_TYPE_INACTIVE("CAT_403_050", "Product type inactive", "The product type is inactive."),
    PRODUCT_TYPE_ALREADY_EXISTS("CAT_400_051", "Product type already exists", "A product type with the same code already exists."),
    PRODUCT_TYPE_CODE_INVALID("CAT_400_052", "Product type code invalid", "The product type code is invalid."),
    PRODUCT_TYPE_REQUEST_INVALID("CAT_400_053", "Product type request invalid", "The product type request is invalid."),
    PRODUCT_TYPE_REQUEST_REQUIRED("CAT_400_054", "Product type request required", "The product type request body is required."),
    PRODUCT_TYPE_IN_USE("CAT_409_055", "Product type in use", "The product type is currently in use and cannot be modified."),
    PRODUCT_TYPE_MISMATCH("CAT_400_056", "Product type mismatch", "The product type does not match the expected type."),

    // ProductAttributeDefinition
    ATTRIBUTE_DEFINITION_NOT_FOUND("CAT_404_067", "Attribute definition not found", "The product attribute definition was not found."),
    ATTRIBUTE_DEFINITION_INACTIVE("CAT_403_067", "Attribute definition inactive", "The product attribute definition is inactive."),
    ATTRIBUTE_DEFINITION_ALREADY_EXISTS("CAT_400_068", "Attribute definition already exists", "An attribute definition with the same code already exists."),
    ATTRIBUTE_DEFINITION_IN_USE("CAT_409_069", "Attribute definition in use", "The attribute definition is currently in use and cannot be modified."),
    ATTRIBUTE_DEFINITION_REQUEST_REQUIRED("CAT_400_070", "Attribute definition request required", "The attribute definition request body is required."),
    ATTRIBUTE_DEFINITION_REQUEST_INVALID("CAT_400_071", "Attribute definition request invalid", "The attribute definition request is invalid."),

    // ProductAttributeDefinition - Field Validation
    ATTRIBUTE_DEFINITION_CODE_REQUIRED("CAT_400_072", "Attribute definition code required", "The attribute definition code is required."),
    ATTRIBUTE_DEFINITION_CODE_TOO_LONG("CAT_400_073", "Attribute definition code too long", "The attribute definition code must not exceed 50 characters."),
    ATTRIBUTE_DEFINITION_CODE_FORMAT_INVALID("CAT_400_074", "Attribute definition code format invalid", "The attribute definition code must contain only alphanumeric characters, hyphens, or underscores."),
    ATTRIBUTE_DEFINITION_NAME_REQUIRED("CAT_400_075", "Attribute definition name required", "The attribute definition name is required."),
    ATTRIBUTE_DEFINITION_NAME_TOO_LONG("CAT_400_076", "Attribute definition name too long", "The attribute definition name must not exceed 100 characters."),
    ATTRIBUTE_DEFINITION_DESCRIPTION_TOO_LONG("CAT_400_077", "Attribute definition description too long", "The attribute definition description must not exceed 255 characters."),
    ATTRIBUTE_DEFINITION_DATA_TYPE_REQUIRED("CAT_400_078", "Attribute definition data type required", "The attribute data type is required."),
    ATTRIBUTE_DEFINITION_DATA_TYPE_INVALID("CAT_400_079", "Attribute definition data type invalid", "The provided attribute data type is not valid."),
    ATTRIBUTE_DEFINITION_APPLIES_TO_REQUIRED("CAT_400_080", "Attribute definition applies to required", "The attribute scope (applies to) is required."),
    ATTRIBUTE_DEFINITION_APPLIES_TO_INVALID("CAT_400_081", "Attribute definition applies to invalid", "The provided attribute scope is not valid."),
    ATTRIBUTE_DEFINITION_STATUS_INVALID("CAT_400_082", "Attribute definition status invalid", "The provided attribute definition status is not valid."),
    ATTRIBUTE_DEFINITION_PRODUCT_TYPE_REQUIRED("CAT_400_083", "Attribute definition product type required", "The product type ID is required for the attribute definition."),
    ATTRIBUTE_DEFINITION_MISMATCH("CAT_400_084", "Attribute definition mismatch", "The attribute definition does not belong to the specified product type."),

    // Product Type - Field Validation
    PRODUCT_TYPE_NAME_REQUIRED("CAT_400_057", "Product type name required", "The product type name is required."),
    PRODUCT_TYPE_NAME_TOO_LONG("CAT_400_058", "Product type name too long", "The product type name must not exceed 100 characters."),
    PRODUCT_TYPE_CODE_REQUIRED("CAT_400_059", "Product type code required", "The product type code is required."),
    PRODUCT_TYPE_CODE_TOO_LONG("CAT_400_060", "Product type code too long", "The product type code must not exceed 50 characters."),
    PRODUCT_TYPE_CODE_FORMAT_INVALID("CAT_400_061", "Product type code format invalid", "The product type code must contain only alphanumeric characters, hyphens, or underscores."),
    PRODUCT_TYPE_DESCRIPTION_TOO_LONG("CAT_400_062", "Product type description too long", "The product type description must not exceed 255 characters."),
    PRODUCT_TYPE_STATUS_INVALID("CAT_400_063", "Product type status invalid", "The provided product type status is not valid."),
    PRODUCT_TYPE_SCOPE_INVALID("CAT_400_064", "Product type scope invalid", "The provided product type scope is not valid."),
    PRODUCT_TYPE_DUPLICATE_ATTRIBUTE("CAT_400_065", "Product type duplicate attribute", "Duplicate attribute found in the product type definition."),
    PRODUCT_TYPE_ATTRIBUTE_REQUIRED("CAT_400_066", "Product type attribute required", "One or more required attributes are missing from the product type."),

    // -------------------------------------------------
    // Product / Variant / Offer
    // -------------------------------------------------
    PRODUCT_NOT_FOUND("CAT_404_100", "Product not found", "The product was not found."),
    PRODUCT_INACTIVE("CAT_403_100", "Product inactive", "The product is inactive."),
    PRODUCT_NOT_EFFECTIVE("CAT_403_101", "Product not effective", "The product is outside its effective period."),
    PRODUCT_ALREADY_EXIST("CAT_400_102", "Product already exists", "A product with the same code already exists."),
    PRODUCT_CODE_INVALID("CAT_400_103", "Product code invalid", "The product code is invalid."),
    PRODUCT_REQUEST_INVALID("CAT_400_104", "Product request invalid", "The product request is invalid."),
    PRODUCT_REQUEST_REQUIRED("CAT_400_105", "Product request required", "The product request body is required."),

    // Product - Field Validation
    PRODUCT_NAME_REQUIRED("CAT_400_106", "Product name required", "The product name is required."),
    PRODUCT_NAME_TOO_LONG("CAT_400_107", "Product name too long", "The product name must not exceed 100 characters."),
    PRODUCT_CODE_REQUIRED("CAT_400_108", "Product code required", "The product code is required."),
    PRODUCT_CODE_TOO_LONG("CAT_400_109", "Product code too long", "The product code must not exceed 50 characters."),
    PRODUCT_CODE_FORMAT_INVALID("CAT_400_110", "Product code format invalid", "The product code must contain only alphanumeric characters, hyphens, or underscores."),
    PRODUCT_TYPE_ID_REQUIRED("CAT_400_111", "Product type ID required", "The product type ID is required."),
    PRODUCT_STATUS_INVALID("CAT_400_112", "Product status invalid", "The provided product status is not valid."),
    PRODUCT_EFFECTIVE_FROM_INVALID("CAT_400_113", "Product effective from invalid", "The effective from date is invalid."),
    PRODUCT_EFFECTIVE_TO_INVALID("CAT_400_114", "Product effective to invalid", "The effective to date must be after the effective from date."),
    PRODUCT_EFFECTIVE_RANGE_INVALID("CAT_400_115", "Product effective range invalid", "The effective date range is invalid."),
    PRODUCT_FULFILLMENT_MODE_INVALID("CAT_400_116", "Product fulfillment mode invalid", "The provided fulfillment mode is not valid."),
    PRODUCT_OWNER_DOMAIN_TOO_LONG("CAT_400_117", "Product owner domain too long", "The owner domain must not exceed 100 characters."),
    PRODUCT_VERSION_INVALID("CAT_400_118", "Product version invalid", "The product version number is invalid."),
    PRODUCT_PARENT_CIRCULAR_REF("CAT_400_119", "Product circular reference", "A product cannot reference itself as a parent."),

    PRODUCT_VARIANT_NOT_FOUND("CAT_404_130", "Product variant not found", "The product variant was not found."),
    PRODUCT_VARIANT_MISMATCH("CAT_400_131", "Product variant mismatch", "The product variant does not belong to the product."),
    PRODUCT_VARIANT_INACTIVE("CAT_403_132", "Product variant inactive", "The product variant is inactive."),
    PRODUCT_VARIANT_NOT_EFFECTIVE("CAT_403_133", "Product variant not effective", "The product variant is outside its effective period."),

    // Variant - Field Validation
    PRODUCT_VARIANT_NAME_REQUIRED("CAT_400_134", "Variant name required", "The variant name is required."),
    PRODUCT_VARIANT_CODE_REQUIRED("CAT_400_135", "Variant code required", "The variant code is required."),
    PRODUCT_VARIANT_CODE_TOO_LONG("CAT_400_136", "Variant code too long", "The variant code must not exceed 50 characters."),
    PRODUCT_VARIANT_CODE_FORMAT_INVALID("CAT_400_137", "Variant code format invalid", "The variant code must contain only alphanumeric characters, hyphens, or underscores."),
    PRODUCT_VARIANT_ALREADY_EXISTS("CAT_400_138", "Variant already exists", "A variant with the same code already exists for this product."),
    PRODUCT_VARIANT_STATUS_INVALID("CAT_400_139", "Variant status invalid", "The provided variant status is not valid."),
    PRODUCT_VARIANT_EFFECTIVE_RANGE_INVALID("CAT_400_140", "Variant effective range invalid", "The variant effective date range is invalid."),
    PRODUCT_VARIANT_PRODUCT_ID_REQUIRED("CAT_400_141", "Variant product ID required", "The product ID is required for the variant."),

    OFFER_NOT_FOUND("CAT_404_150", "Offer not found", "The offer was not found."),
    OFFER_PRODUCT_MISMATCH("CAT_400_151", "Offer product mismatch", "The offer does not belong to the selected product."),
    OFFER_VARIANT_MISMATCH("CAT_400_152", "Offer variant mismatch", "The offer does not belong to the selected variant."),
    OFFER_INACTIVE("CAT_403_153", "Offer inactive", "The offer is inactive."),
    OFFER_OUTSIDE_SALES_WINDOW("CAT_403_154", "Offer outside sales window", "The offer is outside its sales window."),

    // Offer - Field Validation
    OFFER_NAME_REQUIRED("CAT_400_155", "Offer name required", "The offer name is required."),
    OFFER_CODE_REQUIRED("CAT_400_156", "Offer code required", "The offer code is required."),
    OFFER_CODE_TOO_LONG("CAT_400_157", "Offer code too long", "The offer code must not exceed 50 characters."),
    OFFER_CODE_FORMAT_INVALID("CAT_400_158", "Offer code format invalid", "The offer code must contain only alphanumeric characters, hyphens, or underscores."),
    OFFER_ALREADY_EXISTS("CAT_400_159", "Offer already exists", "An offer with the same code already exists."),
    OFFER_STATUS_INVALID("CAT_400_160", "Offer status invalid", "The provided offer status is not valid."),
    OFFER_SALES_FROM_INVALID("CAT_400_161", "Offer sales from invalid", "The sales from date is invalid."),
    OFFER_SALES_TO_INVALID("CAT_400_162", "Offer sales to invalid", "The sales to date must be after the sales from date."),
    OFFER_SALES_RANGE_INVALID("CAT_400_163", "Offer sales range invalid", "The offer sales date range is invalid."),
    OFFER_PRODUCT_ID_REQUIRED("CAT_400_164", "Offer product ID required", "The product ID is required for the offer."),
    OFFER_PRICE_REQUIRED("CAT_400_165", "Offer price required", "The offer price is required."),
    OFFER_PRICE_NEGATIVE("CAT_400_166", "Offer price negative", "The offer price must be a positive value."),

    // -------------------------------------------------
    // ProductAttributeValue
    // -------------------------------------------------
    ATTRIBUTE_VALUE_NOT_FOUND("CAT_404_170", "Attribute value not found", "The product attribute value was not found."),
    ATTRIBUTE_VALUE_ALREADY_EXISTS("CAT_400_171", "Attribute value already exists", "An attribute value already exists for this scope and definition."),
    ATTRIBUTE_VALUE_REQUEST_REQUIRED("CAT_400_172", "Attribute value request required", "The attribute value request body is required."),
    ATTRIBUTE_VALUE_REQUEST_INVALID("CAT_400_173", "Attribute value request invalid", "The attribute value request is invalid."),
    ATTRIBUTE_VALUE_SCOPE_MISMATCH("CAT_400_174", "Attribute value scope mismatch", "The attribute value scope does not match the attribute definition scope."),

    // ProductAttributeValue - Field Validation
    ATTRIBUTE_VALUE_DEFINITION_ID_REQUIRED("CAT_400_175", "Attribute value definition ID required", "The attribute definition ID is required."),
    ATTRIBUTE_VALUE_SCOPE_TYPE_REQUIRED("CAT_400_176", "Attribute value scope type required", "The attribute value scope type is required."),
    ATTRIBUTE_VALUE_SCOPE_TYPE_INVALID("CAT_400_177", "Attribute value scope type invalid", "The provided attribute value scope type is not valid."),
    ATTRIBUTE_VALUE_PRODUCT_ID_REQUIRED("CAT_400_178", "Attribute value product ID required", "The product ID is required for a PRODUCT scoped attribute value."),
    ATTRIBUTE_VALUE_VARIANT_ID_REQUIRED("CAT_400_179", "Attribute value variant ID required", "The variant ID is required for a VARIANT scoped attribute value."),
    ATTRIBUTE_VALUE_OFFER_ID_REQUIRED("CAT_400_180", "Attribute value offer ID required", "The offer ID is required for an OFFER scoped attribute value."),
    ATTRIBUTE_VALUE_MISSING("CAT_400_181", "Attribute value missing", "At least one value field must be provided."),
    ATTRIBUTE_VALUE_STRING_TOO_LONG("CAT_400_182", "Attribute value string too long", "The string value must not exceed 500 characters."),
    ATTRIBUTE_VALUE_JSON_INVALID("CAT_400_183", "Attribute value JSON invalid", "The JSON value is not valid JSON."),
    ATTRIBUTE_VALUE_EFFECTIVE_RANGE_INVALID("CAT_400_184", "Attribute value effective range invalid", "The attribute value effective date range is invalid."),
    ATTRIBUTE_VALUE_TYPE_MISMATCH("CAT_400_185", "Attribute value type mismatch", "The provided value type does not match the attribute definition data type."),

    // -------------------------------------------------
    // ProductContent
    // -------------------------------------------------
    PRODUCT_CONTENT_NOT_FOUND("CAT_404_190", "Product content not found", "The product content was not found."),
    PRODUCT_CONTENT_ALREADY_EXISTS("CAT_400_191", "Product content already exists", "Product content already exists for this scope, type and language."),
    PRODUCT_CONTENT_REQUEST_REQUIRED("CAT_400_192", "Product content request required", "The product content request body is required."),
    PRODUCT_CONTENT_REQUEST_INVALID("CAT_400_193", "Product content request invalid", "The product content request is invalid."),
    PRODUCT_CONTENT_SCOPE_MISMATCH("CAT_400_194", "Product content scope mismatch", "The product content scope does not match."),

    // ProductContent - Field Validation
    PRODUCT_CONTENT_SCOPE_TYPE_REQUIRED("CAT_400_195", "Product content scope type required", "The product content scope type is required."),
    PRODUCT_CONTENT_SCOPE_TYPE_INVALID("CAT_400_196", "Product content scope type invalid", "The provided product content scope type is not valid."),
    PRODUCT_CONTENT_PRODUCT_ID_REQUIRED("CAT_400_197", "Product content product ID required", "The product ID is required for PRODUCT scoped content."),
    PRODUCT_CONTENT_VARIANT_ID_REQUIRED("CAT_400_198", "Product content variant ID required", "The variant ID is required for VARIANT scoped content."),
    PRODUCT_CONTENT_OFFER_ID_REQUIRED("CAT_400_199", "Product content offer ID required", "The offer ID is required for OFFER scoped content."),
    PRODUCT_CONTENT_TYPE_REQUIRED("CAT_400_200", "Product content type required", "The content type is required."),
    PRODUCT_CONTENT_TYPE_INVALID("CAT_400_201", "Product content type invalid", "The provided content type is not valid."),
    PRODUCT_CONTENT_LANGUAGE_REQUIRED("CAT_400_202", "Product content language required", "The language code is required."),
    PRODUCT_CONTENT_LANGUAGE_TOO_LONG("CAT_400_203", "Product content language too long", "The language code must not exceed 10 characters."),
    PRODUCT_CONTENT_TITLE_REQUIRED("CAT_400_204", "Product content title required", "The content title is required."),
    PRODUCT_CONTENT_TITLE_TOO_LONG("CAT_400_205", "Product content title too long", "The content title must not exceed 255 characters."),
    PRODUCT_CONTENT_SUBTITLE_TOO_LONG("CAT_400_206", "Product content subtitle too long", "The content subtitle must not exceed 255 characters."),
    PRODUCT_CONTENT_SHORT_DESC_TOO_LONG("CAT_400_207", "Product content short description too long", "The short description must not exceed 500 characters."),
    PRODUCT_CONTENT_SEO_TITLE_TOO_LONG("CAT_400_208", "Product content SEO title too long", "The SEO title must not exceed 255 characters."),
    PRODUCT_CONTENT_SEO_DESC_TOO_LONG("CAT_400_209", "Product content SEO description too long", "The SEO description must not exceed 500 characters."),
    PRODUCT_CONTENT_SORT_ORDER_INVALID("CAT_400_210", "Product content sort order invalid", "The sort order must be zero or greater."),
    PRODUCT_CONTENT_STATUS_INVALID("CAT_400_211", "Product content status invalid", "The provided product content status is not valid."),
    PRODUCT_CONTENT_EFFECTIVE_RANGE_INVALID("CAT_400_212", "Product content effective range invalid", "The product content effective date range is invalid."),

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
    ELIGIBILITY_FAILED("CAT_403_501", "Eligibility failed", "The item is not eligible for this request."),

    // ProductEligibilityAssignment
    ELIGIBILITY_ASSIGNMENT_NOT_FOUND("CAT_404_510", "Eligibility assignment not found", "The product eligibility assignment was not found."),
    ELIGIBILITY_ASSIGNMENT_ALREADY_EXISTS("CAT_400_511", "Eligibility assignment already exists", "An eligibility assignment already exists for this scope and rule."),
    ELIGIBILITY_ASSIGNMENT_REQUEST_REQUIRED("CAT_400_512", "Eligibility assignment request required", "The eligibility assignment request body is required."),
    ELIGIBILITY_ASSIGNMENT_REQUEST_INVALID("CAT_400_513", "Eligibility assignment request invalid", "The eligibility assignment request is invalid."),

    // ProductEligibilityAssignment - Field Validation
    ELIGIBILITY_ASSIGNMENT_SCOPE_TYPE_REQUIRED("CAT_400_514", "Eligibility assignment scope type required", "The scope type is required."),
    ELIGIBILITY_ASSIGNMENT_SCOPE_TYPE_INVALID("CAT_400_515", "Eligibility assignment scope type invalid", "The provided scope type is not valid."),
    ELIGIBILITY_ASSIGNMENT_PRODUCT_ID_REQUIRED("CAT_400_516", "Eligibility assignment product ID required", "The product ID is required for PRODUCT scoped assignments."),
    ELIGIBILITY_ASSIGNMENT_VARIANT_ID_REQUIRED("CAT_400_517", "Eligibility assignment variant ID required", "The variant ID is required for VARIANT scoped assignments."),
    ELIGIBILITY_ASSIGNMENT_OFFER_ID_REQUIRED("CAT_400_518", "Eligibility assignment offer ID required", "The offer ID is required for OFFER scoped assignments."),
    ELIGIBILITY_ASSIGNMENT_RULE_ID_REQUIRED("CAT_400_519", "Eligibility assignment rule ID required", "The eligibility rule ID is required."),
    ELIGIBILITY_ASSIGNMENT_RULE_NOT_FOUND("CAT_404_520", "Eligibility rule not found", "The referenced eligibility rule was not found."),
    ELIGIBILITY_ASSIGNMENT_RULE_INACTIVE("CAT_403_521", "Eligibility rule inactive", "The referenced eligibility rule is inactive."),
    ELIGIBILITY_ASSIGNMENT_EFFECTIVE_RANGE_INVALID("CAT_400_522", "Eligibility assignment effective range invalid", "The eligibility assignment effective date range is invalid."),

    // -------------------------------------------------
    // AvailabilityPolicy
    // -------------------------------------------------
    AVAILABILITY_POLICY_NOT_FOUND("CAT_404_530", "Availability policy not found", "The availability policy was not found."),
    AVAILABILITY_POLICY_ALREADY_EXISTS("CAT_400_531", "Availability policy already exists", "An availability policy with the same code already exists."),
    AVAILABILITY_POLICY_REQUEST_REQUIRED("CAT_400_532", "Availability policy request required", "The availability policy request body is required."),
    AVAILABILITY_POLICY_REQUEST_INVALID("CAT_400_533", "Availability policy request invalid", "The availability policy request is invalid."),
    AVAILABILITY_POLICY_CODE_REQUIRED("CAT_400_534", "Availability policy code required", "The availability policy code is required."),
    AVAILABILITY_POLICY_CODE_FORMAT_INVALID("CAT_400_535", "Availability policy code format invalid", "The availability policy code must contain only alphanumeric characters, hyphens, or underscores."),
    AVAILABILITY_POLICY_NAME_REQUIRED("CAT_400_536", "Availability policy name required", "The availability policy name is required."),
    AVAILABILITY_POLICY_MODE_REQUIRED("CAT_400_537", "Availability policy mode required", "The availability mode is required."),
    AVAILABILITY_POLICY_MODE_INVALID("CAT_400_538", "Availability policy mode invalid", "The provided availability mode is not valid."),
    AVAILABILITY_POLICY_DATE_RANGE_INVALID("CAT_400_539", "Availability policy date range invalid", "The availability policy date range is invalid."),

    // -------------------------------------------------
    // Bundle
    // -------------------------------------------------
    BUNDLE_NOT_FOUND("CAT_404_540", "Bundle not found", "The bundle was not found."),
    BUNDLE_ALREADY_EXISTS("CAT_400_541", "Bundle already exists", "A bundle already exists for this product."),
    BUNDLE_REQUEST_REQUIRED("CAT_400_542", "Bundle request required", "The bundle request body is required."),
    BUNDLE_REQUEST_INVALID("CAT_400_543", "Bundle request invalid", "The bundle request is invalid."),
    BUNDLE_PRODUCT_ID_REQUIRED("CAT_400_544", "Bundle product ID required", "The bundle product ID is required."),
    BUNDLE_STATUS_INVALID("CAT_400_545", "Bundle status invalid", "The provided bundle status is not valid."),

    // -------------------------------------------------
    // BundleItem
    // -------------------------------------------------
    BUNDLE_ITEM_NOT_FOUND("CAT_404_550", "Bundle item not found", "The bundle item was not found."),
    BUNDLE_ITEM_ALREADY_EXISTS("CAT_400_551", "Bundle item already exists", "A bundle item for this child product already exists in the bundle."),
    BUNDLE_ITEM_REQUEST_REQUIRED("CAT_400_552", "Bundle item request required", "The bundle item request body is required."),
    BUNDLE_ITEM_REQUEST_INVALID("CAT_400_553", "Bundle item request invalid", "The bundle item request is invalid."),
    BUNDLE_ITEM_BUNDLE_ID_REQUIRED("CAT_400_554", "Bundle item bundle ID required", "The bundle ID is required."),
    BUNDLE_ITEM_CHILD_PRODUCT_ID_REQUIRED("CAT_400_555", "Bundle item child product ID required", "The child product ID is required."),
    BUNDLE_ITEM_MODE_REQUIRED("CAT_400_556", "Bundle item mode required", "The bundle item mode is required."),
    BUNDLE_ITEM_MODE_INVALID("CAT_400_557", "Bundle item mode invalid", "The provided bundle item mode is not valid."),
    BUNDLE_ITEM_QUANTITY_INVALID("CAT_400_558", "Bundle item quantity invalid", "The bundle item quantity must be greater than zero."),
    BUNDLE_ITEM_MISMATCH("CAT_400_559", "Bundle item mismatch", "The bundle item does not belong to the specified bundle."),

    // -------------------------------------------------
    // Channel
    // -------------------------------------------------
    CHANNEL_NOT_FOUND("CAT_404_560", "Channel not found", "The channel was not found."),
    CHANNEL_ALREADY_EXISTS("CAT_400_561", "Channel already exists", "A channel with the same code already exists."),
    CHANNEL_REQUEST_REQUIRED("CAT_400_562", "Channel request required", "The channel request body is required."),
    CHANNEL_REQUEST_INVALID("CAT_400_563", "Channel request invalid", "The channel request is invalid."),
    CHANNEL_CODE_REQUIRED("CAT_400_564", "Channel code required", "The channel code is required."),
    CHANNEL_CODE_FORMAT_INVALID("CAT_400_565", "Channel code format invalid", "The channel code must contain only alphanumeric characters, hyphens, or underscores."),
    CHANNEL_NAME_REQUIRED("CAT_400_566", "Channel name required", "The channel name is required."),

    // -------------------------------------------------
    // CountryJurisdiction
    // -------------------------------------------------
    COUNTRY_JURISDICTION_NOT_FOUND("CAT_404_570", "Country jurisdiction not found", "The country jurisdiction was not found."),
    COUNTRY_JURISDICTION_ALREADY_EXISTS("CAT_400_571", "Country jurisdiction already exists", "A country jurisdiction with the same country code already exists."),
    COUNTRY_JURISDICTION_REQUEST_REQUIRED("CAT_400_572", "Country jurisdiction request required", "The country jurisdiction request body is required."),
    COUNTRY_JURISDICTION_REQUEST_INVALID("CAT_400_573", "Country jurisdiction request invalid", "The country jurisdiction request is invalid."),
    COUNTRY_JURISDICTION_CODE_REQUIRED("CAT_400_574", "Country code required", "The country code is required."),
    COUNTRY_JURISDICTION_CODE_TOO_LONG("CAT_400_575", "Country code too long", "The country code must not exceed 10 characters."),
    COUNTRY_JURISDICTION_NAME_REQUIRED("CAT_400_576", "Country jurisdiction name required", "The country jurisdiction name is required."),

    // -------------------------------------------------
    // EligibilityRule
    // -------------------------------------------------
    ELIGIBILITY_RULE_NOT_FOUND("CAT_404_580", "Eligibility rule not found", "The eligibility rule was not found."),
    ELIGIBILITY_RULE_ALREADY_EXISTS("CAT_400_581", "Eligibility rule already exists", "An eligibility rule with the same code already exists."),
    ELIGIBILITY_RULE_REQUEST_REQUIRED("CAT_400_582", "Eligibility rule request required", "The eligibility rule request body is required."),
    ELIGIBILITY_RULE_REQUEST_INVALID("CAT_400_583", "Eligibility rule request invalid", "The eligibility rule request is invalid."),
    ELIGIBILITY_RULE_CODE_REQUIRED("CAT_400_584", "Eligibility rule code required", "The eligibility rule code is required."),
    ELIGIBILITY_RULE_CODE_FORMAT_INVALID("CAT_400_585", "Eligibility rule code format invalid", "The eligibility rule code must contain only alphanumeric characters, hyphens, or underscores."),
    ELIGIBILITY_RULE_NAME_REQUIRED("CAT_400_586", "Eligibility rule name required", "The eligibility rule name is required."),
    ELIGIBILITY_RULE_FACT_NAME_REQUIRED("CAT_400_587", "Eligibility rule fact name required", "The fact name is required."),
    ELIGIBILITY_RULE_OPERATOR_REQUIRED("CAT_400_588", "Eligibility rule operator required", "The eligibility operator is required."),
    ELIGIBILITY_RULE_COMPARISON_VALUE_REQUIRED("CAT_400_589", "Eligibility rule comparison value required", "The comparison value is required."),

    // -------------------------------------------------
    // MarketSegment
    // -------------------------------------------------
    MARKET_SEGMENT_NOT_FOUND("CAT_404_590", "Market segment not found", "The market segment was not found."),
    MARKET_SEGMENT_ALREADY_EXISTS("CAT_400_591", "Market segment already exists", "A market segment with the same code already exists."),
    MARKET_SEGMENT_REQUEST_REQUIRED("CAT_400_592", "Market segment request required", "The market segment request body is required."),
    MARKET_SEGMENT_REQUEST_INVALID("CAT_400_593", "Market segment request invalid", "The market segment request is invalid."),
    MARKET_SEGMENT_CODE_REQUIRED("CAT_400_594", "Market segment code required", "The market segment code is required."),
    MARKET_SEGMENT_CODE_FORMAT_INVALID("CAT_400_595", "Market segment code format invalid", "The market segment code must contain only alphanumeric characters, hyphens, or underscores."),
    MARKET_SEGMENT_NAME_REQUIRED("CAT_400_596", "Market segment name required", "The market segment name is required."),

    // -------------------------------------------------
    // Offer (CRUD)
    // -------------------------------------------------
    OFFER_CRUD_NOT_FOUND("CAT_404_600", "Offer not found", "The offer was not found."),
    OFFER_CRUD_ALREADY_EXISTS("CAT_400_601", "Offer already exists", "An offer with the same code already exists."),
    OFFER_CRUD_REQUEST_REQUIRED("CAT_400_602", "Offer request required", "The offer request body is required."),
    OFFER_CRUD_REQUEST_INVALID("CAT_400_603", "Offer request invalid", "The offer request is invalid."),
    OFFER_CRUD_CODE_REQUIRED("CAT_400_604", "Offer code required", "The offer code is required."),
    OFFER_CRUD_CODE_FORMAT_INVALID("CAT_400_605", "Offer code format invalid", "The offer code must contain only alphanumeric characters, hyphens, or underscores."),
    OFFER_CRUD_NAME_REQUIRED("CAT_400_606", "Offer name required", "The offer name is required."),
    OFFER_CRUD_PRODUCT_ID_REQUIRED("CAT_400_607", "Offer product ID required", "The product ID is required."),
    OFFER_CRUD_DATE_RANGE_INVALID("CAT_400_608", "Offer date range invalid", "The offer sales date range is invalid."),

    // -------------------------------------------------
    // PriceAdjustment
    // -------------------------------------------------
    PRICE_ADJUSTMENT_NOT_FOUND("CAT_404_610", "Price adjustment not found", "The price adjustment was not found."),
    PRICE_ADJUSTMENT_ALREADY_EXISTS("CAT_400_611", "Price adjustment already exists", "A price adjustment already exists for this rule."),
    PRICE_ADJUSTMENT_REQUEST_REQUIRED("CAT_400_612", "Price adjustment request required", "The price adjustment request body is required."),
    PRICE_ADJUSTMENT_REQUEST_INVALID("CAT_400_613", "Price adjustment request invalid", "The price adjustment request is invalid."),
    PRICE_ADJUSTMENT_RULE_ID_REQUIRED("CAT_400_614", "Price adjustment rule ID required", "The price rule ID is required."),
    PRICE_ADJUSTMENT_TYPE_REQUIRED("CAT_400_615", "Price adjustment type required", "The adjustment type is required."),
    PRICE_ADJUSTMENT_VALUE_TYPE_REQUIRED("CAT_400_616", "Price adjustment value type required", "The adjustment value type is required."),
    PRICE_ADJUSTMENT_VALUE_REQUIRED("CAT_400_617", "Price adjustment value required", "The adjustment value is required."),
    PRICE_ADJUSTMENT_VALUE_INVALID("CAT_400_618", "Price adjustment value invalid", "The adjustment value must be greater than zero."),

    // -------------------------------------------------
    // PriceList
    // -------------------------------------------------
    PRICE_LIST_NOT_FOUND("CAT_404_620", "Price list not found", "The price list was not found."),
    PRICE_LIST_ALREADY_EXISTS("CAT_400_621", "Price list already exists", "A price list with the same code already exists."),
    PRICE_LIST_REQUEST_REQUIRED("CAT_400_622", "Price list request required", "The price list request body is required."),
    PRICE_LIST_REQUEST_INVALID("CAT_400_623", "Price list request invalid", "The price list request is invalid."),
    PRICE_LIST_CODE_REQUIRED("CAT_400_624", "Price list code required", "The price list code is required."),
    PRICE_LIST_CODE_FORMAT_INVALID("CAT_400_625", "Price list code format invalid", "The price list code must contain only alphanumeric characters, hyphens, or underscores."),
    PRICE_LIST_NAME_REQUIRED("CAT_400_626", "Price list name required", "The price list name is required."),
    PRICE_LIST_CURRENCY_REQUIRED("CAT_400_627", "Price list currency required", "The currency code is required."),

    // -------------------------------------------------
    // PriceRule
    // -------------------------------------------------
    PRICE_RULE_CRUD_NOT_FOUND("CAT_404_630", "Price rule not found", "The price rule was not found."),
    PRICE_RULE_CRUD_ALREADY_EXISTS("CAT_400_631", "Price rule already exists", "A price rule already exists for this price list."),
    PRICE_RULE_CRUD_REQUEST_REQUIRED("CAT_400_632", "Price rule request required", "The price rule request body is required."),
    PRICE_RULE_CRUD_REQUEST_INVALID("CAT_400_633", "Price rule request invalid", "The price rule request is invalid."),
    PRICE_RULE_CRUD_PRICE_LIST_ID_REQUIRED("CAT_400_634", "Price rule price list ID required", "The price list ID is required."),
    PRICE_RULE_CRUD_TYPE_REQUIRED("CAT_400_635", "Price rule type required", "The price rule type is required."),
    PRICE_RULE_CRUD_BASE_PRICE_REQUIRED("CAT_400_636", "Price rule base price required", "The base price is required."),
    PRICE_RULE_CRUD_BASE_PRICE_INVALID("CAT_400_637", "Price rule base price invalid", "The base price must be greater than or equal to zero."),

    // -------------------------------------------------
    // TaxClass
    // -------------------------------------------------
    TAX_CLASS_CRUD_NOT_FOUND("CAT_404_640", "Tax class not found", "The tax class was not found."),
    TAX_CLASS_ALREADY_EXISTS("CAT_400_641", "Tax class already exists", "A tax class with the same code already exists."),
    TAX_CLASS_REQUEST_REQUIRED("CAT_400_642", "Tax class request required", "The tax class request body is required."),
    TAX_CLASS_REQUEST_INVALID("CAT_400_643", "Tax class request invalid", "The tax class request is invalid."),
    TAX_CLASS_CODE_REQUIRED("CAT_400_644", "Tax class code required", "The tax class code is required."),
    TAX_CLASS_CODE_FORMAT_INVALID("CAT_400_645", "Tax class code format invalid", "The tax class code must contain only alphanumeric characters, hyphens, or underscores."),
    TAX_CLASS_NAME_REQUIRED("CAT_400_646", "Tax class name required", "The tax class name is required."),

    // -------------------------------------------------
    // TaxRule
    // -------------------------------------------------
    TAX_RULE_CRUD_NOT_FOUND("CAT_404_650", "Tax rule not found", "The tax rule was not found."),
    TAX_RULE_ALREADY_EXISTS("CAT_400_651", "Tax rule already exists", "A tax rule with the same code already exists."),
    TAX_RULE_REQUEST_REQUIRED("CAT_400_652", "Tax rule request required", "The tax rule request body is required."),
    TAX_RULE_REQUEST_INVALID("CAT_400_653", "Tax rule request invalid", "The tax rule request is invalid."),
    TAX_RULE_CODE_REQUIRED("CAT_400_654", "Tax rule code required", "The tax rule code is required."),
    TAX_RULE_CODE_FORMAT_INVALID("CAT_400_655", "Tax rule code format invalid", "The tax rule code must contain only alphanumeric characters, hyphens, or underscores."),
    TAX_RULE_NAME_REQUIRED("CAT_400_656", "Tax rule name required", "The tax rule name is required."),
    TAX_RULE_TAX_CLASS_ID_REQUIRED("CAT_400_657", "Tax rule tax class ID required", "The tax class ID is required."),
    TAX_RULE_COUNTRY_CODE_REQUIRED("CAT_400_658", "Tax rule country code required", "The country code is required."),
    TAX_RULE_RATE_REQUIRED("CAT_400_659", "Tax rule rate required", "The tax rate is required."),
    TAX_RULE_APPLICATION_MODE_REQUIRED("CAT_400_660", "Tax rule application mode required", "The tax application mode is required.");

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