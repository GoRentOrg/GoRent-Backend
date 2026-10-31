# GoRent Backend

GoRent is a peer-to-peer rental service for vehicles and automobiles. It gives
vehicle owners a place to list what they own and gives renters a way to find,
rent and return vehicles — safely and with a clear record on both sides. There
is no separate "owner" and "renter" account: every user can do both.

This repository holds the **backend**: the domain model, data access and the
service contracts that the web and database layers build on.

## Features

- **Accounts & authentication** — registration with email verification,
  log-in, and two-factor authentication by one-time passcode.
- **Account management** — editable profile and privacy/security settings,
  data-access export, and guarded, archived account deletion.
- **Vehicle listings** — owners add, edit, list/unlist and delete vehicles,
  with required identifying fields plus open-ended advanced attributes.
- **Discovery** — browse by type and location, or search across both required
  and advanced attributes.
- **Renting** — a two-sided rent request with term negotiation and a one-week
  lifespan, finalized only when both parties agree.
- **Returning** — on-time, early and extension returns, with reconciliation for
  handovers that happen outside the app.
- **Dashboard** — an at-a-glance view of vehicles a user rents and owns.

## Tech stack

| Area      | Choice                                   |
| --------- | ---------------------------------------- |
| Language  | Java 21                                  |
| Framework | Spring Boot 3.3 (Spring MVC, Data JPA)   |
| Security  | Spring Security — Argon2id password hashing |
| Database  | MySQL 9.x                                |
| Build     | Maven                                    |

## Project status

Early skeleton. The service layer is defined as interfaces (abstract method
contracts) with no business logic yet, and the domain classes capture the data
design ahead of persistence mapping. It is a foundation to build on, not a
runnable product.

## Documentation

- [Build & run](docs/BUILD.md)
- [Configuration](docs/CONFIGURATION.md)
- [Project layout](docs/LAYOUT.md)

## Team

Built by Team 2 for CSC 305 (Software Engineering), IAU CCSIT.
