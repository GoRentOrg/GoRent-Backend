# GoRent Backend

GoRent is a vehicle rental service. This repository holds the **backend** — a
Spring Boot server that serves HTML pages to the browser and exposes a small
REST API.

> **Current scope: a runnable server.** There is **no database** yet; the server
> runs on its own. The domain model, services and persistence from the earlier
> design are preserved on the `domain-skeleton` branch for later.

## What it does

- **Serves web pages** — HTML rendered with Thymeleaf. The page templates are
  provided by the frontend team.
- **Exposes a REST API** — JSON endpoints defined in the
  [API contract](docs/api-contract.md). Until the service layer exists, they
  return **sample** responses in the contract's shape.

## Two kinds of controllers

The server is built from two controller types — that is the whole structure:

| Type | Package | Annotation | Returns |
| --- | --- | --- | --- |
| Page controllers | `web` | `@Controller` | an HTML view (a Thymeleaf template) |
| REST controllers | `api` | `@RestController` | JSON data |

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Java 25 |
| Framework | Spring Boot 4.1 (Spring MVC) |
| Templates | Thymeleaf |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Build | Maven (wrapper included) |

No database or security dependencies — the server starts with nothing to
configure.

## Run

```bash
cd gorent
./mvnw spring-boot:run
```

Then open <http://localhost:8080>.

## Endpoints

- **Pages:** `/`, `/terms-of-service`, `/privacy-policy`, `/register`, `/login`
- **REST:** registration (`/api/register` …) and log-in (`/api/login` …)

See the [technical documentation](docs/Backend-Technical-Documentation.md) for
the details, and the [API contract](docs/api-contract.md) for every URL and JSON shape.

## Project status

Registration, log-in and public page controllers are in place, returning sample
responses. Business logic (services and persistence) comes later — that work is
saved on the `domain-skeleton` branch.

## Team

Built by Team 2 for CSC 305 (Software Engineering), IAU CCSIT.
