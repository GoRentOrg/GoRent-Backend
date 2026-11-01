# GoRent Backend

GoRent is a peer-to-peer rental service for vehicles and automobiles. Vehicle
owners list what they own and renters find, rent and return vehicles — safely
and with a clear record on both sides. There is no separate "owner" and "renter"
account: every user can do both.

This repository holds the **backend**: the Spring Boot application, its domain
model and data access, the service contracts, and the REST API.

## Project structure

The Spring Boot application lives in [`gorent/`](gorent). See the technical
documentation for the full layout and architecture.

## Features

- **Accounts & authentication** — registration with email verification, log-in,
  and two-factor authentication by one-time passcode.
- **Account management** — editable profile and privacy/security settings,
  data-access export, and guarded, archived account deletion.
- **Vehicle listings** — owners add, edit, list/unlist and delete vehicles.
- **Discovery** — browse by type and location, or search by attribute.
- **Renting** — a two-sided rent request with term negotiation and a one-week
  lifespan, finalized only when both parties agree.
- **Returning** — on-time, early and extension returns.
- **Dashboard** — an at-a-glance view of vehicles a user rents and owns.

## Tech stack

| Area      | Choice                                      |
| --------- | ------------------------------------------- |
| Language  | Java 25                                     |
| Framework | Spring Boot 4.1 (Spring MVC, Data JPA)      |
| Security  | Spring Security — Argon2id password hashing |
| Database  | MySQL 9.x                                   |
| Build     | Maven (wrapper included)                    |

## Build

```bash
cd gorent
./mvnw compile          # compile
./mvnw spring-boot:run  # run (needs a configured MySQL)
```

## Project status

Early skeleton. The domain model, repositories, service contracts and the REST
controllers are in place; the service implementations and security configuration
are the next step, so the **project compiles** but **does not yet run** end to end.

## Documentation

- [Backend technical documentation](docs/Backend-Technical-Documentation.md) —
  architecture, every layer, the REST API, a request walkthrough, and a
  build-from-scratch walkthrough.

## Team

Built by Team 2 for CSC 305 (Software Engineering), IAU CCSIT.
