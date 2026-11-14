# GoRent — API & Page URL Contract

| | |
| --- | --- |
| **Status** | Draft — complete, awaiting team review before implementation |
| **Owner** | Hassan Al-Habbas (backend) |
| **Task** | #52 — Server client communication development |
| **Based on** | GoRent SRS (CSC 305, Team 2) |

This document defines the page URLs and the REST API the backend exposes, so the
frontend knows exactly what to call and what it receives.

**How to read it.** Sections 1–6 set the rules (URLs, methods, naming). Section 7
defines each resource's fields, Section 8 the errors, Section 9 image upload, and
the appendix lists every endpoint in one place. `§` numbers refer to the SRS.

**Traceability.** Each section ends with a table of its deviations from the SRS —
the SRS's wording, ours, and the reason. Items marked *Addition* go beyond the SRS
and are open for the team to accept or reject.

### Scope

This contract defines the **interface** between the browser and the server — and only that:

| Defined here (task #52) | Not defined here — owned by other tasks |
| --- | --- |
| Page URLs and API endpoints | Business rules and processing — #51 Server logic and process |
| HTTP methods, status codes and the error format | Database design and storage — #50, #54 |
| JSON field names, formats and value types | Java class design — #31 |
| Which endpoints require a logged-in user | Page design and frontend code — frontend team |
| Sessions, CSRF and upload transport | |

Where the interface had to name a business rule (for example a `lateReturnFee` field), the rule is a **proposal** for its owner to confirm, change or reject. The contract is then updated to match. Code snippets for the frontend are **examples** of how to call the API, not required implementations.

### Proposals for other task owners

| Proposal | Section | Owner |
| --- | --- | --- |
| Listed vehicle price: fixed, open to offers, or none (`dailyPrice`, `priceNegotiable`), and a fixed price locks the terms' daily price | 7.1, 7.5 | Team / #51 |
| Renter sends dates with a rental request; unanswered requests become `EXPIRED` | 7.5 | #51 |
| Day count includes both the start and end date; dates are Saudi calendar days | 6, 7.5 | #51 |
| Return types `ON_TIME` / `EARLY` / `LATE` / `EXTENSION`, their fees and cost formulas | 7.7 | #51 |
| Return request `cancel`; one open return request per rental; owner edits reset both confirmations | 7.7 | #51 |
| Final return statuses `RETURNED` / `EXTENDED` | 7.7 | #51 |
| `currentPassword` required to change password or email | 7.2 | #51 |
| Contact details hidden from visitors who are not logged in | 7.4 | #51 |
| A rented vehicle cannot be edited or deleted (editing is SRS §3.1.3.3; deletion is the proposal) | 7.1 | #51 |
| Username rules (3–20 characters, `a–z 0–9 _`, lowercase, permanent) | 7.3 | #51 |
| Uploaded images: type checked from file content; location metadata removed | 9 | #51 |
| Uploaded files stored under server-generated names | 9 | #50 |

## Contents

1. [URL structure: pages vs. API](#1-url-structure-pages-vs-api)
2. [Resource naming](#2-resource-naming)
3. [HTTP methods & operations](#3-http-methods--operations)
4. [State transitions](#4-state-transitions)
5. [HTML page URLs](#5-html-page-urls)
6. [JSON field naming](#6-json-field-naming)
7. [Resource fields](#7-resource-fields)
   - [7.1 Vehicle](#71-vehicle)
   - [7.2 Account](#72-account)
   - [7.3 Authentication](#73-authentication)
   - [7.4 User profile](#74-user-profile)
   - [7.5 Rental request](#75-rental-request)
   - [7.6 Rental](#76-rental)
   - [7.7 Return request](#77-return-request)
8. [Errors & status codes](#8-errors--status-codes)
9. [Image upload](#9-image-upload)
- [Appendix: Endpoint index](#appendix-endpoint-index)

## 1. URL structure: pages vs. API

The backend serves two surfaces from the **same origin**:

| Surface | URL shape | Returns | Called by |
| --- | --- | --- | --- |
| HTML pages | root paths — `/`, `/login`, `/vehicles` | rendered HTML (Thymeleaf) | browser navigation |
| REST API | `/api/...` — e.g. `/api/vehicles` | JSON | frontend `fetch()` |

Because both are same-origin, the frontend uses **relative URLs** (`/api/...`) — no host and no CORS to deal with.

**No API versioning.** We use plain `/api`, not `/api/v1`. Versioning mainly helps
when external clients must keep working across breaking changes; here there is one
in-house frontend updated alongside the backend, so parallel versions would be
unneeded overhead.

### SRS deviation

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| REST URL prefix | flat root paths, no prefix — e.g. `/account/modification`, `/account/delete` (§1.2, §3.1.2) | `/api/...` prefix for all REST endpoints | Removes page-vs-data ambiguity — the SRS's flat paths can't distinguish an HTML page from an API call. |

## 2. Resource naming

Rules for naming the resources (the "things") in API URLs:

- **Plural nouns** for collections — `/api/vehicles`; an item is `/api/vehicles/{id}`.
- **Lowercase, kebab-case** for multi-word names — `/api/rental-requests` (not camelCase, not underscores).
- **Singleton exception** — the current user's own account is singular, `/api/account`, since there is only ever one.

### Resources

| Resource | URL | Notes |
| --- | --- | --- |
| Vehicle | `/api/vehicles` · `/api/vehicles/{id}` | collection + item |
| Category | `/api/categories` | read-only list of vehicle categories, for the drop-down when adding a vehicle (§3.1.3.1) |
| Own account | `/api/account` | the logged-in user's account (singleton) |
| Own settings | `/api/account/settings` | the logged-in user's preferences — theme, privacy, two-factor (singleton) |
| Own vehicles | `/api/account/vehicles` | all of the logged-in user's vehicles, in every status — for the dashboard (read-only list) |
| User profile | `/api/users/{username}` · `/api/users/{username}/vehicles` | public profile of any user, and their rentable vehicles |
| Rental request | `/api/rental-requests` · `/api/rental-requests/{id}` | a renter's request to rent a vehicle, before both parties agree |
| Rental | `/api/rentals` · `/api/rentals/{id}` | an agreed rental, created when both parties agree to the terms |
| Return request | `/api/return-requests` · `/api/return-requests/{id}` | a request to end or extend a rental |

### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| User profile path | `/user/{username}` — singular (§3.1.2.3) | `/api/users/{username}` — plural | Consistency — every other collection is plural; a singular `user` would be the only exception. |
| Rental request | "rent request" (§3.1.5.1) | `rental-requests` | As a noun, "rent" usually means the payment; "rental" is the noun for the act of renting, and it matches the `rentals` resource. |

## 3. HTTP methods & operations

Actions are expressed by the **HTTP method**; the URL stays a noun.

| Operation | Method + URL |
| --- | --- |
| List | `GET /api/vehicles` |
| Read one | `GET /api/vehicles/{id}` |
| Create | `POST /api/vehicles` |
| Update | `PATCH /api/vehicles/{id}` |
| Delete | `DELETE /api/vehicles/{id}` |

The main create / read / update / delete endpoints (every endpoint is listed in the [appendix](#appendix-endpoint-index)):

| Action | Method + URL |
| --- | --- |
| View account | `GET /api/account` |
| Edit account | `PATCH /api/account` |
| Delete account | `DELETE /api/account` |
| View settings | `GET /api/account/settings` |
| Edit settings | `PATCH /api/account/settings` |
| List own vehicles (dashboard) | `GET /api/account/vehicles` |
| Add vehicle | `POST /api/vehicles` |
| View vehicle | `GET /api/vehicles/{id}` |
| Edit vehicle | `PATCH /api/vehicles/{id}` |
| Delete vehicle | `DELETE /api/vehicles/{id}` |

### Auth actions

Action endpoints (not CRUD nouns), flat — no `auth` prefix:

- `POST /api/register` · `/api/register/verify` · `/api/register/complete` · `/api/register/cancel` · `/api/register/resend-code`
- `POST /api/login` · `/api/login/verify` · `/api/login/resend-code`
- `POST /api/logout`

Request bodies and responses are in Section 7.3.

### Browse & search

Browsing and searching rentable vehicles are the **same endpoint** — a filtered list on the collection via query parameters. Like the browse and search pages, it requires a logged-in user (§4.1):

- Browse (filters): `GET /api/vehicles?category=sedan&city=riyadh`
- Several cities: `GET /api/vehicles?city=riyadh&city=jeddah`
- Typed search: `GET /api/vehicles?q=corolla`
- Combined: `GET /api/vehicles?q=corolla&category=sedan`

The free-text search term is the **`q`** parameter. The `city` filter can be repeated to match any of several cities. The `category` filter takes the category's **slug** (see Section 7.1).

### Lists & pagination

Every list endpoint is paginated with two query parameters:

| Parameter | Meaning | Default |
| --- | --- | --- |
| `page` | page number, starting at `0` | `0` |
| `size` | items per page, at most `100` | `20` |

Example: `GET /api/vehicles?city=riyadh&page=1&size=20`. The response wraps the items with the paging information:

```json
{
  "items": [ { "id": 42, "make": "Toyota", "model": "Camry" } ],
  "page": 1,
  "size": 20,
  "totalItems": 134,
  "totalPages": 7
}
```

This applies to `GET /api/vehicles`, `/api/users/{username}/vehicles`, `/api/account/vehicles`, `/api/rental-requests`, `/api/rentals` and `/api/return-requests`. The one exception is `GET /api/categories`, a short fixed list for a drop-down, which returns a plain array.

> **Future consideration (not built).** If an AI natural-language search is added
> (e.g. "an SUV for a family of 5 with CVT and good fuel economy"), it would be a
> separate `POST /api/vehicles/search` with a JSON body `{ "query": "..." }`,
> alongside the `GET` search — a long sentence does not fit in a URL query string.

### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Action encoding | action in the path + POST for most changes — e.g. `POST /account/modification`, `POST /account/delete` (§1.2, §3.1.2–3.1.5) | HTTP method expresses the action; URL stays a noun — `PATCH` / `DELETE /api/account` | Self-describing, standard REST; sensitive data goes in the request body over HTTPS, so POST-for-everything isn't needed. |
| Browse vs. search | two separate features/pages (§3.1.4.1, §3.1.4.2) | one endpoint — `GET /api/vehicles` with query params (`q`, filters) | Filtering a collection is conventionally query params; the pages stay separate, the API is one filtered list. |
| Pagination | not specified | `page` / `size` parameters and a paged response | Lists can grow to thousands of vehicles; paging keeps responses small and fast (§5.1). |
| Vehicle class filter | "vehicle class/type" (§3.1.3.1); browse "by type" (§3.1.4.1) | `category` | "Category" is the precise word for a classification (SUV, sedan…) and matches the DB; "type" already names the return-request type and is often reserved in APIs for an object's kind. |
| Location filter | browse "by location" (§3.1.4.1) | `city` (repeatable) | A vehicle's location is a city, so the name says exactly what it filters on; repeating it allows several cities. |

## 4. State transitions

Status changes use the pattern that fits the nature of the change:

- **A plain field → `PATCH` the resource.** A vehicle's rentable status is just a field, so it is part of editing the vehicle — no separate endpoint:
  `PATCH /api/vehicles/{id}` with `{"status": "RENTABLE"}`
- **A workflow command → `POST` to an action sub-resource.** Rental and return steps carry their own data, trigger side effects, and depend on who acts, so each is an explicit action.

### Rental request actions

| Action | Method + URL | Meaning |
| --- | --- | --- |
| Accept | `POST /api/rental-requests/{id}/accept` | owner accepts the request; the terms are then settled (7.5) |
| Deny | `POST /api/rental-requests/{id}/deny` | owner denies the request |
| Cancel | `POST /api/rental-requests/{id}/cancel` | either party cancels |
| Agree | `POST /api/rental-requests/{id}/agree` | a party agrees to the current terms (both needed) |

### Return request actions

| Action | Method + URL | Meaning |
| --- | --- | --- |
| Confirm | `POST /api/return-requests/{id}/confirm` | a party confirms the return request's terms (both needed) |
| Delay | `POST /api/return-requests/{id}/delay` | either party postpones confirming |
| Cancel | `POST /api/return-requests/{id}/cancel` | either party withdraws the request; the rental is unchanged |
| Mark returned | `POST /api/return-requests/{id}/mark-returned` | owner sets the vehicle as returned when the system was not informed |

### SRS notes

The SRS already handles these steps as POST messages to the server (§3.1.5.1, §3.1.5.3); this section gives them concrete paths. `mark-returned` is our wording for the SRS's "set the vehicle as returned" (§3.1.5.3, step 3) — same meaning. The return request `cancel` action is an addition — see Section 7.7.

## 5. HTML page URLs

**Rule:** a page URL is its API URL without the `/api` prefix (e.g. the `/vehicles` page gets its data from `/api/vehicles`). Exceptions are listed below the table.

| Page | URL | Notes |
| --- | --- | --- |
| Base / landing | `/` | |
| Terms of service | `/terms-of-service` | |
| Privacy policy | `/privacy-policy` | |
| Registration | `/register` | |
| Log-in | `/login` | |
| Browsing | `/vehicles` | login required |
| Search | `/search` | login required; separate page from browsing; uses `GET /api/vehicles?q=` |
| Add vehicle | `/vehicles/new` | login required (§3.1.3.1) |
| Vehicle page | `/vehicles/{id}` | public; visitors who are not logged in see the read-only view (§4.1) |
| Own profile | `/my-profile` | login required |
| Other user's profile | `/users/{username}` | public (§4.1) |
| Dashboard | `/dashboard` | login required |
| Rental requests | `/rental-requests` | login required |
| Return requests | `/return-requests` | login required |
| Account settings | `/settings` | login required |
| Account deletion | `/settings/delete-account` | login required, **and** the password confirmed recently (§3.1.2.2) — otherwise redirected to `/settings` |

Pages marked "login required" redirect visitors who are not logged in to `/login` (Section 8). The public pages follow §4.1.

**Exceptions to the rule:**

- `/search` — browsing and searching share one API endpoint, but they are separate pages so the frontend can design them differently.
- `/my-profile` — the logged-in user's own profile (SRS name).
- `/settings` — the API is `/api/account`, but the page also holds theme, privacy and two-factor settings (§3.1.2.2), so "settings" describes it better.
- `/terms-of-service`, `/privacy-policy` — static pages with no API.
- `/vehicles/new` — the form for `POST /api/vehicles`; `new` cannot clash with a vehicle id, which is a number.
- `/settings/delete-account` — the deletion page the SRS opens after the password popup (§3.1.2.2); it uses `DELETE /api/account`.

**Redirect:** if a logged-in user opens `/users/{their own username}`, they are redirected to `/my-profile` with a temporary (302) redirect. Anyone else gets the normal public profile.

### SRS deviation

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Other user's profile page | `/user/{username}` — singular (§3.1.2.3) | `/users/{username}` — plural | Matches the API path (Section 2); every other collection is plural. |

## 6. JSON field naming

Rules for field names and value formats in request and response bodies:

| Item | Rule | Example |
| --- | --- | --- |
| Casing | camelCase | `dailyPrice`, `pickupAddress` |
| Own ID | `id` | `{"id": 42}` |
| Reference to another resource | `<resource>Id` | `vehicleId`, `rentalId` |
| Related resource the frontend displays | small embedded summary object | `"owner": {"id": 7, "username": "saad"}` |
| Timestamp | ISO 8601 in UTC; field name ends in `At` | `"createdAt": "2026-11-06T14:30:00Z"` |
| Date only | ISO 8601 date, a **Saudi calendar date** (Asia/Riyadh); field name ends in `Date` | `"startDate": "2026-11-20"` |
| Boolean | describes the state; no `is` prefix | `twoFactorEnabled`, `showEmail` |
| Enum value | UPPER_SNAKE_CASE | `"status": "NOT_RENTABLE"` |
| Array | plural name | `images`, `vehicles` |
| Money | integer in halalas | `"totalCost": 65000` |

GoRent serves Saudi Arabia only (§1.4), so every date-only value means a calendar day in Saudi time. Where the exact moment matters (e.g. when a rental is due back), the server sends a UTC timestamp as well, so the frontend never converts time zones.

A related resource is embedded as a summary object when the frontend needs to show or link to it (e.g. the owner's username for the profile link), which saves an extra request; otherwise only its `<resource>Id` is sent.

**`null` vs. a missing field.** The two mean different things:

- **`null`** — the field applies, but has no value *yet* (e.g. `rentalId` before a request is agreed, `returnedAt` before a return, `phone` on your own account when you have not added one).
- **Left out** — the field is hidden from this viewer, or does not apply to this object (e.g. a profile's hidden email, 7.4; an `extraCost` on an early-return request, 7.7).

Booleans have no `is` prefix because Jackson (the JSON library Spring uses) drops `is` from boolean getters, so an `isRentable` field would be sent as `rentable` and would not match this contract.

### Money

- All money fields are **integers in halalas** (1 SAR = 100 halalas): `15050` means 150.50 SAR. Money is never sent as a decimal number, because JavaScript stores numbers as floating point and arithmetic on them can be inexact.
- Field names carry no unit or currency suffix. SAR is the only currency — the SRS excludes out-of-country service (§1.4).
- **The server does all money calculations** (e.g. the early-return cost, §3.1.5.3) in one place. The frontend only displays the values it receives.
- Suggestion for the frontend: convert halalas to SAR for display in one shared helper (e.g. `formatSar(halalas)`) instead of dividing on each screen.

### SRS notes

No deviations — the SRS does not specify a JSON format.

## 7. Resource fields

The JSON fields of each resource, following the rules in Section 6.

### 7.1 Vehicle

| Field | Example | Visible to | Editable after creation |
| --- | --- | --- | --- |
| `id` | `42` | everyone | — |
| `owner` | `{"id": 7, "username": "saad"}` | everyone | no |
| `category` | `{"id": 3, "slug": "sedan", "name": "Sedan"}` | everyone | no |
| `make` | `"Toyota"` | everyone | no |
| `model` | `"Camry"` | everyone | no |
| `ownershipYear` | `2021` | everyone | no |
| `vin` | `"1HGCM82633A004352"` | **owner only** | no |
| `registrationStatus` | `"VALID"` | **owner only** | no |
| `dailyPrice` | `15000` (150 SAR) or `null` | everyone | yes |
| `priceNegotiable` | `true` | everyone | yes |
| `city` | `"Riyadh"` | everyone | yes |
| `status` | `"RENTABLE"` | everyone | yes — via `PATCH` (Section 4) |
| `description` | `"Clean, non-smoker"` | everyone | yes |
| `images` | `[{"id": 1, "url": "/images/vehicles/7f3a9c2e.jpg"}]` | everyone | yes — via Section 9 |
| `attributes` | `[{"name": "horsepower", "value": 300, "unit": "hp"}]` | everyone | yes |

- **Not editable after creation:** category, make, model, ownership year, VIN and registration — so a listing cannot turn into a different vehicle (§3.1.3.3).
- **Owner only:** `vin` and `registrationStatus` are sensitive and are left out of the public view (§3.1.4.4).
- **`status`:** `RENTABLE` / `NOT_RENTABLE` / `RENTED` (§3.1.3.2). The owner switches between `RENTABLE` and `NOT_RENTABLE`; `RENTED` is set only by the system when a rental starts, and cannot be set with `PATCH`.
- **New vehicles start as `NOT_RENTABLE`**, so the owner can fix mistakes or list it later (§3.1.3.1 step 3). The `201` response shows this status.
- **No edits or deletion while `RENTED`.** A vehicle and its images can only be changed when it is not rented (§3.1.3.3). Deleting a rented vehicle is also rejected, so an active rental never points to a vehicle that no longer exists. Both get `409 INVALID_STATE` (Section 8).
- **`images`:** 1 to 5 images (§3.1.3.2), in display order; the first is the cover. Each has an `id` so a single image can be replaced or removed. Uploading and changing images is in Section 9.
- **`attributes`:** the optional extra fields (§3.1.3.1). `value` is a number or text; `unit` is omitted for text values.
- **Pricing** *(addition beyond the SRS — pending team review):* `dailyPrice` is the owner's price per day in halalas, or `null` for no listed price. `priceNegotiable` says whether the renter may propose a different price:

  | Case | `dailyPrice` | `priceNegotiable` |
  | --- | --- | --- |
  | Fixed price — rent at the listed price | `15000` | `false` |
  | Listed price, open to offers | `15000` | `true` |
  | No listed price — negotiate everything | `null` | `true` |

**Category object.** `GET /api/categories` returns the list for the drop-down. Each category is `{id, slug, name}`: `slug` is a lowercase, kebab-case code used in URLs (`sedan`, `pickup-truck`), and `name` is the display text. Filters use the slug, so renaming a category's display name never breaks a link.

### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Brand field | "manufacturer/brand" (§3.1.3.1) | `make` | "Make / model / year" is the standard automotive naming. |
| Location field | "location" | `city` | Same reason as the `city` filter (Section 3): a vehicle's location is a city. |
| Pricing | the owner sets the cost after accepting a request (§3.1.5.1); no listed price | `dailyPrice` + `priceNegotiable` | Lets an owner list a fixed price so renters don't have to wait for one, while keeping negotiation as an option. *Pending team review.* |
| Deleting a rented vehicle | not specified (§3.1.3.4) | rejected with `409 INVALID_STATE` | An active rental must not lose its vehicle. *Addition.* |

### 7.2 Account

The logged-in user's own account: `GET` / `PATCH` / `DELETE /api/account` (§3.1.2).

| Field | Example | Editable | Notes |
| --- | --- | --- | --- |
| `id` | `7` | no | |
| `username` | `"saad"` | no | read-only (§3.1.2.1) |
| `email` | `"saad@example.com"` | yes | needs `currentPassword`; the new address must be verified before it takes effect (§3.1.2.1) |
| `nickname` | `"Saad"` | yes | 3–30 characters (§3.1.1.1) |
| `phone` | `"+966501234567"` or `null` | yes | optional; E.164 format |
| `address` | `{"city": "Riyadh", "street": "King Fahd Rd"}` | yes | Saudi Arabia only; `city` and `street` both required (§3.1.1.1) |
| `createdAt` | `"2026-11-02T09:15:00Z"` | no | account creation date (§3.1.2.1) |
| `password` | — | write-only | accepted on `PATCH`, needs `currentPassword`; never returned |

- **`PATCH` sends only the changed fields** (§3.1.2.1 step 3).
- **Re-authentication** *(addition beyond the SRS)*: a `PATCH` that changes `password` or `email` must include `currentPassword`. This stops anyone with access to a logged-in browser from taking over the account (OWASP standard).

  ```json
  { "password": "New#Pass1", "currentPassword": "Old#Pass1" }
  ```

- **Never sent to the client:** password hash, OTP data, failed-login count, lock time and account status are server-internal.

#### Settings

The user's preferences: `GET` / `PATCH /api/account/settings` (§3.1.2.2). Kept apart from the account because they are preferences, not identity data, and they never need `currentPassword`.

| Field | Default | Notes |
| --- | --- | --- |
| `twoFactorEnabled` | `true` | |
| `theme` | `"LIGHT"` | `LIGHT` / `DARK` |
| `showEmail` | `true` | show email on the public profile |
| `showPhone` | `false` | show phone on the public profile |
| `showCity` | `false` | show city on the public profile — the street is never public |
| `optionalCookiesAllowed` | `false` | |
| `rentableAfterReturn` | `false` | whether a returned vehicle goes straight back to `RENTABLE`; by default it becomes not rentable until the owner changes it (§3.1.5.3) |

#### Deletion & data export

| Action | Method + URL |
| --- | --- |
| Confirm password (before opening the deletion page) | `POST /api/account/confirm-password` — body `{"password": "..."}` → `204`; a wrong password → `401 INVALID_CREDENTIALS` |
| Delete account | `DELETE /api/account` — no body |
| Download my data | `GET /api/account/data-export` — returns a JSON file |

- **Deletion** follows the SRS's two server checks (§3.1.2.2): the user is logged in, **and** confirmed their password recently in this session. The password is not sent in the `DELETE` body, because HTTP does not define a meaning for one and some clients and proxies drop it.
- **Typing the username** to confirm deletion is a frontend-only safety step ("not for security", §3.1.2.2) and is not sent to the server.

#### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Location field | "location" — city and street (§3.1.1.1) | `address` `{city, street}` | It is an address; keeps it clearly separate from a vehicle's `city`. |
| Show-location toggle | "show location to others" (§3.1.2.2) | `showCity` | A street address on a public profile is a privacy risk; only the city is ever shown, and the name says so. |
| Password / email change | no current-password check (§3.1.2.1) | requires `currentPassword` | Prevents account takeover. *Addition.* |
| Modification URL | `POST /account/modification?attr=val…` (§3.1.2.1) | `PATCH /api/account` with a JSON body | Section 3 rule; sensitive values belong in the body, not the URL, where they end up in logs and history. |
| Deletion URL | `POST /account/delete` (§3.1.2.2) | `POST /api/account/confirm-password` + `DELETE /api/account` | Section 3 rule; the confirm step matches the SRS's password popup. |
| Settings location | same settings menu as account info (§3.1.2.2) | separate `/api/account/settings` resource | Same page in the UI; split in the API because preferences and identity data have different security rules. |

### 7.3 Authentication

Registration, log-in and email verification (§3.1.1).

#### Sessions & CSRF

- **Session cookie.** After a successful log-in, the server sets a session cookie — `HttpOnly`, `Secure`, `SameSite=Strict` (§4.4, §5.2). The frontend never stores or sends a token itself; same-origin `fetch` sends the cookie automatically.
- **CSRF token.** Every `POST`, `PATCH` and `DELETE` must include the header `X-XSRF-TOKEN`, whose value the frontend reads from the `XSRF-TOKEN` cookie (Spring Security's standard). A request without it is rejected with `403`. `SameSite=Strict` already blocks most cross-site requests; the token is the standard second layer.

  ```js
  // EXAMPLE — one way to send the required headers; the frontend team owns the actual code
  async function apiFetch(url, options = {}) {
    const token = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/)?.[1];
    const isUpload = options.body instanceof FormData;  // the browser sets multipart headers itself (Section 9)
    const response = await fetch(url, {
      ...options,
      headers: {
        ...(!isUpload && { "Content-Type": "application/json" }),
        ...(token && { "X-XSRF-TOKEN": decodeURIComponent(token) }),
        ...options.headers,
      },
    });
    if (response.status === 401) window.location.href = "/login";  // session expired (Section 8)
    return response;
  }
  ```

- **Navigation.** The API only reports success; the frontend decides where to go next (e.g. `/dashboard` after registering, §3.1.1.1 step 6).

#### Verification codes

All email verification uses **codes**, not links — for registration, log-in (OTP) and email changes.

- 6 digits, sent as a **string** (`"048213"`), so leading zeros are kept.
- Codes expire; a new one can be requested with the matching `resend-code` endpoint *(addition beyond the SRS)*.
- **Why codes:** the SRS keeps the user on the registration page and cancels if they leave (§3.1.1.1 step 5). A link opens a new tab — often in a mail app's built-in browser, without the session. Codes also reuse the log-in OTP mechanism.

#### Registration

Registration is **identity-first** (SDD DD-6): the user proves they own the email address before giving the rest of their details, and the account is stored only at the end (§3.1.1.1 steps 5–6). It takes three calls; until the last one, the pending registration is held in the session (SDD 6.5.2).

| Step | Method + URL | Body | Response |
| --- | --- | --- | --- |
| 1. Start | `POST /api/register` | `{"username": "saad", "email": "saad@example.com"}` | `202 Accepted` — both are free; a code is emailed. `409 ALREADY_EXISTS` if either is taken |
| 2. Verify email | `POST /api/register/verify` | `{"code": "048213"}` | `204` — email verified; no account yet |
| 3. Complete | `POST /api/register/complete` | see below | `201 Created` — account stored, user logged in; body is the account (7.2). `409 INVALID_STATE` if the email is not verified yet |
| Cancel | `POST /api/register/cancel` | — | `204` — pending registration discarded; leaving the page has the same effect once the session expires |
| Resend code | `POST /api/register/resend-code` | — | `204` |

Step 3 body:

```json
{
  "nickname": "Saad",
  "password": "My#Pass1",
  "address": { "city": "Riyadh", "street": "King Fahd Rd" },
  "termsAccepted": true,
  "privacyPolicyAccepted": true
}
```

| Field | Step | Rules |
| --- | --- | --- |
| `username` | 1 | 3–20 characters; lowercase `a–z`, `0–9` and `_` only; unique; cannot be changed later *(rules are a gap fill — see deviations)* |
| `email` | 1 | `{username}@{domain}` format; unique (§3.1.1.1) |
| `nickname` | 3 | 3–30 characters; checked for inappropriate words (§3.1.1.1) |
| `password` | 3 | at least 8 characters, with a digit, a lowercase letter, an uppercase letter and a special character; printable ASCII only, no whitespace (§3.1.1.1) |
| `address` | 3 | Saudi Arabia only; `city` and `street` both required (§3.1.1.1) |
| `termsAccepted`, `privacyPolicyAccepted` | 3 | both must be `true` (§3.1.1.1, §2.5.2) |

- **Why identity-first:** no password or address is sent or held before the email is proven, and abandoned sign-ups leave nothing behind (SDD DD-6).
- The frontend validates the same rules for quick feedback, but the server's check is the one that counts (§3.1.1.1 step 4).

#### Log-in

| Step | Method + URL | Body | Response |
| --- | --- | --- | --- |
| 1. Credentials | `POST /api/login` | `{"usernameOrEmail": "saad", "password": "My#Pass1", "rememberMe": false}` | `200` — `{"twoFactorRequired": false}` (logged in) or `{"twoFactorRequired": true}` (OTP emailed, not logged in yet) |
| 2. OTP — only if required | `POST /api/login/verify` | `{"code": "731904"}` | `204` — logged in |
| Resend OTP | `POST /api/login/resend-code` | — | `204` |
| Log out | `POST /api/logout` | — | `204` — session ended |

- **`rememberMe`** (optional, default `false`): the session expires after 15 minutes of inactivity, or after 7 days when `true` (§5.2).
- Two-factor authentication is on by default and can be turned off in settings (`twoFactorEnabled`, 7.2).
- **Field checks:** `usernameOrEmail` and `password` are only checked as required (`400 VALIDATION_FAILED` if missing). The registration format rules are not applied at log-in — see the deviations below.

#### Email change

A `PATCH /api/account` with a new `email` (7.2) sends a code to the **new** address. The change takes effect only after:

`POST /api/account/verify-email` — body `{"code": "..."}` → `204`

#### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Username | listed in the registration use case (§3.2) but missing from the form description (§3.1.1.1); no rules given | `username` field, with the rules above | Log-in and profile URLs (`/users/{username}`) require one. URL-safe characters avoid encoding; lowercase-only prevents `Saad` and `saad` being different users. *Rules are a gap fill.* |
| Registration "name" | "name", 3–30 characters (§3.1.1.1) | `nickname` | The SRS calls the same field "nickname" in §3.1.2.1 and §3.1.2.3. |
| Registration order | all details on one form, then the email check (§3.1.1.1 steps 1–5, Figure 4) | identity-first: username and email → email code → the remaining details | Follows SDD DD-6: nothing sensitive is sent or held before the email is proven. The same data is collected; only the order changes. |
| Log-in field | "username or email" (§3.1.1.2) | `usernameOrEmail` | Same meaning, stated explicitly. |
| Log-in field checks | "the same as registration" (§3.1.1.2 step 1) | only "required" — the registration format rules are not applied | A password that breaks the rules is simply wrong and gets the generic `401 INVALID_CREDENTIALS` (Section 8); a format error would reveal the rules (OWASP) and lock users out if the rules ever change. |
| Consent | one checkbox for both (§3.1.1.1) | `termsAccepted` + `privacyPolicyAccepted` | The SRS's own rule: they must be accepted individually (§2.5.2, PDPL). |
| Email verification method | not specified (§3.1.1.1 step 5) | 6-digit code | Keeps the user on the page, as the SRS flow requires; same mechanism as the OTP. |
| Resending codes | not mentioned | `resend-code` endpoints | Codes expire and emails get lost; without it the user must start over. *Addition.* |
| CSRF token | not mentioned | `X-XSRF-TOKEN` header on state-changing requests | Standard protection against cross-site request forgery, on top of `SameSite=Strict`. *Addition.* |

### 7.4 User profile

`GET /api/users/{username}` — a user's **public** profile (§3.1.2.3). The profile page is public (§4.1), so visitors who are not logged in can view it too.

| Field | Example | Included when |
| --- | --- | --- |
| `username` | `"saad"` | always |
| `nickname` | `"Saad"` | always |
| `email` | `"saad@example.com"` | `showEmail` is on **and** the viewer is logged in |
| `phone` | `"+966501234567"` | `showPhone` is on, the user has a phone, **and** the viewer is logged in |
| `city` | `"Riyadh"` | `showCity` is on |

- **Hidden or missing fields are left out** of the response, not sent as `null`. "Hidden" and "not provided" look the same, so no one can tell whether a user has, for example, a phone number they keep private. The frontend checks with `if (profile.email)`.

  ```json
  { "username": "saad", "nickname": "Saad", "city": "Riyadh" }
  ```

- **Contact fields need a logged-in viewer** *(addition beyond the SRS)*. `email` and `phone` are never sent to visitors who are not logged in, even when the toggle is on. Otherwise every email address (shown by default, §3.1.2.2) could be collected from a public page by bots.
- **No `id`.** The username already identifies the user. Leaving the numeric id out of public responses stops users from being listed by trying `1, 2, 3…`.
- **Unknown username:** `404` (Section 8).

**Owned rentable vehicles** (§3.1.2.3) are shown on the profile page from a second call: `GET /api/users/{username}/vehicles`. It is public like the profile, returns only `RENTABLE` vehicles, and uses the same paged list format as browse and search, so the frontend uses one vehicle card everywhere.

**`/my-profile`** shows the user their own public information "viewable by other users" (§3.1.2.3), so it uses the same endpoint: `GET /api/users/{own username}`, with the username taken from `GET /api/account`. The user sees exactly what others see.

#### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Location shown | "location" (§3.1.2.2) | `city` only | Follows `showCity` (7.2): the street is never public. |
| Owned vehicles | listed on the profile (§3.1.2.3) | still shown on the profile page, from `GET /api/users/{username}/vehicles` | One vehicle list format across the site; the profile response stays small. A separate public endpoint is needed because browsing (`GET /api/vehicles`) requires login (§4.1). |
| Contact fields for visitors who are not logged in | shown whenever the toggle is on (§3.1.2.3) | left out unless the viewer is logged in | Prevents email and phone scraping from a public page. *Addition.* |

### 7.5 Rental request

A renter's request to rent a vehicle, from the first click on "rent" until both parties agree on the terms (§3.1.5.1). The actions are listed in Section 4.

#### Lifecycle

```
             ┌─ deny ─────────────────→ DENIED
PENDING ─────┼─ 7 days, no answer ────→ EXPIRED
   │         └─ cancel ───────────────→ CANCELLED
 accept
   ↓
ACCEPTED ──── owner edits terms → both agreements reset
   │     └─── cancel ─────────────────→ CANCELLED
 both agree
   ↓
AGREED ─────→ a rental is created; the request becomes a read-only record
```

| `status` | Meaning |
| --- | --- |
| `PENDING` | sent by the renter, waiting for the owner (§3.1.5.1 step 3) |
| `ACCEPTED` | owner accepted; terms being settled (step 5) |
| `AGREED` | both parties agreed; the rental exists (steps 8–9) |
| `DENIED` | owner denied it (step 4) |
| `CANCELLED` | either party cancelled (step 6) |
| `EXPIRED` | the owner did not answer within 7 days (step 3) |

#### Sending a request

`POST /api/rental-requests` → `201 Created`, body is the request object.

```json
{ "vehicleId": 42, "startDate": "2026-11-20", "endDate": "2026-11-24", "proposedDailyPrice": 13000 }
```

- **Dates are required** *(addition beyond the SRS)*: the owner needs to know when before accepting or denying. The owner can still change them in the terms.
- **`proposedDailyPrice`** is optional, and allowed only when the vehicle has `priceNegotiable: true` (7.1).

#### Request object

`GET /api/rental-requests/{id}` — visible only to the vehicle's owner and the renter.

```json
{
  "id": 15,
  "vehicle": { "id": 42, "make": "Toyota", "model": "Camry" },
  "owner":  { "id": 7,  "username": "saad",  "nickname": "Saad",  "email": "saad@example.com", "phone": "+966501234567" },
  "renter": { "id": 12, "username": "fahad", "nickname": "Fahad", "email": "fahad@example.com" },
  "status": "ACCEPTED",
  "proposedDailyPrice": 13000,
  "terms": {
    "startDate": "2026-11-20",
    "endDate": "2026-11-24",
    "dailyPrice": 13000,
    "totalCost": 65000,
    "pickupAddress": { "city": "Riyadh", "street": "King Fahd Rd" },
    "maintenanceTerms": "Renter covers fuel; owner covers servicing."
  },
  "ownerAgreed": true,
  "renterAgreed": false,
  "rentalId": null,
  "createdAt": "2026-11-15T10:00:00Z",
  "expiresAt": "2026-11-22T10:00:00Z"
}
```

| Field | Notes |
| --- | --- |
| `vehicle`, `owner`, `renter` | embedded summaries (Section 6); `owner` and `renter` include `nickname` for display |
| `owner` / `renter` `email`, `phone` | included from `ACCEPTED` onward, so the two parties can talk (step 5); left out before that, and if the user has not added them. Shared regardless of the profile toggles, which only control the public profile (7.2). |
| `proposedDailyPrice` | the renter's offer; left out if none was made |
| `terms` | starts from the renter's dates and price (or the listed price). Editable **by the owner only**, while `ACCEPTED`; the renter sees them read-only (step 5). |
| `terms.dailyPrice` | when the vehicle's price is fixed (`priceNegotiable: false`), locked to the listed price |
| `terms.totalCost` | read-only, calculated by the server: `dailyPrice × days` |
| `terms.maintenanceTerms` | free text — "whether the renter is to maintain the vehicle and others" (step 5) does not fit a yes/no field |
| `ownerAgreed`, `renterAgreed` | read-only; set by the `agree` action, both reset when the terms change (step 7) |
| `rentalId` | the created rental, once `AGREED`; otherwise `null` |
| `expiresAt` | `createdAt` + 7 days; applies only while `PENDING` |

- **Day count:** both dates are included. The renter has the vehicle from the start of `startDate` until the end of `endDate`, so 20 → 24 November is **5 days**.
- **Who cancelled** is not recorded or shown (step 6: "canceled, but not by whom").

#### Steps

| Step | Who | Method + URL | Body |
| --- | --- | --- | --- |
| Send request | renter | `POST /api/rental-requests` | see above |
| Accept / deny | owner | `POST /api/rental-requests/{id}/accept` · `/deny` | — |
| Edit terms | owner | `PATCH /api/rental-requests/{id}` | `{"terms": { …changed fields… }}` |
| Agree to terms | each party | `POST /api/rental-requests/{id}/agree` | — |
| Cancel | either party | `POST /api/rental-requests/{id}/cancel` | — |

#### Listing

`GET /api/rental-requests` returns only the requests the logged-in user is part of.

- `?role=OWNER` — requests received · `?role=RENTER` — requests sent
- `?status=PENDING` — by status

Query values use the same UPPER_SNAKE spelling as the JSON.

#### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Requested dates | the owner fills in the duration after accepting (§3.1.5.1 step 5) | the renter sends `startDate` and `endDate`; the owner can change them | The owner cannot sensibly accept or deny without knowing when. *Addition.* |
| Expiry | an unanswered request is "marked as denied" (step 3) | `EXPIRED` status | "Denied" tells the renter the owner refused, when the owner never answered. |
| Proposed price | none | `proposedDailyPrice` | Follows the 7.1 pricing addition. *Pending team review.* |
| Terms consent | "accept" (step 7) | `agree` action; `ownerAgreed` / `renterAgreed` | Set in Section 4 — keeps it separate from the owner's `accept`. |

### 7.6 Rental

An agreed rental. It is created **automatically** when both parties agree to a rental request (§3.1.5.1 step 8), and it feeds the renter's vehicle page (§3.1.5.2) and the dashboard (§3.1.4.5).

#### Endpoints — read-only

| Action | Method + URL |
| --- | --- |
| List my rentals | `GET /api/rentals` — `?role=RENTER` (vehicles I rent) · `?role=OWNER` (my vehicles rented out) · `?status=ACTIVE` |
| View one | `GET /api/rentals/{id}` — owner and renter only |

There is **no `POST`, `PATCH` or `DELETE`**. A rental is a record of an agreement, so neither party can change it alone:

- it is created only by the `agree` action (7.5);
- it changes only through return requests (7.7) — an extension moves the end date; a return ends the rental.

#### Rental object

```json
{
  "id": 30,
  "rentalRequestId": 15,
  "vehicle": { "id": 42, "make": "Toyota", "model": "Camry", "imageUrl": "/images/vehicles/7f3a9c2e.jpg" },
  "owner":  { "id": 7,  "username": "saad",  "nickname": "Saad",  "email": "saad@example.com", "phone": "+966501234567" },
  "renter": { "id": 12, "username": "fahad", "nickname": "Fahad", "email": "fahad@example.com" },
  "status": "ACTIVE",
  "terms": {
    "startDate": "2026-11-20",
    "endDate": "2026-11-24",
    "dailyPrice": 13000,
    "totalCost": 65000,
    "pickupAddress": { "city": "Riyadh", "street": "King Fahd Rd" },
    "maintenanceTerms": "Renter covers fuel; owner covers servicing."
  },
  "returnDueAt": "2026-11-24T21:00:00Z",
  "createdAt": "2026-11-18T16:20:00Z",
  "returnedAt": null
}
```

| Field | Notes |
| --- | --- |
| `status` | `ACTIVE` / `RETURNED` |
| `terms` | the same object as in 7.5, read-only; changes only when a return request ends as `RETURNED` or `EXTENDED` (7.7) |
| `vehicle.imageUrl` | the vehicle's first image — the dashboard shows "the first image uploaded", brand and model (§3.1.4.5) |
| `owner`, `renter` | include `nickname` — the dashboard shows "the name of the owner" (§3.1.4.5) — and contact details, which the parties need to arrange the return; contact fields are left out if not added |
| `returnDueAt` | the end of `endDate` in Saudi time, as a UTC timestamp — the frontend counts down to it for "remaining time till return" (§3.1.4.5) |
| `createdAt` | when both parties agreed — "the day it was rented" (§3.1.5.2) |
| `returnedAt` | when the return was confirmed (7.7); `null` while `ACTIVE` |

- **Overdue is not a status.** An overdue rental is one that is `ACTIVE` with `returnDueAt` in the past; the frontend can show it from those two fields. Storing it would need a background job to keep it up to date. The SRS's one-week "not returned" rule belongs to the return request (7.7).

#### Dashboard data

The data each part of the dashboard (§3.1.4.5) can come from — the layout itself is the frontend's:

| Dashboard section | Source |
| --- | --- |
| Vehicles I rent | `GET /api/rentals?role=RENTER&status=ACTIVE` |
| My vehicles — rented / not rentable / not rented | `GET /api/account/vehicles`, grouped by `status`; rented ones are matched with `GET /api/rentals?role=OWNER&status=ACTIVE` for the renter and remaining time |

`GET /api/account/vehicles` returns the logged-in user's vehicles in **every** status, with owner-only fields (7.1). It is separate from `GET /api/users/{username}/vehicles`, which stays public and `RENTABLE`-only so that `/my-profile` shows exactly what others see (7.4).

#### SRS notes

No deviations. The fields come from §3.1.5.2 and §3.1.4.5; `returnDueAt` and `/api/account/vehicles` are additions that serve those SRS pages.

### 7.7 Return request

A request to end or extend an `ACTIVE` rental (§3.1.5.3). The renter starts it; both parties confirm it; it then updates the rental (7.6).

#### Types

| `type` | When | Renter sends | Owner sets | `newTotalCost` (server) |
| --- | --- | --- | --- | --- |
| `ON_TIME` | returned on `endDate` | — | `pickupAddress` (optional) | `totalCost` — unchanged |
| `EARLY` | returned before `endDate` | `returnDate` | `earlyReturnFee` (≥ 0), `pickupAddress` (optional) | `dailyPrice × days used + earlyReturnFee` |
| `LATE` | returned after `endDate`, **without** an agreed extension | — (`returnDate` is the day of the return) | `lateReturnFee` (≥ 0), `pickupAddress` (optional) | `totalCost + lateReturnFee` |
| `EXTENSION` | the renter asks to keep the vehicle longer, **and the owner agrees** | `returnDate` (the new end date) | `extraCost` (for the extra days only), `pickupAddress` (optional) | `totalCost + extraCost` |

- **Extension vs. late return.** If the renter tells the owner in advance and the owner agrees, it is an `EXTENSION`: the rental's end date moves to `returnDate`. If the renter keeps the vehicle past `endDate` without that agreement, the return is `LATE`: the server counts `daysLate` from the actual return date, and the owner sets a `lateReturnFee` for the inconvenience. The length of a late return is only known once the vehicle is back, so it is calculated, never entered.
- **Costs are set by the owner and confirmed by the renter** — `earlyReturnFee`, `lateReturnFee` and `extraCost` alike, even when the vehicle's price is fixed. The fixed price applies to the original rental only.
- **Days used** (early return) counts both the start date and `returnDate`, as in 7.5. The SRS formula `(agreed cost / agreed duration) × days used + fee` equals `dailyPrice × days used + fee`, because `totalCost = dailyPrice × days` — so the server never divides, and halalas are never rounded.
- **"Delay" is not "late".** The `delay` action postpones *confirming* a request (e.g. the parties have not met yet); `LATE` means the vehicle came back after its end date.

#### Starting a request

`POST /api/return-requests` → `201 Created`, body is the return request object.

```json
{ "rentalId": 30, "type": "EARLY", "returnDate": "2026-11-22" }
```

- Only the renter can start one, and only for an `ACTIVE` rental (§3.1.5.3 step 1).
- The server checks `type` against the dates: `EARLY` needs a `returnDate` before `endDate`, `EXTENSION` one after it, `ON_TIME` is allowed only on `endDate`, and `LATE` only after it.
- **One open request per rental** *(addition beyond the SRS)*: a new request is rejected while another is `PENDING` or `DELAYED`, so an early return and an extension can never both be confirmed.

#### Return request object

`GET /api/return-requests/{id}` — visible only to the rental's owner and renter.

```json
{
  "id": 8,
  "rentalId": 30,
  "vehicle": { "id": 42, "make": "Toyota", "model": "Camry" },
  "owner":  { "id": 7,  "username": "saad",  "nickname": "Saad",  "email": "saad@example.com", "phone": "+966501234567" },
  "renter": { "id": 12, "username": "fahad", "nickname": "Fahad", "email": "fahad@example.com" },
  "type": "EARLY",
  "status": "PENDING",
  "returnDate": "2026-11-22",
  "earlyReturnFee": 5000,
  "newTotalCost": 44000,
  "pickupAddress": { "city": "Riyadh", "street": "King Fahd Rd" },
  "ownerConfirmed": false,
  "renterConfirmed": true,
  "createdAt": "2026-11-21T09:00:00Z",
  "delayedAt": null
}
```

Example: 20 → 22 November is 3 days used × 13,000 + 5,000 fee = 44,000 halalas (440 SAR).

| Field | Notes |
| --- | --- |
| `vehicle`, `owner`, `renter` | embedded summaries, with contact details — the SRS shows each party the other's communication methods (§3.1.5.3 step 2) |
| `returnDate` | the agreed return date (`ON_TIME`: the rental's `endDate`; `LATE`: the actual day of the return) |
| `daysLate` | `LATE` only; read-only, calculated by the server |
| `earlyReturnFee` · `lateReturnFee` · `extraCost` | only the one that matches the `type` is included; set by the owner |
| `newTotalCost` | read-only, calculated by the server (see the types table) |
| `pickupAddress` | optional; where the owner collects the vehicle (§3.1.5.3 step 2) |
| `ownerConfirmed`, `renterConfirmed` | read-only; set by `confirm`. **Both reset when the owner edits the request**, so neither party can confirm one set of numbers and end up with another (same rule as 7.5). |
| `delayedAt` | when `delay` was used; `null` if it has not been delayed |

Fields that do not apply to the request's `type` are left out (Section 6).

#### Lifecycle

```
PENDING ── both confirm ─────────────→ RETURNED  (ON_TIME / EARLY / LATE)
   │                                   EXTENDED  (EXTENSION)
   │ delay (either party)
   ↓
DELAYED ── both confirm ─────────────→ RETURNED / EXTENDED
   │ 7 days pass
   ↓
NOT_RETURNED ── owner mark-returned ─→ RETURNED

PENDING or DELAYED ── cancel (either party) ──→ CANCELLED
```

| `status` | Meaning |
| --- | --- |
| `PENDING` | waiting for both confirmations |
| `DELAYED` | a party postponed confirming (§3.1.5.3 step 3) |
| `NOT_RETURNED` | 7 days after a delay with no confirmation; the owner is informed (step 3) |
| `RETURNED` | the vehicle is back (step 4) |
| `EXTENDED` | the extension is in effect |
| `CANCELLED` | withdrawn; the rental is unchanged |

#### Steps

| Step | Who | Method + URL | Body |
| --- | --- | --- | --- |
| Start | renter | `POST /api/return-requests` | see above |
| Set fee / cost / pickup address | owner | `PATCH /api/return-requests/{id}` | the changed fields |
| Confirm | each party | `POST /api/return-requests/{id}/confirm` | — |
| Delay | either party | `POST /api/return-requests/{id}/delay` | — |
| Cancel | either party | `POST /api/return-requests/{id}/cancel` | — |
| Mark returned | owner, only when `NOT_RETURNED` | `POST /api/return-requests/{id}/mark-returned` | — |

#### Effect on the rental

| Result | Rental (7.6) | Vehicle (7.1) |
| --- | --- | --- |
| `RETURNED` | `status` → `RETURNED`, `returnedAt` set; `terms.endDate` → `returnDate` and `terms.totalCost` → `newTotalCost` | `NOT_RENTABLE`, or `RENTABLE` if the owner's `rentableAfterReturn` is on (7.2, §3.1.5.3) |
| `EXTENDED` | stays `ACTIVE`; `terms.endDate`, `terms.totalCost` and `returnDueAt` move to the new values | stays `RENTED` |
| `CANCELLED` | unchanged | unchanged |

#### Listing

`GET /api/return-requests` returns only the requests the logged-in user is part of — `?role=OWNER` · `?role=RENTER` · `?status=PENDING`, as in 7.5.

#### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Late return | not covered — only agreed extensions (§3.1.5.3) | `LATE` type with `daysLate` and `lateReturnFee` | A renter who keeps the vehicle without agreement must not be treated like an agreed extension. *Addition.* |
| Extension length | "extend duration" (§3.1.5.3 step 2) | `returnDate` — the new end date | One unambiguous date; "extend by 3 days" leaves open from when. Same rule as 7.5: the renter gives dates, the server counts days. |
| Early-return formula | `(agreed cost / agreed duration) × duration spent + fee` | `dailyPrice × days used + earlyReturnFee` | Same result, without division — no rounding of halalas. |
| Final status | "set the return request to returned" (step 4) | `RETURNED` for returns, `EXTENDED` for extensions | An extension does not return the vehicle; the status says what actually happened. |
| Delay | both parties have the button (step 2) | either party (Section 4 corrected) | Follows the SRS. |
| Cancel | none | `cancel` action, either party | Otherwise an unwanted extension can only be delayed until it becomes `NOT_RETURNED`. *Addition.* |
| Open requests | not stated | one per rental at a time | Prevents conflicting returns. *Addition.* |

## 8. Errors & status codes

### Error format

API errors follow **RFC 9457 — Problem Details for HTTP APIs**, the IETF standard, supported natively by Spring Boot (`ProblemDetail`). Every error is sent with `Content-Type: application/problem+json`:

```json
{
  "status": 400,
  "title": "Validation failed",
  "detail": "Some fields are invalid.",
  "instance": "/api/register/complete",
  "code": "VALIDATION_FAILED",
  "errors": [
    { "field": "password", "code": "TOO_WEAK", "message": "Password must contain a digit, a lowercase letter, an uppercase letter and a special character." },
    { "field": "address.city", "code": "REQUIRED", "message": "City is required." }
  ]
}
```

| Field | Source | Meaning |
| --- | --- | --- |
| `status` | RFC 9457 | the HTTP status code |
| `title` | RFC 9457 | short summary of the error type |
| `detail` | RFC 9457 | explanation of this occurrence |
| `instance` | RFC 9457 | the request path |
| `code` | GoRent extension | stable, machine-readable code (UPPER_SNAKE_CASE). **Frontend logic checks this field, never the text.** |
| `errors` | GoRent extension | field-level problems; included only for field errors |

- **`errors[].field`** is a dot path matching the request body (`address.city`, `terms.dailyPrice`), so the frontend can mark exactly that input as invalid (§3.1.1.1 step 4).
- **Messages** (`detail`, `errors[].message`) are written in plain English for users and can be displayed as they are. The frontend may show its own wording instead, keyed on `code`.
- **`type`** (an RFC 9457 field) is left at its default, `about:blank`; `code` carries the error's meaning, because a string is simpler to check in JavaScript than a URI.
- **No internal details** — stack traces, SQL, class names — are ever sent (OWASP). Every `500` has the same generic message.

### Error codes

| Status | `code` | When |
| --- | --- | --- |
| `400` | `MALFORMED_REQUEST` | the body is not valid JSON, or has wrong value types |
| `400` | `VALIDATION_FAILED` | field rules broken — details in `errors` |
| `401` | `NOT_AUTHENTICATED` | not logged in, or the session expired (15 minutes of inactivity, §5.2) |
| `401` | `INVALID_CREDENTIALS` | log-in failed — the same response whether the username or the password was wrong; also a wrong password on `POST /api/account/confirm-password` (7.2) |
| `403` | `FORBIDDEN` | logged in, but not allowed (e.g. a renter editing the terms) |
| `403` | `CSRF_TOKEN_INVALID` | `X-XSRF-TOKEN` header missing or wrong (7.3) |
| `403` | `PASSWORD_CONFIRMATION_REQUIRED` | `DELETE /api/account` without a recent `confirm-password` (7.2) |
| `404` | `NOT_FOUND` | does not exist, **or** is private to other users |
| `405` | `METHOD_NOT_ALLOWED` | the URL exists but not with this HTTP method (e.g. `GET /api/login`); the `Allow` header lists the accepted methods |
| `409` | `ALREADY_EXISTS` | username or email already taken — `errors` names the field |
| `409` | `INVALID_STATE` | the action does not fit the current status (e.g. `accept` on a `DENIED` request) |
| `409` | `RETURN_REQUEST_OPEN` | the rental already has an open return request (7.7) |
| `409` | `VEHICLE_NOT_RENTABLE` | a rental request for a vehicle that is not `RENTABLE` |
| `409` | `IMAGE_LIMIT_REACHED` | adding an image to a vehicle that already has 5 (Section 9) |
| `409` | `IMAGE_REQUIRED` | removing a vehicle's last image (Section 9) |
| `413` | `IMAGE_TOO_LARGE` | an image over 5 MB, or an upload request over 25 MB (Section 9) |
| `415` | `UNSUPPORTED_IMAGE_TYPE` | a file that is not JPEG, PNG or WebP (Section 9) |
| `415` | `UNSUPPORTED_MEDIA_TYPE` | the request body's `Content-Type` is not accepted (e.g. not `application/json`) |
| `429` | `TOO_MANY_ATTEMPTS` | rate limit or lockout — 15 minutes after 5 failed log-ins (§5.2); the `Retry-After` header gives the wait in seconds |
| `500` | `INTERNAL_ERROR` | unexpected server error |

Field-level codes (`errors[].code`): `REQUIRED` · `INVALID_FORMAT` · `TOO_SHORT` · `TOO_LONG` · `TOO_WEAK` · `OUT_OF_RANGE` · `NOT_ALLOWED` · `TAKEN` · `CODE_INVALID` · `CODE_EXPIRED`.

When a vehicle is created with too few or too many images, the error is `VALIDATION_FAILED` with `field: "images"` and `REQUIRED` or `OUT_OF_RANGE`.

### Security rules

- **No account discovery.** `INVALID_CREDENTIALS` is identical for a wrong username and a wrong password, and `TOO_MANY_ATTEMPTS` is identical for an IP lockout and an account lockout, so an attacker cannot find out which accounts exist (OWASP).
- **`404`, not `403`, for other users' private resources.** Asking for someone else's rental request gets `404`: a `403` would confirm that the id exists. `403` is used only for resources the user can see but cannot act on.
- **Validation uses `400`** — Spring's default — rather than `422`; `code` already tells a malformed request from an invalid one.

### Success codes

| Status | When |
| --- | --- |
| `200 OK` | a read or an update; the body is the resource |
| `201 Created` | a resource was created; the body is the new resource and the `Location` header its URL |
| `202 Accepted` | the step succeeded but the process is not finished (`POST /api/register`, 7.3) |
| `204 No Content` | the action succeeded and there is nothing to return |

### Pages vs. API

| Situation | HTML page request | API request |
| --- | --- | --- |
| Session missing or expired | `302` redirect to `/login` (§3.1.2.1 step 4) | `401` with `NOT_AUTHENTICATED` — **never a redirect** |
| Any other error | an HTML error page | a Problem Details JSON body |

- **Why the API never redirects:** `fetch` follows redirects silently, so the JavaScript would receive the log-in page's HTML with a `200` and treat it as a broken success.
- **Frontend:** on a `401`, send the browser to `/login`. Handling it in one shared place (like the `apiFetch` example in 7.3) covers every screen.
- Spring chooses HTML or JSON automatically from the request. The design of the HTML error pages is the frontend team's.

### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Invalid session (API calls) | "a re-direction command will be sent to the browser for the account log-in page" (§3.1.2.1 step 4) | `401` JSON; the frontend redirects | `fetch` silently follows redirects, so the JavaScript could not tell it happened. Page requests still redirect, as the SRS says. |
| Error format | "an invalid data error message" (§3.1.2.1 step 4) — format not defined | RFC 9457 Problem Details | The SRS leaves the format open; this is the industry standard. |

## 9. Image upload

A vehicle has **1 to 5 images** (§3.1.3.2). One is required when the vehicle is added (§3.1.3.1 step 1), and the owner can add and change images later (§3.1.3.3).

### Adding a vehicle with its images

`POST /api/vehicles` is a single `multipart/form-data` request with two kinds of parts:

| Part | Content |
| --- | --- |
| `vehicle` | the vehicle's fields (7.1) as JSON, with type `application/json` |
| `images` | 1 to 5 image files, one part each, in display order |

```js
// EXAMPLE — building the request with FormData
const form = new FormData();
form.append("vehicle", new Blob([JSON.stringify(vehicle)], { type: "application/json" }));
for (const file of fileInput.files) form.append("images", file);
await apiFetch("/api/vehicles", { method: "POST", body: form });
```

The response is `201 Created` with the new vehicle (status `NOT_RENTABLE`, 7.1).

**Why one request:** the SRS requires at least one image. Creating the vehicle first and uploading afterwards would leave a vehicle with no image — briefly, or for good if the upload fails. In one request, the vehicle and its images are stored together or not at all.

### Changing images later

| Action | Method + URL | Body | Response |
| --- | --- | --- | --- |
| Add an image | `POST /api/vehicles/{id}/images` | multipart, one `image` part | `201` — the image object |
| Replace an image | `PUT /api/vehicles/{id}/images/{imageId}` | multipart, one `image` part | `200` — the image object, same position |
| Remove an image | `DELETE /api/vehicles/{id}/images/{imageId}` | — | `204` |

- Only the vehicle's owner can change its images, and only while the vehicle is not `RENTED` (7.1).
- **Order is upload order; the first image is the cover** — the one the dashboard shows (§3.1.4.5). New images are added at the end. Replacing keeps the position, so the owner can change the cover. Removing the cover makes the next image the cover.
- Adding a sixth image or removing the last one is rejected (`IMAGE_LIMIT_REACHED`, `IMAGE_REQUIRED` — Section 8).
- The image object is `{"id": 1, "url": "/images/vehicles/7f3a9c2e.jpg"}`.

### Limits

| Rule | Value |
| --- | --- |
| File types | JPEG, PNG, WebP |
| Size per image | up to 5 MB |
| Size per request | up to 25 MB (5 images × 5 MB) |
| Images per vehicle | 1 to 5 |

Spring's defaults (1 MB per file, 10 MB per request) are too small for phone photos, so the server sets these limits in `application.properties`.

### Security & privacy

**Interface rules (this contract):**

- **Image URLs are opaque.** The frontend uses each `url` exactly as received and never builds one, so the storage location can change without breaking the frontend.
- **The uploaded file name never appears in the image URL**, which rules out path tricks such as `../`.
- A file whose content is not an accepted image type gets `415 UNSUPPORTED_IMAGE_TYPE` (Section 8).

**Proposals for the processing and storage owners** (see [Scope](#scope)):

- **Check the type from the file's content** (#51), not from its name or the `Content-Type` the browser sent, so a renamed `.html` or script file is rejected (OWASP file-upload guidance).
- **Remove location metadata** (#51) *(addition beyond the SRS)*. Phone photos usually carry EXIF data, including the GPS location where the photo was taken — often the owner's home.
- **Store files under server-generated names** (#50).

### SRS deviations

| Item | SRS | Ours | Why changed |
| --- | --- | --- | --- |
| Cover image | "the first image uploaded" (§3.1.4.5) | the first image in display order; replacing an image keeps its position | Same result for new vehicles, and the owner can still change the cover later. |
| Image metadata | not mentioned | proposed: removed by the server (#51) | Photos can reveal the owner's home location. *Addition.* |

## Appendix: Endpoint index

Every API endpoint in this contract, in one place. "Login" means the endpoint needs a logged-in user; "Public" endpoints also work for visitors who are not logged in.

### Authentication (7.3)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `POST /api/register` | Public | start registration with username and email; emails a code |
| `POST /api/register/verify` | Public | verify the email code |
| `POST /api/register/complete` | Public | give the remaining details; creates the account and logs in |
| `POST /api/register/cancel` | Public | discard the pending registration |
| `POST /api/register/resend-code` | Public | send a new registration code |
| `POST /api/login` | Public | log in with username or email and password |
| `POST /api/login/verify` | Public | verify the log-in OTP |
| `POST /api/login/resend-code` | Public | send a new OTP |
| `POST /api/logout` | Login | end the session |

### Account (7.2, 7.6)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `GET /api/account` | Login | view own account |
| `PATCH /api/account` | Login | edit own account |
| `DELETE /api/account` | Login | delete own account (after `confirm-password`) |
| `POST /api/account/confirm-password` | Login | re-enter the password before deletion |
| `POST /api/account/verify-email` | Login | verify a changed email address |
| `GET /api/account/data-export` | Login | download own data |
| `GET /api/account/settings` | Login | view own settings |
| `PATCH /api/account/settings` | Login | edit own settings |
| `GET /api/account/vehicles` | Login | own vehicles in every status (dashboard) |

### Users (7.4)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `GET /api/users/{username}` | Public | a user's public profile |
| `GET /api/users/{username}/vehicles` | Public | that user's rentable vehicles |

### Vehicles & categories (7.1, 9)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `GET /api/vehicles` | Login | browse and search rentable vehicles (`q`, `category`, `city`) |
| `GET /api/vehicles/{id}` | Public | view a vehicle |
| `POST /api/vehicles` | Login | add a vehicle with its images |
| `PATCH /api/vehicles/{id}` | Login (owner) | edit a vehicle, including its status |
| `DELETE /api/vehicles/{id}` | Login (owner) | delete a vehicle |
| `POST /api/vehicles/{id}/images` | Login (owner) | add an image |
| `PUT /api/vehicles/{id}/images/{imageId}` | Login (owner) | replace an image |
| `DELETE /api/vehicles/{id}/images/{imageId}` | Login (owner) | remove an image |
| `GET /api/categories` | Public | list vehicle categories |

### Rental requests (7.5)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `GET /api/rental-requests` | Login | own requests (`role`, `status`) |
| `GET /api/rental-requests/{id}` | Login (party) | view a request |
| `POST /api/rental-requests` | Login | send a request |
| `PATCH /api/rental-requests/{id}` | Login (owner) | edit the terms |
| `POST /api/rental-requests/{id}/accept` | Login (owner) | accept the request |
| `POST /api/rental-requests/{id}/deny` | Login (owner) | deny the request |
| `POST /api/rental-requests/{id}/agree` | Login (party) | agree to the terms |
| `POST /api/rental-requests/{id}/cancel` | Login (party) | cancel the request |

### Rentals (7.6)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `GET /api/rentals` | Login | own rentals (`role`, `status`) |
| `GET /api/rentals/{id}` | Login (party) | view a rental |

### Return requests (7.7)

| Method + URL | Access | Purpose |
| --- | --- | --- |
| `GET /api/return-requests` | Login | own return requests (`role`, `status`) |
| `GET /api/return-requests/{id}` | Login (party) | view a return request |
| `POST /api/return-requests` | Login (renter) | start a return or extension |
| `PATCH /api/return-requests/{id}` | Login (owner) | set the fee, cost or pick-up address |
| `POST /api/return-requests/{id}/confirm` | Login (party) | confirm |
| `POST /api/return-requests/{id}/delay` | Login (party) | postpone confirming |
| `POST /api/return-requests/{id}/cancel` | Login (party) | withdraw the request |
| `POST /api/return-requests/{id}/mark-returned` | Login (owner) | set the vehicle as returned after `NOT_RETURNED` |

"Party" means the vehicle's owner or the renter of that request or rental.
