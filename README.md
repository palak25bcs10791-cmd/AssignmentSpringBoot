# Palak Agarwal
25BCS10791 -- palak.25bcs10791@sst.scaler.com
Spring Boot Assignment -- Independent Makers Marketplace

# Independent Makers Marketplace

Spring Boot REST API for seller profiles and their product listings.

## Setup
Requires Java 17+ and Maven 3.9+.

    mvn test
    mvn spring-boot:run

The API runs at http://localhost:8080.

## Database
File-based H2 (relational), stored in `./data/`, so records survive restarts. No installation needed.
Delete `data/` to reset. Settings are in `application.properties`.

## Endpoints
| Action | Profiles | Listings |
|---|---|---|
| Create, list | POST, GET `/api/profiles` | POST, GET `/api/listings` |
| Get, replace, patch | GET, PUT, PATCH `/api/profiles/{id}` | GET, PUT, PATCH `/api/listings/{id}` |
| Search | GET `/api/profiles/search?tag=` | GET `/api/listings/search?tag=` |
| By owner | | GET `/api/listings/by-owner/{ownerId}` |

Example bodies for every case are in `requests.http`.

## DTO decisions
- Separate create, replace, patch and response records; entities never leave the service layer.
- IDs come from the database and are not accepted in request bodies.
- PUT requires every editable field.
- PATCH changes only non-null fields. An explicit `null` is treated like an omitted field (unchanged). Blank strings and empty tag sets are rejected with 400.
- Listings refer to their owner by `sellerId`. PUT or PATCH may move a listing to another existing profile.
- Emails are stored in lowercase and are unique regardless of case.
- Tag search matches a whole tag, ignoring case.

## Errors
400 invalid input, 404 missing record or owner, 409 duplicate email.

## Verification results `mvn test`: 
BUILD SUCCESS. Covers profile and listing creation, mixed-case and empty tag search, owner lookup, unknown owner (404), duplicate email (409), profile patch, blank and invalid input (400), and a missing listing (404).
