# GoRent Backend

GoRent is a vehicle rental service. This repository holds the **backend** — a
Spring Boot server that serves HTML pages to the browser and exposes a small
REST API.

> **Current scope: a runnable server.** There is **no database** yet; the server
> runs on its own. The domain model, services and persistence from the earlier
> design are preserved on the `domain-skeleton` branch for later.

## What it does

- **Serves web pages** — HTML rendered with Thymeleaf (a home page, an info
  page, and an API demo page), plus a small JavaScript file for the demo. No
  styling yet — plain HTML.
- **Exposes a REST API** — JSON endpoints that accept data, process it, and
  return a result (GET / POST / DELETE). Data is kept **in memory only**.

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
| Build | Maven (wrapper included) |

No database or security dependencies — the server starts with nothing to
configure.

## Run

```bash
cd gorent
./mvnw spring-boot:run
```

Then open <http://localhost:8080> — Home, Info, and the API Demo page. The demo
page calls the REST endpoints from the browser so you can see both layers work.

## Endpoints

- **Pages:** `/`, `/info`, `/demo`
- **REST:** `GET /api/status`, `POST /api/echo`, `GET /api/messages`,
  `POST /api/messages`, `DELETE /api/messages/{id}`

See the [technical documentation](docs/Backend-Technical-Documentation.md) for
the details.

## Project status

A runnable server scaffold: page controllers + REST controllers, no database.
Business logic (services and persistence) comes later — that work is saved on the
`domain-skeleton` branch.

## Team

Built by Team 2 for CSC 305 (Software Engineering), IAU CCSIT.
