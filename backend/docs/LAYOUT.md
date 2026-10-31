# Project Layout

Standard Maven layout. All application code lives under
`src/main/java/com/gorent`, organised into conventional Spring Boot layers so
each kind of code has one obvious home. Packages that aren't populated yet still
exist, each with a `package-info.java` describing what belongs in it.

```
backend/
├── pom.xml                     # Maven build & dependencies
├── README.md                   # Project overview
├── docs/                       # Build, configuration and layout docs
└── src/
    └── main/
        ├── java/com/gorent/
        │   ├── GoRentApplication.java   # Spring Boot entry point
        │   ├── config/                  # Spring / security / web configuration   (to build)
        │   ├── controller/              # REST controllers — the HTTP surface      (to build)
        │   ├── dto/                     # request & response objects               (to build)
        │   ├── exception/               # custom exceptions + global handler       (to build)
        │   ├── model/                   # domain entities & enums (the data design)
        │   ├── repository/              # Spring Data JPA data-access interfaces
        │   └── service/                 # service contracts (interfaces)
        │       └── impl/                # service implementations                  (to build)
        └── resources/
            └── application.properties   # Configuration
```

## Layers and request flow

Once the web layer is in place, a request flows in one direction:

```
controller  →  service (interface)  →  service.impl  →  repository  →  model
     ↑                                                                   │
     └────────────────────────  dto  ←──────────────────────────────────┘
```

- **controller** — the only place that knows about HTTP. Maps routes to service
  calls, validates input DTOs, returns response DTOs.
- **service** — business contracts (interfaces); **service.impl** — the logic.
- **repository** — data access (Spring Data JPA).
- **model** — entities/enums; stays behind the service layer.
- **dto** — what crosses the HTTP boundary, so entities are never exposed raw.
- **config** / **exception** — cross-cutting setup and uniform error handling.

## Packages

### `model` — populated

Domain entities (`User`, `AccountSettings`, `Vehicle`, `RentRequest`, `Rental`,
`ReturnRequest`, `ArchiveRecord`) and enums (`VehicleStatus`,
`RentRequestStatus`, `ReturnType`, `ReturnRequestStatus`, `SiteTheme`). Fields
only for now; JPA mapping and accessors come with persistence.

### `repository` — populated

One Spring Data JPA interface per persisted entity. Spring generates the
implementations at runtime from the method names.

### `service` — populated (contracts only)

One interface per functional area. `SearchCriteria` is a parameter object used
by `SearchService`.

| Interface          | Responsibility                                  |
| ------------------ | ----------------------------------------------- |
| `AuthService`      | Registration, email verification, login, OTP    |
| `AccountService`   | Account info, settings, deletion, profiles      |
| `VehicleService`   | Add / view / edit / list / delete vehicles      |
| `SearchService`    | Browse and search rentable vehicles             |
| `RentService`      | The renting negotiation flow                     |
| `ReturnService`    | The returning flow (on-time / early / extension) |
| `DashboardService` | Dashboard read queries                           |

### `service.impl`, `controller`, `dto`, `config`, `exception` — to build

Empty placeholders with signpost docs. See each package's `package-info.java`.

## Expanding the project

A good order to flesh out the backend:

1. **Implement a service** — add `XxxServiceImpl implements XxxService` in
   `service/impl`, annotate `@Service`, inject repositories via the constructor.
2. **Complete the entities** — add JPA annotations and accessors in `model`, and
   align them with the database schema.
3. **Add DTOs** — request/response records in `dto`, with validation on inputs.
4. **Add controllers** — one `@RestController` per area in `controller`,
   depending on the service interface and returning DTOs.
5. **Add configuration** — `SecurityConfig` (Argon2id encoder, auth, OTP) and any
   web config in `config`.
6. **Add error handling** — domain exceptions plus a `@RestControllerAdvice` in
   `exception`.

Adding a brand-new feature means touching the same layers in the same order:
model → repository → service (+impl) → dto → controller.
