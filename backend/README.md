# GoRent — Backend

Backend skeleton for **GoRent**, a rental service for vehicles and automobiles.
Derived from the project SRS (CSC 305, Team 2).

> **Status: skeleton.** The service layer is defined as **interfaces with
> abstract methods only** — there is no business logic yet. Model classes hold
> the data design; JPA annotations and accessors are marked `TODO`.

## Stack (mandated by SRS §2.5.1 / §2.5.4)

- Java 21 + **Spring Boot** 3.3 (Maven)
- Spring Data JPA + **MySQL 9.x**
- Spring Security — **Argon2id** password hashing
- Bean Validation

## Build & run

```bash
cd backend
mvn clean verify        # compile + tests
mvn spring-boot:run     # run (needs a reachable MySQL + configured credentials)
```

Configure the datasource via env vars (see `src/main/resources/application.properties`):
`GORENT_DB_USER`, `GORENT_DB_PASSWORD`.

## Layout

```
backend/src/main/java/com/gorent
├── GoRentApplication.java       # Spring Boot entry point
├── model/                       # Entities + enums (data design)
│   ├── User, AccountSettings, Vehicle, RentRequest,
│   │   Rental, ReturnRequest, ArchiveRecord
│   └── VehicleStatus, RentRequestStatus,
│       ReturnType, ReturnRequestStatus, SiteTheme
├── repository/                  # Spring Data JPA interfaces
└── service/                     # Service contracts (abstract methods only)
    ├── AuthService              # register / login / OTP (SRS 3.1.1)
    ├── AccountService           # account info, settings, deletion (SRS 3.1.2)
    ├── VehicleService           # add/edit/delete vehicles (SRS 3.1.3)
    ├── SearchService            # browse + search (SRS 3.1.4.1–2)
    ├── RentService              # renting flow (SRS 3.1.5.1)
    ├── ReturnService            # returning flow (SRS 3.1.5.3)
    └── DashboardService         # user dashboard (SRS 3.1.4.5)
```

## Next steps (not in this skeleton)

- Implement each service interface (`@Service` beans).
- Add REST controllers mapping the flows described in the SRS.
- Complete JPA mappings/accessors on the model classes.
- Add Spring Security config (Argon2id encoder, session/OTP, HTTPS).
- Define the MySQL schema / migrations (DB team).
