# idv-document-service

Checks passport machine-readable zones (MRZ) for the identity-verification flow. It reads the two TD3 lines, validates their check digits and applies the eligibility policy (18 or older, document not expired).

The rules this service implements are in [docs/verification-rules.md](docs/verification-rules.md).

## Build and run

Requires Java 17+ and Maven 3.9+.

```bash
mvn verify            # build and run all tests
mvn spring-boot:run   # start on http://localhost:8080
```

## Try it

```bash
curl -s localhost:8080/v1/documents/verify \
  -H 'Content-Type: application/json' \
  -d '{"mrzLine1":"P<UTOMARLOW<<ELENA<ROSE<<<<<<<<<<<<<<<<<<<<<",
       "mrzLine2":"YT8305LM24UTO9004126F2909185<<<<<<<<<<<<<<<4"}'
```

```json
{"decision":"ACCEPTED","reasons":[],"failedChecks":[]}
```

The sample is synthetic: `UTO` is ICAO's fictional issuing state.

## Layout

| Package | What it does |
|---|---|
| `mrz` | Parsing (`MrzParser`, `MrzDates`) and check digits (`CheckDigits`) |
| `policy` | Eligibility rules (`EligibilityPolicy`) |
| `verification` | Runs parsing, check digits and policy in order; result types |
| `api` | REST controller, request and response bodies, error handling |

## Team agreements

- API contract v1 is frozen (see the rules doc).
- The full test suite must finish in under 2 minutes on Jenkins.
- Synthetic test data only (issuing state `UTO`, made-up names). No real passport data in code, tests, logs or tickets.
