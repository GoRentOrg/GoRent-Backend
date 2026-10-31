# Project Layout

Standard Maven layout. All application code lives under
`src/main/java/com/gorent`, split by responsibility.

```
backend/
├── pom.xml                     # Maven build & dependencies
├── README.md                   # Project overview
├── docs/                       # Build, configuration and layout docs
└── src/
    └── main/
        ├── java/com/gorent/
        │   ├── GoRentApplication.java   # Spring Boot entry point
        │   ├── model/                   # Domain entities & enums (the data design)
        │   ├── repository/              # Spring Data JPA data-access interfaces
        │   └── service/                 # Service contracts (abstract methods only)
        └── resources/
            └── application.properties   # Configuration
```

## Packages

### `model`

The domain data design — the nouns of the system and their states.

- **Entities:** `User`, `AccountSettings`, `Vehicle`, `RentRequest`, `Rental`,
  `ReturnRequest`, `ArchiveRecord`.
- **Enums:** `VehicleStatus`, `RentRequestStatus`, `ReturnType`,
  `ReturnRequestStatus`, `SiteTheme`.

These classes currently hold fields only; JPA mapping and accessors are added
when persistence is implemented.

### `repository`

Spring Data JPA interfaces, one per persisted entity. Spring generates the
implementations at runtime from the method names, so there is no hand-written
data-access code.

### `service`

The backend's contracts, one interface per functional area of the system. These
define *what* the backend does; implementations (added later) define *how*.

| Interface          | Responsibility                                  |
| ------------------ | ----------------------------------------------- |
| `AuthService`      | Registration, email verification, login, OTP    |
| `AccountService`   | Account info, settings, deletion, profiles      |
| `VehicleService`   | Add / view / edit / list / delete vehicles      |
| `SearchService`    | Browse and search rentable vehicles             |
| `RentService`      | The renting negotiation flow                     |
| `ReturnService`    | The returning flow (on-time / early / extension) |
| `DashboardService` | Dashboard read queries                           |

`SearchCriteria` is a parameter object used by `SearchService`.
