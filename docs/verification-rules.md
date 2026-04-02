# Verification rules

`POST /v1/documents/verify` takes the two machine-readable-zone (MRZ) lines of a passport and returns `ACCEPTED` or `REJECTED`. This page is the source of truth for the rules. If the code disagrees with it, raise it with the team before changing either.

## Sources

ICAO Doc 9303, *Machine Readable Travel Documents*:
- Part 3: specifications common to all MRTDs (character set, dates, check digits)
- Part 4: TD3 machine-readable passports

## Supported documents

TD3 passports only: 2 lines of 44 characters, using `A`–`Z`, `0`–`9` and the filler `<`. Line 1 starts with `P`.

### Line 2 layout

Positions are 1-based, as in ICAO 9303.

| Positions | Field | Check digit at |
|---|---|---|
| 1–9 | Document number | 10 |
| 11–13 | Nationality | – |
| 14–19 | Date of birth (YYMMDD) | 20 |
| 21 | Sex (`M`, `F` or `<`) | – |
| 22–27 | Date of expiry (YYMMDD) | 28 |
| 29–42 | Personal number or other optional data | 43 |
| 44 | Composite check digit | – |

## Rule 1: check digits

Every check digit on line 2 must be valid. Otherwise the result is `REJECTED` with reason `CHECK_DIGIT_MISMATCH`, and the failing checks are listed in `failedChecks`.

- Algorithm (Part 3): character values `0`–`9` = 0–9, `A`–`Z` = 10–35, `<` = 0. Multiply each value by the repeating weights 7, 3, 1. The check digit is the sum modulo 10.
- If positions 29–42 are all filler, position 43 may be `<` or `0`.
- The composite check digit (position 44) is computed over positions 1–10, 14–20 and 22–43.

## Rule 2: minimum age

The holder must be **18 or older** on the verification date. Otherwise: reason `UNDERAGE`.

## Rule 3: document not expired

The document is valid **up to and including** its expiry date. After that: reason `DOCUMENT_EXPIRED`.

## Verification date

The verification date is the server's current date in **UTC**.

## Malformed input

If either line isn't 44 valid characters, or a date isn't a real calendar date, the API returns HTTP 400 with a problem-details body (`"title": "Malformed MRZ"`). A blank line also returns HTTP 400.

## API contract v1 (frozen)

Mobile clients are pinned to this contract. Do not add, remove or rename fields in v1.

Request:

```json
{ "mrzLine1": "<44 characters>", "mrzLine2": "<44 characters>" }
```

Response (HTTP 200):

```json
{ "decision": "REJECTED", "reasons": ["DOCUMENT_EXPIRED"], "failedChecks": [] }
```

| Field | Values |
|---|---|
| `decision` | `ACCEPTED` or `REJECTED` |
| `reasons` | Zero or more of `CHECK_DIGIT_MISMATCH`, `UNDERAGE`, `DOCUMENT_EXPIRED` |
| `failedChecks` | Zero or more of `DOCUMENT_NUMBER`, `DATE_OF_BIRTH`, `EXPIRY_DATE`, `OPTIONAL_DATA`, `COMPOSITE` |

## Test data

Never use real passport data in tests, fixtures or tickets. Use synthetic MRZs with ICAO's fictional issuing state `UTO` and made-up names (see `Td3Mrz` in the test sources).
