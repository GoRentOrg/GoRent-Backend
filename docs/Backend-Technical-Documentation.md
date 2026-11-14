# GoRent Backend — Technical Documentation

*As of 2026-11-09 · Author: Hassan Al-Habbas*

> Technical reference for the GoRent backend server: what it does, how it is
> built, and how to run it.

## About this document

This document describes the current GoRent backend — a Spring Boot server that
serves HTML pages and a REST API, with **no database**. It is written for the
project team and for anyone learning the codebase. The URLs, JSON and errors the
server exposes are defined in the [API contract](api-contract.md); this document
describes how the server implements them.

| Attribute | Detail |
| --- | --- |
| Purpose | Reference for the runnable GoRent server |
| Audience | Project team and developers new to Spring Boot |
| Scope | Server only — page controllers and REST controllers |
| Status | Registration, log-in and public page controllers in place, with request validation and the contract's error format; REST endpoints return **sample** responses until the service layer exists; no database |
| Earlier design | The domain model / services / persistence are saved on the `domain-skeleton` branch |

## Contents

1. [Overview](#1-overview)
2. [How the server works](#2-how-the-server-works)
3. [The two controller types](#3-the-two-controller-types)
4. [Web pages](#4-web-pages)
5. [REST API](#5-rest-api)
6. [Errors](#6-errors)
7. [Project layout](#7-project-layout)
8. [Running the server](#8-running-the-server)
9. [Glossary](#9-glossary)

---

## 1. Overview

The GoRent backend is a Spring Boot web server. It does two things:

1. **Serves web pages** — it sends rendered HTML to the browser.
2. **Answers REST requests** — the browser sends JSON over HTTP and the server
   returns JSON.

This stage covers the **controllers only** — the layer between the frontend and the
server (task #52). There is deliberately no business logic, service layer or
database yet; those belong to other tasks. Until the service layer exists, each REST
endpoint returns a fixed **sample** response in the shape the API contract defines,
so the frontend can be built against it now.

## 2. How the server works

Everything happens over HTTP. A browser makes a request to a URL; Spring routes
that request to a **controller** method; the method returns something; Spring
turns it into an HTTP response.

```text
   Browser ──HTTP request──▶  Spring  ──▶  Controller method
                                                  │
   Browser ◀──HTTP response──  Spring  ◀──────────┘
                                 (HTML page, or JSON data)
```

The only difference between serving a page and answering an API call is **what
the controller returns** — an HTML view, or data. That distinction is the next
section.

## 3. The two controller types

| Type | Package | Annotation | A method returns… | Example |
| --- | --- | --- | --- | --- |
| **Page controller** | `web` | `@Controller` | a *view name* → Spring renders the matching Thymeleaf template to HTML | `Home_Page_Controller` → `/` |
| **REST controller** | `api` | `@RestController` | a *value* → Spring serializes it straight to the response as JSON | `Login_REST_Controller` → `/api/login` |

**Page controllers** power what a person sees. `return "home";` tells Spring to
render `templates/home.html` and send that HTML to the browser.

**REST controllers** power data exchange. `@RestController` makes every return
value the response body (JSON). `@RequestBody` turns an incoming JSON body into a
Java object so the method can read what the client sent.

Both are just Spring MVC; the annotation is what decides page-vs-data.

## 4. Web pages

Page controllers return a view name; the matching HTML template under
`src/main/resources/templates/` is **provided by the frontend team**. Until a
template exists, its URL returns an error page — expected, and the rest of the
server is unaffected. `home.html` is a plain placeholder for the frontend to replace.

| Page controller | URL | View (template) | Access |
| --- | --- | --- | --- |
| `Home_Page_Controller` | `/` | `home` | public |
| `PoliciesAndTerms_Page_Controller` | `/terms-of-service` | `terms-of-service` | public |
| `PoliciesAndTerms_Page_Controller` | `/privacy-policy` | `privacy-policy` | public |
| `Register_Page_Controller` | `/register` | `register` | public |
| `Login_Page_Controller` | `/login` | `login` | public |

The registration and log-in pages only display their forms; the page's JavaScript
calls the REST API below to do the actual work.

## 5. REST API

All endpoints take and return JSON. Request and response shapes are defined in the
[API contract](api-contract.md), §7.3.

| Method | Path | Controller | What it does | Sample response |
| --- | --- | --- | --- | --- |
| POST | `/api/register` | `Register_REST_Controller` | Start registration with username and email; a code is emailed | `202` |
| POST | `/api/register/verify` | `Register_REST_Controller` | Verify the email code (no account yet) | `204` |
| POST | `/api/register/complete` | `Register_REST_Controller` | Send the remaining details; creates the account | `201` + sample account |
| POST | `/api/register/cancel` | `Register_REST_Controller` | Discard the pending registration | `204` |
| POST | `/api/register/resend-code` | `Register_REST_Controller` | Send a new registration code | `204` |
| POST | `/api/login` | `Login_REST_Controller` | Check credentials | `200` `{"twoFactorRequired": true}` |
| POST | `/api/login/verify` | `OTP_REST_Controller` | Verify the log-in OTP (two-factor) | `204` |
| POST | `/api/login/resend-code` | `OTP_REST_Controller` | Send a new OTP | `204` |

### DTOs

A **DTO** (Data Transfer Object) is a class that describes the JSON a client sends or
receives. Spring converts the request's JSON into the DTO automatically
(`@RequestBody`), and the DTO back into JSON for responses. DTOs sit only between the
controllers and the client; services may take a DTO or just the data inside it.

- **Package:** `com.gorent.gorent.dto`.
- **Naming:** `…Request` for what the client sends, `…Response` for what the server
  returns, `…Dto` for nested objects used in both.
- **Java `record`s** — one line per DTO, immutable, read and written by Jackson 3 directly.
- **Wrapper types** (`Boolean`, `Integer`) for request fields, so a missing value arrives as
  `null` and can be reported as required, instead of silently becoming `false` or `0`.
  Response fields use plain types (`boolean`), since the server always fills them in.
- Field names match the [API contract](api-contract.md) exactly.

| DTO | Used by | Contract |
| --- | --- | --- |
| `RegisterRequest` | `POST /api/register` (request body: username, email) | §7.3 Registration, step 1 |
| `RegisterCompleteRequest` | `POST /api/register/complete` (request body: nickname, password, address, consents) | §7.3 Registration, step 3 |
| `AddressDto` | `address` inside `RegisterCompleteRequest` and `AccountResponse` | §7.2 |
| `AccountResponse` | `POST /api/register/complete` (response body; later also `GET`/`PATCH /api/account`) | §7.2 Account |
| `LoginRequest` | `POST /api/login` (request body) | §7.3 Log-in |
| `LoginResponse` | `POST /api/login` (response body) | §7.3 Log-in |
| `VerifyCodeRequest` | `POST /api/register/verify`, `POST /api/login/verify` (later also `POST /api/account/verify-email`) | §7.3 Verification codes |

### Validation

Request DTOs carry the contract's field rules as annotations (contract §7.3), and each
controller marks its request body `@Valid`, so Spring checks every request before the
controller runs. A broken rule returns `400 VALIDATION_FAILED` with the field errors
(see [Errors](#6-errors)). Each annotation has a plain-English `message` the frontend can show.

| DTO | Rules |
| --- | --- |
| `RegisterRequest` | `username` required, 3–20, `a–z 0–9 _` · `email` required, email format |
| `RegisterCompleteRequest` | `nickname` required, 3–30 · `password` required, 8+, `@StrongPassword` · `address` required · `termsAccepted`, `privacyPolicyAccepted` required and `true` |
| `AddressDto` | `city`, `street` required |
| `VerifyCodeRequest` | `code` required, exactly 6 digits |
| `LoginRequest` | `usernameOrEmail`, `password` required — the registration format rules are **not** applied at log-in (contract §7.3 deviations) |

- **`@StrongPassword`** (in `dto`) bundles the password strength rule — a digit, a lowercase
  letter, an uppercase letter and a special character, printable ASCII only — so it is
  reported as `TOO_WEAK`, separately from `TOO_SHORT`.
- **Not checked here** (they need server logic or the database — task #51): the nickname's
  inappropriate-words check, "Saudi Arabia only", a username or email already taken, and
  whether a code is correct or expired.
- The library is `spring-boot-starter-validation` in `pom.xml`, with no `<version>` so Spring
  Boot's parent (4.1.2) manages it.

**Conventions in the controller code**

- **`NEEDS SERVICE`** — marks where the service layer must be connected: at the top
  of the class when every endpoint needs it, otherwise on each method that does.
  All three REST controllers need it for every endpoint.
- **`SAMPLE`** — marks a fixed response that stands in until the service exists.
- Every request and response body uses a DTO (see [DTOs](#dtos)); new endpoints follow the
  same pattern.
- `POST /api/logout` is planned in `Login_REST_Controller` once sessions exist
  (team leader's security work).

## 6. Errors

Errors are handled by **`ApiExceptionHandler`** (`api` package), following contract §8.

**API requests** (`/api/...`) get **RFC 9457 Problem Details** (`application/problem+json`)
plus the contract's `code` field — and, for validation errors, an `errors` list:

```json
{ "status": 400, "title": "Validation failed", "detail": "Some fields are invalid.",
  "instance": "/api/register/complete", "code": "VALIDATION_FAILED",
  "errors": [ { "field": "username", "code": "REQUIRED", "message": "Username is required." } ] }
```

| Situation | Status | `code` |
| --- | --- | --- |
| A field rule is broken | 400 | `VALIDATION_FAILED` + `errors` |
| Body is not valid JSON, or a value has the wrong type | 400 | `MALFORMED_REQUEST` |
| No API endpoint at this URL | 404 | `NOT_FOUND` |
| Wrong HTTP method (the `Allow` header lists the right ones) | 405 | `METHOD_NOT_ALLOWED` |
| Wrong `Content-Type` | 415 | `UNSUPPORTED_MEDIA_TYPE` |
| Unexpected server error — generic message, details only in the server log | 500 | `INTERNAL_ERROR` |

Field codes in `errors`: `@NotBlank` / `@NotNull` / `@AssertTrue` → `REQUIRED`;
`@Size` → `TOO_SHORT` or `TOO_LONG`; `@Pattern` / `@Email` → `INVALID_FORMAT`;
`@StrongPassword` → `TOO_WEAK`. If a field is `REQUIRED`, its other errors are dropped.

**Page requests** (every other URL) are passed on to Spring Boot's default error handling, so
browsers get an **HTML error page**, not JSON.

Errors from security (`401`, `403`, `429` — team leader) and business logic (`409` —
task #51) are added by those layers, using the same format and the codes in contract §8.

## 7. Project layout

```text
gorent/
├── pom.xml                       Maven build (Spring MVC, Thymeleaf, Validation)
├── mvnw, mvnw.cmd, .mvn/         Maven wrapper
└── src/main/
    ├── java/com/gorent/gorent/
    │   ├── GorentApplication.java   Spring Boot entry point
    │   ├── web/                     page controllers (@Controller)
    │   │   ├── Home_Page_Controller.java
    │   │   ├── PoliciesAndTerms_Page_Controller.java
    │   │   ├── Register_Page_Controller.java
    │   │   └── Login_Page_Controller.java
    │   ├── api/                     REST controllers (@RestController)
    │   │   ├── Register_REST_Controller.java
    │   │   ├── Login_REST_Controller.java
    │   │   ├── OTP_REST_Controller.java
    │   │   └── ApiExceptionHandler.java   API errors in the contract's format
    │   └── dto/                     DTOs — the JSON sent and received (records)
    │       ├── RegisterRequest.java
    │       ├── RegisterCompleteRequest.java
    │       ├── AccountResponse.java
    │       ├── AddressDto.java
    │       ├── LoginRequest.java
    │       ├── LoginResponse.java
    │       ├── VerifyCodeRequest.java
    │       └── StrongPassword.java      password strength rule (validation annotation)
    └── resources/
        ├── templates/               HTML pages (Thymeleaf) — provided by the frontend
        │   └── home.html            placeholder
        └── application.properties   app name and port
```

No `model`, `repository` or `service` packages at this stage — that design is kept
on the `domain-skeleton` branch for when the business logic is built.

## 8. Running the server

From the `gorent/` directory:

```bash
./mvnw spring-boot:run
```

The server starts on port 8080 (see `application.properties`). Open
<http://localhost:8080> for the home page, or call the API directly, e.g.:

```bash
curl -X POST http://localhost:8080/api/login \
     -H "Content-Type: application/json" \
     -d '{"usernameOrEmail":"saad","password":"My#Pass1"}'
```

Nothing to configure — there is no database to connect.

## 9. Glossary

| Term | Plain meaning |
| --- | --- |
| **Spring Boot** | The framework that wires the app together and runs an embedded web server. |
| **Spring MVC** | Maps HTTP requests to Java methods (controllers). |
| **`@Controller`** | Marks a page controller; its methods return a view (HTML) name. |
| **`@RestController`** | Marks a REST controller; its methods return data (JSON). |
| **Thymeleaf** | The template engine that turns an HTML template into a finished page. |
| **View / template** | An HTML file under `templates/` that a page controller renders. |
| **`@RequestBody`** | Binds an incoming JSON body to a Java object. |
| **DTO** | Data Transfer Object — a class describing the JSON a client sends or receives. |
| **Endpoint** | One URL + HTTP verb pair, e.g. `POST /api/login`. |
| **Sample response** | A fixed response in the contract's shape, used until the real logic exists. |
| **Problem Details** | The standard JSON error format (RFC 9457) the API uses. |
