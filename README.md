# Catalog Validation Guide

## Overview
This service manages product catalog entities (tenants, channels, jurisdictions, products/offers, rules, and supporting tax/availability metadata) and enforces business invariants before persisting or streaming them downstream. The focus of this release is to make those invariants explicit and easier to reason about while keeping the developer workflow lightweight.

## Getting Started
1. Install a compatible JDK (17 or newer) and ensure `JAVA_HOME` is defined.
2. Run `./gradlew clean build` to compile and execute the validation test suites.
3. Use `./gradlew bootRun` (or your preferred runner) to launch the service locally.
4. Point integration smoke tests at `http://localhost:8080` and seed sample payloads with the scripts in `src/test/resources`.

## Recent Validation Enhancements
- Tenant validation now checks both `status` and `isActive`, ensuring dormant tenants cannot be reactivated implicitly.
- Channel validation now validates blank input and enforces channel code consistency between requests and stored entities.
- Jurisdiction validation now also checks status so soft-deactivated regions stay isolated from pricing decisions.
- Product and offer validation now checks variant-only products and invalid quantity ranges, guarding against orphan variants and impossible min/max pairs.
- Price rule validation now checks invalid quantity and negative or null base price, preventing rules that would explode during pricing math.
- Tax validation now checks active tax class and non-negative tax rate so catalog responses remain audit-friendly.
- Availability validation now checks the usage window as well as the sale window to keep subscription and redemption windows aligned.
- Eligibility evaluation no longer fails the stream on the first non-matching rule in a reactive chain; it now collects the active rules and evaluates them cleanly so later matches are not skipped.
- Added reusable `requireUuid` and `requireText` guards for asserting identifier and text presence consistently across aggregates.

## Development Notes
- Validation logic generally lives alongside the aggregate or rule it protects (for example, `TenantValidator`, `ChannelValidator`, etc.). When you add a new scenario, co-locate tests in the matching `*ValidatorTest` suite so regressions are easy to spot.
- Use the guard helpers (`requireUuid`, `requireText`) instead of ad-hoc `Objects.requireNonNull` checks to keep error messaging uniform and localized.
- Stream processing stages prefer non-blocking, reactive operators. When tuning eligibility or availability flows, favor collecting state and evaluating once per signal to avoid short-circuit bugs.

## Contributing
1. Fork or branch from `main` and keep changes narrowly scoped.
2. Add or update tests for every new validation rule or behavioral tweak.
3. Run `./gradlew clean build` before opening a pull request to verify all validations pass.
4. Document new scenarios in this README so client teams understand the expected contract.
