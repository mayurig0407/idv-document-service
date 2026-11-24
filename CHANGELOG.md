# Changelog

## 1.8.0 (unreleased)

### Changed
- MRZ date parsing moved into `MrzDates`; `MrzParser` no longer reads the system clock (IDV-212).

## 1.7.0

### Added
- Verification decisions are logged with a masked document number (IDV-118).
- Defect report template for release testing (IDV-131).

### Changed
- Spring Boot 3.5.16.

## 1.6.0

### Added
- `POST /v1/documents/verify`: TD3 MRZ parsing, all five check digits, and the 18+ and expiry policy (IDV-57, IDV-63, IDV-70).
- Rest Assured API tests, verification rules doc with the frozen API contract v1, Jenkins pipeline.
