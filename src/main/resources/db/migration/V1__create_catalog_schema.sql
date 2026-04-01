-- =========================================================
-- V1__create_catalog_schema.sql
-- Unified commercial catalog domain schema (Flyway)
-- =========================================================

CREATE SCHEMA IF NOT EXISTS catalog;
SET search_path TO catalog;

-- Recommended extensions
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- =========================================================
-- ENUM TYPES
-- =========================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'record_status') THEN
        CREATE TYPE record_status AS ENUM ('DRAFT', 'ACTIVE', 'INACTIVE', 'ARCHIVED');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'product_scope_type') THEN
        CREATE TYPE product_scope_type AS ENUM ('PRODUCT', 'VARIANT', 'OFFER');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'media_type_enum') THEN
        CREATE TYPE media_type_enum AS ENUM ('IMAGE', 'VIDEO', 'DOCUMENT', 'ICON', 'BANNER');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'content_type_enum') THEN
        CREATE TYPE content_type_enum AS ENUM ('DISPLAY', 'SEO', 'SHORT_COPY', 'LONG_COPY', 'LEGAL');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'adjustment_type_enum') THEN
        CREATE TYPE adjustment_type_enum AS ENUM ('DISCOUNT', 'SURCHARGE', 'OVERRIDE', 'MARKUP');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'adjustment_value_type_enum') THEN
        CREATE TYPE adjustment_value_type_enum AS ENUM ('PERCENT', 'FIXED_AMOUNT', 'REPLACE_PRICE');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'price_rule_type_enum') THEN
        CREATE TYPE price_rule_type_enum AS ENUM ('BASE', 'CONDITIONAL', 'PROMOTIONAL', 'SEASONAL', 'DYNAMIC');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'tax_application_mode_enum') THEN
        CREATE TYPE tax_application_mode_enum AS ENUM ('EXCLUSIVE', 'INCLUSIVE');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'bundle_item_mode_enum') THEN
        CREATE TYPE bundle_item_mode_enum AS ENUM ('REQUIRED', 'OPTIONAL');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'attribute_data_type_enum') THEN
        CREATE TYPE attribute_data_type_enum AS ENUM ('STRING', 'TEXT', 'INTEGER', 'DECIMAL', 'BOOLEAN', 'DATE', 'TIMESTAMP', 'JSON');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'availability_mode_enum') THEN
        CREATE TYPE availability_mode_enum AS ENUM (
            'ALWAYS_AVAILABLE',
            'DATE_WINDOW_ONLY',
            'SCHEDULE_DRIVEN',
            'CAPACITY_DRIVEN',
            'INVENTORY_DRIVEN',
            'POLICY_DRIVEN',
            'EXTERNAL_DECISION'
        );
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'eligibility_operator_enum') THEN
        CREATE TYPE eligibility_operator_enum AS ENUM (
            'EQUALS',
            'NOT_EQUALS',
            'IN',
            'NOT_IN',
            'GREATER_THAN',
            'GREATER_OR_EQUAL',
            'LESS_THAN',
            'LESS_OR_EQUAL',
            'BETWEEN',
            'EXISTS',
            'NOT_EXISTS'
        );
    END IF;
END$$;

-- =========================================================
-- TENANT + JURISDICTION
-- =========================================================

CREATE TABLE IF NOT EXISTS tenants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    default_currency_code CHAR(3) NULL,
    default_country_code CHAR(2) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS country_jurisdictions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code CHAR(2) NOT NULL,
    region_code VARCHAR(50) NULL,
    city_code VARCHAR(50) NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_country_jurisdictions_codes
    ON country_jurisdictions(country_code, region_code, city_code);

-- =========================================================
-- COMMON TABLES
-- =========================================================

CREATE TABLE IF NOT EXISTS channels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS market_segments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS product_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    requires_variant BOOLEAN NOT NULL DEFAULT TRUE,
    supports_bundles BOOLEAN NOT NULL DEFAULT FALSE,
    supports_pricing BOOLEAN NOT NULL DEFAULT TRUE,
    supports_tax BOOLEAN NOT NULL DEFAULT TRUE,
    supports_content BOOLEAN NOT NULL DEFAULT TRUE,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =========================================================
-- CORE PRODUCT TABLES
-- =========================================================

CREATE TABLE IF NOT EXISTS products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    product_type_id UUID NOT NULL REFERENCES product_types(id),
    parent_product_id UUID NULL REFERENCES products(id),
    status record_status NOT NULL DEFAULT 'DRAFT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_sellable BOOLEAN NOT NULL DEFAULT TRUE,
    is_bundle BOOLEAN NOT NULL DEFAULT FALSE,
    is_variant_only BOOLEAN NOT NULL DEFAULT FALSE,
    effective_from TIMESTAMPTZ NULL,
    effective_to TIMESTAMPTZ NULL,
    owner_domain VARCHAR(100) NULL,
    fulfillment_mode VARCHAR(100) NULL,
    version_no INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_products_effective_window
        CHECK (effective_to IS NULL OR effective_from IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_products_product_type_id ON products(product_type_id);
CREATE INDEX IF NOT EXISTS idx_products_status ON products(status);
CREATE INDEX IF NOT EXISTS idx_products_parent_product_id ON products(parent_product_id);

CREATE TABLE IF NOT EXISTS product_variants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    sku VARCHAR(120) NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    effective_from TIMESTAMPTZ NULL,
    effective_to TIMESTAMPTZ NULL,
    version_no INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_variants_effective_window
        CHECK (effective_to IS NULL OR effective_from IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_variants_product_id ON product_variants(product_id);
CREATE INDEX IF NOT EXISTS idx_product_variants_status ON product_variants(status);

-- =========================================================
-- OFFERS
-- =========================================================

CREATE TABLE IF NOT EXISTS offers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    channel_id UUID NULL REFERENCES channels(id),
    market_segment_id UUID NULL REFERENCES market_segments(id),
    status record_status NOT NULL DEFAULT 'DRAFT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_sellable BOOLEAN NOT NULL DEFAULT TRUE,
    sales_start_at TIMESTAMPTZ NULL,
    sales_end_at TIMESTAMPTZ NULL,
    usage_start_at TIMESTAMPTZ NULL,
    usage_end_at TIMESTAMPTZ NULL,
    min_quantity INTEGER NOT NULL DEFAULT 1,
    max_quantity INTEGER NULL,
    currency_code CHAR(3) NOT NULL DEFAULT 'KES',
    priority INTEGER NOT NULL DEFAULT 100,
    external_reference VARCHAR(120) NULL,
    notes TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_offers_sales_window
        CHECK (sales_end_at IS NULL OR sales_start_at IS NULL OR sales_end_at >= sales_start_at),
    CONSTRAINT chk_offers_usage_window
        CHECK (usage_end_at IS NULL OR usage_start_at IS NULL OR usage_end_at >= usage_start_at),
    CONSTRAINT chk_offers_quantity_range
        CHECK (max_quantity IS NULL OR max_quantity >= min_quantity)
);

CREATE INDEX IF NOT EXISTS idx_offers_product_id ON offers(product_id);
CREATE INDEX IF NOT EXISTS idx_offers_variant_id ON offers(product_variant_id);
CREATE INDEX IF NOT EXISTS idx_offers_channel_id ON offers(channel_id);
CREATE INDEX IF NOT EXISTS idx_offers_market_segment_id ON offers(market_segment_id);
CREATE INDEX IF NOT EXISTS idx_offers_status ON offers(status);

-- =========================================================
-- BUNDLES
-- =========================================================

CREATE TABLE IF NOT EXISTS bundles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    bundle_product_id UUID NOT NULL UNIQUE REFERENCES products(id) ON DELETE CASCADE,
    pricing_strategy VARCHAR(50) NOT NULL DEFAULT 'BUNDLE_PRICE',
    fulfillment_strategy VARCHAR(50) NOT NULL DEFAULT 'EXPLODE_TO_COMPONENTS',
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS bundle_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    bundle_id UUID NOT NULL REFERENCES bundles(id) ON DELETE CASCADE,
    child_product_id UUID NOT NULL REFERENCES products(id),
    child_variant_id UUID NULL REFERENCES product_variants(id),
    item_mode bundle_item_mode_enum NOT NULL DEFAULT 'REQUIRED',
    quantity NUMERIC(12,3) NOT NULL DEFAULT 1,
    sort_order INTEGER NOT NULL DEFAULT 0,
    is_price_included BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_bundle_child UNIQUE (bundle_id, child_product_id, child_variant_id)
);

CREATE INDEX IF NOT EXISTS idx_bundle_items_bundle_id ON bundle_items(bundle_id);

-- =========================================================
-- PRICING
-- =========================================================

CREATE TABLE IF NOT EXISTS price_lists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    channel_id UUID NULL REFERENCES channels(id),
    market_segment_id UUID NULL REFERENCES market_segments(id),
    currency_code CHAR(3) NOT NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    priority INTEGER NOT NULL DEFAULT 100,
    effective_from TIMESTAMPTZ NULL,
    effective_to TIMESTAMPTZ NULL,
    notes TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_price_lists_effective_window
        CHECK (effective_to IS NULL OR effective_from IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_price_lists_channel_id ON price_lists(channel_id);
CREATE INDEX IF NOT EXISTS idx_price_lists_market_segment_id ON price_lists(market_segment_id);

CREATE TABLE IF NOT EXISTS price_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    price_list_id UUID NOT NULL REFERENCES price_lists(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    rule_type price_rule_type_enum NOT NULL DEFAULT 'BASE',
    rule_name VARCHAR(255) NOT NULL,
    base_price NUMERIC(18,2) NOT NULL,
    min_quantity INTEGER NOT NULL DEFAULT 1,
    max_quantity INTEGER NULL,
    sale_start_at TIMESTAMPTZ NULL,
    sale_end_at TIMESTAMPTZ NULL,
    usage_start_at TIMESTAMPTZ NULL,
    usage_end_at TIMESTAMPTZ NULL,
    day_of_week_mask VARCHAR(20) NULL,
    priority INTEGER NOT NULL DEFAULT 100,
    stop_further_processing BOOLEAN NOT NULL DEFAULT FALSE,
    condition_expression JSONB NULL,
    notes TEXT NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_price_rules_target
        CHECK (offer_id IS NOT NULL OR product_id IS NOT NULL OR product_variant_id IS NOT NULL),
    CONSTRAINT chk_price_rules_quantity_range
        CHECK (max_quantity IS NULL OR max_quantity >= min_quantity),
    CONSTRAINT chk_price_rules_sale_window
        CHECK (sale_end_at IS NULL OR sale_start_at IS NULL OR sale_end_at >= sale_start_at),
    CONSTRAINT chk_price_rules_usage_window
        CHECK (usage_end_at IS NULL OR usage_start_at IS NULL OR usage_end_at >= usage_start_at)
);

CREATE INDEX IF NOT EXISTS idx_price_rules_price_list_id ON price_rules(price_list_id);
CREATE INDEX IF NOT EXISTS idx_price_rules_offer_id ON price_rules(offer_id);
CREATE INDEX IF NOT EXISTS idx_price_rules_product_id ON price_rules(product_id);
CREATE INDEX IF NOT EXISTS idx_price_rules_variant_id ON price_rules(product_variant_id);

CREATE TABLE IF NOT EXISTS price_adjustments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    price_rule_id UUID NOT NULL REFERENCES price_rules(id) ON DELETE CASCADE,
    adjustment_type adjustment_type_enum NOT NULL,
    value_type adjustment_value_type_enum NOT NULL,
    adjustment_value NUMERIC(18,4) NOT NULL,
    adjustment_name VARCHAR(255) NOT NULL,
    reason_code VARCHAR(80) NULL,
    condition_expression JSONB NULL,
    priority INTEGER NOT NULL DEFAULT 100,
    effective_from TIMESTAMPTZ NULL,
    effective_to TIMESTAMPTZ NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_price_adjustments_effective_window
        CHECK (effective_to IS NULL OR effective_from IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_price_adjustments_price_rule_id ON price_adjustments(price_rule_id);

-- =========================================================
-- TAX
-- =========================================================

CREATE TABLE IF NOT EXISTS tax_classes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS tax_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    tax_class_id UUID NOT NULL REFERENCES tax_classes(id),
    country_code CHAR(2) NULL,
    region_code VARCHAR(50) NULL,
    city_code VARCHAR(50) NULL,
    tax_rate NUMERIC(9,4) NOT NULL,
    application_mode tax_application_mode_enum NOT NULL DEFAULT 'EXCLUSIVE',
    channel_id UUID NULL REFERENCES channels(id),
    market_segment_id UUID NULL REFERENCES market_segments(id),
    effective_from TIMESTAMPTZ NOT NULL,
    effective_to TIMESTAMPTZ NULL,
    priority INTEGER NOT NULL DEFAULT 100,
    condition_expression JSONB NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_tax_rules_effective_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_tax_rules_tax_class_id ON tax_rules(tax_class_id);
CREATE INDEX IF NOT EXISTS idx_tax_rules_channel_id ON tax_rules(channel_id);
CREATE INDEX IF NOT EXISTS idx_tax_rules_market_segment_id ON tax_rules(market_segment_id);

CREATE TABLE IF NOT EXISTS product_tax_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope_type product_scope_type NOT NULL,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    tax_class_id UUID NOT NULL REFERENCES tax_classes(id),
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_product_tax_assignments_scope
        CHECK (
            (scope_type = 'PRODUCT' AND product_id IS NOT NULL AND product_variant_id IS NULL AND offer_id IS NULL)
            OR (scope_type = 'VARIANT' AND product_id IS NULL AND product_variant_id IS NOT NULL AND offer_id IS NULL)
            OR (scope_type = 'OFFER' AND product_id IS NULL AND product_variant_id IS NULL AND offer_id IS NOT NULL)
        ),
    CONSTRAINT chk_product_tax_assignments_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_tax_assignments_tax_class_id ON product_tax_assignments(tax_class_id);

-- =========================================================
-- PRESENTATION / CONTENT
-- =========================================================

CREATE TABLE IF NOT EXISTS product_contents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope_type product_scope_type NOT NULL,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    content_type content_type_enum NOT NULL DEFAULT 'DISPLAY',
    language_code VARCHAR(10) NOT NULL DEFAULT 'en',
    channel_id UUID NULL REFERENCES channels(id),
    title VARCHAR(255) NULL,
    subtitle VARCHAR(255) NULL,
    short_description TEXT NULL,
    long_description TEXT NULL,
    seo_title VARCHAR(255) NULL,
    seo_description TEXT NULL,
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_product_contents_scope
        CHECK (
            (scope_type = 'PRODUCT' AND product_id IS NOT NULL AND product_variant_id IS NULL AND offer_id IS NULL)
            OR (scope_type = 'VARIANT' AND product_id IS NULL AND product_variant_id IS NOT NULL AND offer_id IS NULL)
            OR (scope_type = 'OFFER' AND product_id IS NULL AND product_variant_id IS NULL AND offer_id IS NOT NULL)
        ),
    CONSTRAINT chk_product_contents_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_contents_product_id ON product_contents(product_id);
CREATE INDEX IF NOT EXISTS idx_product_contents_variant_id ON product_contents(product_variant_id);
CREATE INDEX IF NOT EXISTS idx_product_contents_offer_id ON product_contents(offer_id);

CREATE TABLE IF NOT EXISTS product_media (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope_type product_scope_type NOT NULL,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    media_type media_type_enum NOT NULL,
    channel_id UUID NULL REFERENCES channels(id),
    language_code VARCHAR(10) NULL,
    asset_url TEXT NOT NULL,
    alt_text VARCHAR(255) NULL,
    title VARCHAR(255) NULL,
    mime_type VARCHAR(100) NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_product_media_scope
        CHECK (
            (scope_type = 'PRODUCT' AND product_id IS NOT NULL AND product_variant_id IS NULL AND offer_id IS NULL)
            OR (scope_type = 'VARIANT' AND product_id IS NULL AND product_variant_id IS NOT NULL AND offer_id IS NULL)
            OR (scope_type = 'OFFER' AND product_id IS NULL AND product_variant_id IS NULL AND offer_id IS NOT NULL)
        ),
    CONSTRAINT chk_product_media_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_media_product_id ON product_media(product_id);
CREATE INDEX IF NOT EXISTS idx_product_media_variant_id ON product_media(product_variant_id);
CREATE INDEX IF NOT EXISTS idx_product_media_offer_id ON product_media(offer_id);

-- =========================================================
-- FLEXIBLE ATTRIBUTES
-- =========================================================

CREATE TABLE IF NOT EXISTS product_attribute_definitions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT NULL,
    data_type attribute_data_type_enum NOT NULL,
    applies_to product_scope_type NOT NULL DEFAULT 'PRODUCT',
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    is_filterable BOOLEAN NOT NULL DEFAULT FALSE,
    is_searchable BOOLEAN NOT NULL DEFAULT FALSE,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS product_attribute_values (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attribute_definition_id UUID NOT NULL REFERENCES product_attribute_definitions(id),
    scope_type product_scope_type NOT NULL,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    value_string VARCHAR(500) NULL,
    value_text TEXT NULL,
    value_integer BIGINT NULL,
    value_decimal NUMERIC(18,4) NULL,
    value_boolean BOOLEAN NULL,
    value_date DATE NULL,
    value_timestamp TIMESTAMPTZ NULL,
    value_json JSONB NULL,
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_product_attribute_values_scope
        CHECK (
            (scope_type = 'PRODUCT' AND product_id IS NOT NULL AND product_variant_id IS NULL AND offer_id IS NULL)
            OR (scope_type = 'VARIANT' AND product_id IS NULL AND product_variant_id IS NOT NULL AND offer_id IS NULL)
            OR (scope_type = 'OFFER' AND product_id IS NULL AND product_variant_id IS NULL AND offer_id IS NOT NULL)
        ),
    CONSTRAINT chk_product_attribute_values_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_attribute_values_attr_def_id ON product_attribute_values(attribute_definition_id);
CREATE INDEX IF NOT EXISTS idx_product_attribute_values_product_id ON product_attribute_values(product_id);
CREATE INDEX IF NOT EXISTS idx_product_attribute_values_variant_id ON product_attribute_values(product_variant_id);
CREATE INDEX IF NOT EXISTS idx_product_attribute_values_offer_id ON product_attribute_values(offer_id);

-- =========================================================
-- COMMERCIAL CONTROL
-- =========================================================

CREATE TABLE IF NOT EXISTS availability_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    availability_mode availability_mode_enum NOT NULL,
    description TEXT NULL,
    source_domain VARCHAR(100) NULL,
    source_reference VARCHAR(120) NULL,
    sale_start_at TIMESTAMPTZ NULL,
    sale_end_at TIMESTAMPTZ NULL,
    usage_start_at TIMESTAMPTZ NULL,
    usage_end_at TIMESTAMPTZ NULL,
    condition_expression JSONB NULL,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_availability_policies_sale_window
        CHECK (sale_end_at IS NULL OR sale_start_at IS NULL OR sale_end_at >= sale_start_at),
    CONSTRAINT chk_availability_policies_usage_window
        CHECK (usage_end_at IS NULL OR usage_start_at IS NULL OR usage_end_at >= usage_start_at)
);

CREATE TABLE IF NOT EXISTS product_availability_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope_type product_scope_type NOT NULL,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    availability_policy_id UUID NOT NULL REFERENCES availability_policies(id),
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_product_availability_assignments_scope
        CHECK (
            (scope_type = 'PRODUCT' AND product_id IS NOT NULL AND product_variant_id IS NULL AND offer_id IS NULL)
            OR (scope_type = 'VARIANT' AND product_id IS NULL AND product_variant_id IS NOT NULL AND offer_id IS NULL)
            OR (scope_type = 'OFFER' AND product_id IS NULL AND product_variant_id IS NULL AND offer_id IS NOT NULL)
        ),
    CONSTRAINT chk_product_availability_assignments_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_availability_assignments_policy_id
    ON product_availability_assignments(availability_policy_id);

CREATE TABLE IF NOT EXISTS eligibility_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT NULL,
    fact_name VARCHAR(120) NOT NULL,
    operator eligibility_operator_enum NOT NULL,
    comparison_value JSONB NULL,
    priority INTEGER NOT NULL DEFAULT 100,
    status record_status NOT NULL DEFAULT 'ACTIVE',
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_eligibility_rules_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE TABLE IF NOT EXISTS product_eligibility_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope_type product_scope_type NOT NULL,
    product_id UUID NULL REFERENCES products(id) ON DELETE CASCADE,
    product_variant_id UUID NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    offer_id UUID NULL REFERENCES offers(id) ON DELETE CASCADE,
    eligibility_rule_id UUID NOT NULL REFERENCES eligibility_rules(id),
    effective_from TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    effective_to TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_product_eligibility_assignments_scope
        CHECK (
            (scope_type = 'PRODUCT' AND product_id IS NOT NULL AND product_variant_id IS NULL AND offer_id IS NULL)
            OR (scope_type = 'VARIANT' AND product_id IS NULL AND product_variant_id IS NOT NULL AND offer_id IS NULL)
            OR (scope_type = 'OFFER' AND product_id IS NULL AND product_variant_id IS NULL AND offer_id IS NOT NULL)
        ),
    CONSTRAINT chk_product_eligibility_assignments_window
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX IF NOT EXISTS idx_product_eligibility_assignments_rule_id
    ON product_eligibility_assignments(eligibility_rule_id);

-- =========================================================
-- PROCESSED EVENTS (CDC GUARDRAIL)
-- =========================================================

CREATE TABLE IF NOT EXISTS processed_event (
    id VARCHAR(255) PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
