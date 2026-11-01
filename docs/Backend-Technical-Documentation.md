# GoRent Backend — Technical Documentation

*As of 2026-11-01 · Author: Hassan Al-Habbas*

> Technical reference for the GoRent backend: what each part does, why it is built that way, and how to rebuild it independently.

## About this document

This document describes the GoRent backend for the project team and for anyone learning the codebase. It covers the project structure, the responsibility of each layer, and how to recreate the backend from scratch.

| Attribute | Detail |
| --- | --- |
| Purpose | Reference and onboarding for the GoRent backend |
| Audience | Project team and developers new to Spring Boot |
| Scope | Backend only — model, data access, services, DTOs, controllers |
| Status | Living document; the codebase is an early skeleton |
| Based on | Project SRS (CSC 305) and the current `gorent/` source |

## Contents

1. [Overview](#1-overview)
2. [Technology stack](#2-technology-stack)
3. [Architecture](#3-architecture)
4. [Domain model](#4-domain-model)
5. [Repositories](#5-repositories)
6. [Service layer](#6-service-layer)
7. [Data transfer objects (DTOs)](#7-data-transfer-objects-dtos)
8. [Controllers and the REST API](#8-controllers-and-the-rest-api)
9. [Request walkthrough](#9-request-walkthrough)
10. [Building it from scratch](#10-building-it-from-scratch)
11. [Roadmap: what's not built yet](#11-roadmap-whats-not-built-yet)
12. [Glossary](#12-glossary)

---

## 1. Overview

GoRent is the server behind a peer-to-peer vehicle rental service: people list vehicles they own and rent vehicles from others, all through one account. The same person can be a renter in one deal and an owner in another — the system never splits them into separate account types.

The backend handles seven areas of work: **accounts** (register, log in, two-factor), **account management** (settings, deletion, data export), **vehicles** (list, edit, remove), **discovery** (browse and search), **renting**, **returning**, and the **dashboard**. A browser — built by the frontend team — talks to this backend over HTTP, and the backend keeps everything in a MySQL database.

Read this document top-down. First the tech stack and why each piece is there; then the layered architecture; then each layer in turn (model → repositories → services → DTOs → controllers); then a worked example that follows one request through every layer; and finally a step-by-step for building the whole thing yourself. Wherever a section says *"not implemented yet,"* that is a real gap in the current code and a place you would write next.

## 2. Technology stack

Every choice below is set by the project requirements and the generated Spring Boot project; you do not pick them per feature.

| Piece | What it is | Why it's here |
| --- | --- | --- |
| Java 25 | The programming language | Modern Java; `record` types (used for DTOs) and good defaults keep code short. |
| Spring Boot 4.1 | The application framework | Wires the app together, auto-configures sensible defaults, and runs an embedded web server so there is no separate server to install. |
| Spring MVC (`spring-boot-starter-webmvc`) | The web layer | Maps incoming HTTP requests to Java methods using annotations. This is what makes the controllers work. |
| Spring Data JPA | Database access | Turns a plain Java interface into working database queries at runtime — you declare methods, Spring writes the SQL. |
| Spring Security + Argon2id | Authentication & hashing | Handles login and protects endpoints; Argon2id is the algorithm that hashes passwords so the real password is never stored. |
| MySQL 9.x | The database | Where all data actually lives (users, vehicles, rentals, …). |
| Maven | The build tool | Downloads dependencies and compiles/packages the app. `./mvnw` runs it without installing Maven. |
| Thymeleaf, Spring Session JDBC | Templating & session storage | Included by the generated project; useful later for server-rendered pages and storing login sessions in the database. |

The mental model: **Spring Boot** is the chassis, **Spring MVC** receives web requests, **Spring Data JPA** talks to **MySQL**, and **Spring Security** guards the doors. Your code plugs into those slots.

## 3. Architecture

The backend is split into layers — each a package, each with one job. A request enters at the top and flows straight down; the answer flows back up the same path.

```text
                 Browser  (HTTP / JSON)
                     |
        +------------v------------+
        |      controller/        |  receives requests, returns replies
        +------------+------------+
                     |   <-- DTOs (dto/) are the shapes at this edge
        +------------v------------+
        |   service/   (what)     |  interfaces = the contract
        |   service/impl/ (how)   |  classes   = the logic   [to build]
        +------------+------------+
                     |
        +------------v------------+
        |      repository/        |  Spring Data JPA interfaces
        +------------+------------+
                     |
        +------------v------------+
        |      MySQL database     |
        +-------------------------+

   model/      entities + enums, carried through every layer
   config/     security & app setup          [to build]
   exception/  shared error handling         [to build]
```

The one rule that keeps it clean: **each layer talks only to the layer directly below it.** A controller never touches the database; it calls a service. A service never parses HTTP; it works with ids and objects. Entities stay behind the service layer, and DTOs are what cross the HTTP edge. `model` is used everywhere, while `config` and `exception` are cross-cutting support rather than steps in the flow.

Following this structure, adding a feature always means the same moves in the same order: model → repository → service (+impl) → dto → controller.

## 4. Domain model

The `model` package holds the data GoRent tracks, as plain Java classes (**entities**) and fixed sets of values (**enums**). In the current code these classes hold fields only — the database mapping and getters/setters are left as `TODO`, to be added when persistence is wired up.

**Entities** (one row of the database each):

| Class | Represents | Key fields and rules |
| --- | --- | --- |
| `User` | A person. One account is both renter and owner. | `username`, `email`, `passwordHash` (Argon2id — never the real password), `city`/`street` (must be in Saudi Arabia), `settings`. |
| `AccountSettings` | Privacy and security preferences. | `twoFactorEnabled` (on by default), `theme`, `showEmail`/`showPhone`/`showLocation` toggles. |
| `Vehicle` | A vehicle listed for rent. | Required, **immutable** fields (make, model, class, VIN, year, registration); `status`; 1–5 images; `extraAttributes` map for optional specs. |
| `RentRequest` | The renting negotiation before a deal. | renter/owner/vehicle, `status`, terms (cost, duration, pickup…), one-week expiry, separate `renterAccepted`/`ownerAccepted` flags. |
| `Rental` | An active rental, once both sides agree. | `rentedOn`, `expectedReturn`, `agreedCost`, `active` flag. |
| `ReturnRequest` | A request to end or extend a rental. | `type`, early-return fee or extension cost, confirmation flags. |
| `ArchiveRecord` | A legal snapshot kept when an account or vehicle is deleted. | `subjectType`, JSON `payload`; write-once, never edited. |

**Enums** (a value restricted to a fixed list):

| Enum | Values | Meaning |
| --- | --- | --- |
| `VehicleStatus` | `RENTABLE`, `NOT_RENTABLE`, `RENTED` | Where a vehicle is in its life; exactly one at a time. |
| `RentRequestStatus` | `PENDING`, `ACCEPTED`, `DENIED`, `CANCELLED`, `COMPLETED` | Stage of a rent negotiation. |
| `ReturnType` | `ON_TIME`, `EARLY`, `EXTENSION` | Which kind of return a renter asked for. |
| `ReturnRequestStatus` | `PENDING`, `CONFIRMED`, `DELAYED`, `CANCELLED` | Stage of a return. |
| `SiteTheme` | `LIGHT`, `DARK` | The user's chosen look. |

Three rules are worth remembering because the rest of the system leans on them. **Two-sided consent:** a rent or return only completes when *both* parties have accepted the current terms, and changing the terms resets both flags. **Immutable identity:** a vehicle's defining fields can never be edited, so a listing can't quietly become a different vehicle. **Archive on delete:** deleting an account or vehicle writes an `ArchiveRecord` first, for legal and dispute reasons.

## 5. Repositories

A **repository** is how the backend reads and writes the database. The powerful idea in Spring Data JPA is that you write only an *interface* — no SQL, no implementation class — and Spring generates the working code at runtime from your method names.

For example, `UserRepository extends JpaRepository<User, Long>` immediately gives you `save`, `findById`, `delete`, `findAll` and more for free. You then add lookups by *naming* them:

```java
Optional<User> findByUsername(String username);   // SELECT * FROM user WHERE username = ?
boolean        existsByEmail(String email);        // SELECT COUNT(*) > 0 ... WHERE email = ?
```

The method name *is* the query. `findByOwnerIdAndStatus(ownerId, status)` becomes `WHERE owner_id = ? AND status = ?`. The `<User, Long>` part means "this stores `User` rows whose id is a `Long`."

The project has one repository per stored entity:

| Repository | Stores | Example custom lookups |
| --- | --- | --- |
| `UserRepository` | users | `findByUsername`, `findByEmail`, `existsByEmail` |
| `VehicleRepository` | vehicles | `findByOwnerId`, `findByStatus` |
| `RentRequestRepository` | rent requests | `findByRenterId`, `findByOwnerId` |
| `ReturnRequestRepository` | return requests | `findByRentalId`, `findByOwnerId` |
| `RentalRepository` | rentals | `findByRenterIdAndActiveTrue` |
| `ArchiveRecordRepository` | archive snapshots | `findBySubjectTypeAndSubjectId` |

When a query is too complex for a method name — for example, searching across a vehicle's optional `extraAttributes` — you add a `@Query` with hand-written JPQL, or a JPA `Specification`. Repositories are only ever called from the service layer, never straight from a controller.

## 6. Service layer

Services hold the **business logic** — the actual rules of GoRent. In this project each service is a Java **interface**: method signatures only, no code inside. An interface is a *contract* — it states what operations exist and what each takes and returns, without saying how they work. The "how" belongs in an implementation class (`service/impl`), which is not written yet.

Why split the contract from the implementation?

- **Controllers depend on the contract, not the details.** You can design and compile the whole web layer before any logic exists (which is exactly the state this project is in).
- **Testability.** A test can supply a fake implementation of the interface.
- **Freedom to change.** You can rewrite the logic later without touching any controller.

There is one service per area of the system:

| Service | Responsibility |
| --- | --- |
| `AuthService` | Register, verify email, log in, verify OTP, log out. |
| `AccountService` | Update info and settings, delete account, export data, view public profiles. |
| `VehicleService` | Add, fetch, edit, change status, delete vehicles. |
| `SearchService` | Browse and search rentable vehicles. |
| `RentService` | The rent negotiation: send, accept, deny, cancel, agree. |
| `ReturnService` | The return flow: initiate, confirm, delay, mark returned. |
| `DashboardService` | Read queries for the user's rented and owned vehicles. |

The method signatures carry the rules the implementations must enforce: hashing passwords with Argon2id, checking that the caller actually owns a vehicle before editing it, expiring week-old requests, and resetting consent when terms change. `SearchCriteria` is a small helper class that bundles the search filters into one object so `SearchService.search(...)` takes a single, tidy parameter.

## 7. Data transfer objects (DTOs)

A **DTO** (Data Transfer Object) is a small class whose only job is to carry data into or out of an HTTP request. In this project they are Java `record`s — a one-line way to declare an immutable data holder, e.g. `public record LoginRequest(String usernameOrEmail, String password) {}`.

Why not just send the `model` entities over HTTP directly? Three reasons:

- **Hide internal fields.** A `User` carries a `passwordHash`; a DTO simply doesn't include it, so it can never leak.
- **Take only what's needed.** A registration request needs five fields, not a whole `User` object.
- **A place for validation.** Input rules (`@NotBlank`, `@Email`, …) live on request DTOs, keeping the entities clean.

The request/response records currently in the project:

| DTO | Used by | Carries |
| --- | --- | --- |
| `RegisterRequest` | `POST /api/auth/register` | name, email, password, city, street |
| `VerifyEmailRequest` | verify-email | email, token |
| `LoginRequest` | login | usernameOrEmail, password |
| `LoginResponse` | login (reply) | challengeId for the OTP step |
| `VerifyOtpRequest` | verify-otp | challengeId, otp |
| `DeleteAccountRequest` | delete account | password, usernameConfirmation |
| `CreateRentRequest` | send rent request | renterId, vehicleId |
| `CreateReturnRequest` | initiate return | renterId, rentalId, type |
| `VehicleStatusUpdate` | change vehicle status | status |

For *partial* updates — editing an account or a vehicle, where only changed fields are sent — the controller accepts a plain `Map<String,String>` instead of a fixed record, matching the service method. One honest gap: there are no *response* DTOs yet, so several endpoints return entities directly. Adding response records (e.g. a `VehicleResponse` that omits internal fields) is a clean next step.

## 8. Controllers and the REST API

A **controller** turns a web request into a service call. Each one is thin: it receives the request, pulls out the pieces, calls a service method, and wraps the result in a response. No business logic lives here.

The annotations that make it work:

| Annotation | What it does |
| --- | --- |
| `@RestController` | Marks the class as a web handler that returns data (JSON), not web pages. |
| `@RequestMapping("/api/...")` | Sets the base URL path for the whole class. |
| `@GetMapping` / `@PostMapping` / `@PatchMapping` / `@DeleteMapping` | Bind a method to an HTTP verb and sub-path. |
| `@PathVariable` | Reads a value *from the URL path*, e.g. `{vehicleId}` in `/vehicles/42`. |
| `@RequestParam` | Reads a value *from the query string*, e.g. `?ownerId=3`. |
| `@RequestBody` | Maps the JSON request body onto a Java object (usually a DTO). |
| `ResponseEntity<T>` | The reply, letting you set the HTTP status (200 OK, 201 Created, 204 No Content). |

The service is supplied through **constructor injection**: the controller declares `private final XxxService service;` and a constructor, and Spring automatically passes in the right object at startup. The controller never creates it.

The full HTTP surface, by controller:

| Method | Path | What it does |
| --- | --- | --- |
| POST | `/api/auth/register` | Register a new account |
| POST | `/api/auth/verify-email` | Confirm the email token |
| POST | `/api/auth/login` | Check credentials, send OTP, return a challenge id |
| POST | `/api/auth/verify-otp` | Complete two-factor login |
| POST | `/api/auth/logout` | End the session |
| PATCH | `/api/accounts/{userId}` | Update changed account fields |
| PUT | `/api/accounts/{userId}/settings` | Replace settings |
| DELETE | `/api/accounts/{userId}` | Delete account (needs password + username) |
| GET | `/api/accounts/{userId}/data` | Export the user's data |
| GET | `/api/users/{username}` | View a public profile |
| POST | `/api/vehicles?ownerId=` | List a new vehicle |
| GET | `/api/vehicles/{id}` | Fetch one vehicle |
| PATCH | `/api/vehicles/{id}?ownerId=` | Edit mutable fields |
| PATCH | `/api/vehicles/{id}/status?ownerId=` | Change rentable status |
| DELETE | `/api/vehicles/{id}?ownerId=` | Delete a vehicle |
| GET | `/api/search/browse` | Browse rentable vehicles |
| POST | `/api/search` | Search by criteria |
| POST | `/api/rent-requests` | Send a rent request |
| POST | `/api/rent-requests/{id}/accept?ownerId=` | Owner accepts and sets terms |
| POST | `/api/rent-requests/{id}/deny?ownerId=` | Owner denies |
| POST | `/api/rent-requests/{id}/cancel?userId=` | Either party cancels |
| POST | `/api/rent-requests/{id}/agree?userId=` | Record agreement to terms |
| GET | `/api/rent-requests?userId=` | List a user's rent requests |
| POST | `/api/return-requests` | Initiate a return |
| POST | `/api/return-requests/{id}/confirm?userId=` | Confirm a return |
| POST | `/api/return-requests/{id}/delay?ownerId=` | Owner delays a return |
| POST | `/api/return-requests/{id}/mark-returned?ownerId=` | Owner reconciles a return |
| GET | `/api/return-requests?userId=` | List a user's return requests |
| GET | `/api/dashboard/{userId}/rented` | Vehicles the user rents |
| GET | `/api/dashboard/{userId}/owned/...` | Owned buckets: rented, not-rentable, not-rented |

One caveat to notice while reading the code: the acting user is passed as `ownerId`/`userId` in the path or query for now. Once Spring Security is configured, that identity should come from the logged-in session instead of being trusted from the request.

## 9. Request walkthrough

Follow one real call to see the layers cooperate. A renter taps "Rent this car."

1. The browser sends `POST /api/rent-requests` with a JSON body `{ "renterId": 7, "vehicleId": 42 }`.
2. Spring matches the path and verb to `RentController.sendRentRequest(...)`. The `@RequestBody` turns the JSON into a `CreateRentRequest` record.
3. The controller calls `rentService.sendRentRequest(renterId, vehicleId)` and does nothing else — no rules, no database.
4. The service implementation (once written) applies the rules: check the vehicle is `RENTABLE`, build a `RentRequest` with status `PENDING` and a one-week expiry, and save it through `rentRequestRepository.save(...)`.
5. The repository writes a row to MySQL and returns the saved `RentRequest`, now carrying a generated `id`.
6. The service hands that `RentRequest` back to the controller.
7. The controller wraps it: `ResponseEntity.status(201).body(rentRequest)`. Spring serializes the object to JSON.
8. The browser receives `201 Created` and the new request to display.

The rest of the deal follows the same pattern: the owner calls `POST /api/rent-requests/{id}/accept` with terms, each side calls `/agree`, and when *both* `renterAccepted` and `ownerAccepted` are true, the service creates a `Rental` and sets the vehicle to `RENTED`.

The shape to internalize: **data flows controller → service → repository → database, then back out the same way**, and each layer does only its own job. Learn this one path and every other endpoint reads the same way.

## 10. Building it from scratch

If you had to recreate this backend alone, here is the exact order.

1. **Generate the project** at [start.spring.io](https://start.spring.io) (Spring Initializr). Choose Maven, Java 25, Spring Boot 4.1.x, group `com.gorent`, artifact `gorent`. Add dependencies: *Spring Web*, *Spring Data JPA*, *Spring Security*, *MySQL Driver*, and *Validation*. Download and unzip — you get the `pom.xml`, the Maven wrapper (`mvnw`), and a main `GorentApplication` class.
2. **Create the package structure** under `src/main/java/com/gorent/gorent`: `model`, `repository`, `service`, `service/impl`, `dto`, `controller`, `config`, `exception`. (A `package-info.java` in each is a nice way to document its purpose.)
3. **Write the model.** Start with the enums (`VehicleStatus`, …), then the entities (`User`, `Vehicle`, `RentRequest`, …) as plain classes with fields. Add JPA annotations (`@Entity`, `@Id`, `@GeneratedValue`, relations) and getters/setters when you are ready to persist.
4. **Write the repositories.** One interface per entity, `extends JpaRepository<Entity, Long>`. Add lookups by naming methods (`findByUsername`, `findByOwnerIdAndStatus`).
5. **Write the service interfaces.** One per area; declare the operations as method signatures only. This is your contract, and it lets the web layer compile before any logic exists.
6. **Write the DTOs.** A `record` per request body (and, ideally, per response) in `dto`.
7. **Write the controllers.** One `@RestController` per area, inject the service through the constructor, and map each endpoint with `@GetMapping`/`@PostMapping`/etc., reading input with `@PathVariable`, `@RequestParam`, `@RequestBody`.
8. **Configure the database** in `src/main/resources/application.properties`: the MySQL URL, username and password (read secrets from environment variables, never hard-code them).
9. **Compile and run:** `./mvnw compile`, then `./mvnw spring-boot:run`.
10. **Make it actually work.** Implement each service as an `@Service` class in `service/impl`, and add a `SecurityConfig` (next section). Until the services have implementations, the app compiles but won't fully start, because Spring has no object to inject into the controllers.

Do steps 3–7 for one feature at a time (say, vehicles) and you will have a working vertical slice before moving to the next.

## 11. Roadmap: what's not built yet

The current code is a skeleton: the structure, the data design, the service contracts and the HTTP surface. These pieces are what you would build next, roughly in order.

| Gap | Where it goes | How to do it |
| --- | --- | --- |
| **Service implementations** | `service/impl` | One `@Service` class per interface (`AuthServiceImpl implements AuthService`). Inject repositories via the constructor; put the business rules here; add `@Transactional` to methods that change data. |
| **Persistence mapping** | `model` | Add `@Entity`, `@Id`, `@GeneratedValue`, relationship annotations and accessors so the entities map to real tables. |
| **Security config** | `config` | A `SecurityConfig` with an Argon2id `PasswordEncoder` bean, the filter chain (which endpoints are public vs protected), session handling, and the OTP/two-factor flow. |
| **Validation** | `dto` + controllers | Add `spring-boot-starter-validation`, annotate request records (`@NotBlank`, `@Email`, …), and put `@Valid` on the controller parameters. |
| **Error handling** | `exception` | Domain exceptions (`NotFoundException`, `UnauthorizedException`, …) thrown by services, plus one `@RestControllerAdvice` that maps each to an HTTP status and a tidy error body. |
| **Response DTOs** | `dto` | Records returned to clients so controllers stop exposing entities directly. |
| **Real user identity** | controllers + security | Replace the `ownerId`/`userId` request parameters with the authenticated principal from Spring Security. |

A good first milestone: implement `AuthService` + `SecurityConfig` so a user can actually register and log in, then do the same vertical slice for vehicles. Once one slice runs end to end against MySQL, the rest repeat the same shape.

## 12. Glossary

| Term | Plain meaning |
| --- | --- |
| **Spring Boot** | The framework that wires the app together and runs it. |
| **Spring MVC** | The part of Spring that maps HTTP requests to Java methods (controllers). |
| **Spring Data JPA** | Turns repository interfaces into real database queries. |
| **Spring Security** | Handles authentication and protects endpoints. |
| **Bean** | Any object Spring creates and manages for you (controllers, services, repositories are all beans). |
| **Dependency injection** | Spring supplying an object its collaborators instead of the object creating them — here, via the constructor. |
| **Annotation** | A `@Something` tag that tells Spring how to treat a class or method (`@RestController`, `@Service`). |
| **Entity** | A Java class that maps to a database table; one object = one row. |
| **JPA / Hibernate** | The standard (JPA) and the engine (Hibernate) that save entities to the database. |
| **Repository** | An interface for reading/writing one entity's table. |
| **Interface vs implementation** | The interface is the contract (what); the implementation is the class with the actual code (how). |
| **Record** | A short, immutable Java data class — used here for DTOs. |
| **DTO** | A data shape sent over HTTP, separate from the entities. |
| **REST** | A style of HTTP API where URLs name resources and verbs (GET/POST/PATCH/DELETE) say what to do. |
| **Endpoint** | One callable URL + verb pair, e.g. `POST /api/auth/login`. |
| **ResponseEntity** | A controller's reply, including the HTTP status code. |
| **Hashing / Argon2id** | A one-way scramble of a password so the original is never stored; Argon2id is the algorithm. |
| **OTP / two-factor** | A one-time passcode sent to the user as a second login step. |
| **Maven / `pom.xml`** | The build tool and its configuration file listing dependencies. |
