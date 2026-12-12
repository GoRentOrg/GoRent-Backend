# GoRent Backend

GoRent is a peer-to-peer vehicle rental service for the Kingdom of Saudi Arabia. This repository holds the **backend and website** — a Spring Boot server that serves HTML pages to the browser, exposes a REST API, and stores everything in a real database.

**Live site:** https://gorentksa.xyz

> **Current scope: a complete, working service.** The server runs against MySQL in production (H2 for a local demo), with accounts, vehicles, rentals, returns, ratings, comments and notifications. The earlier skeleton designs are preserved on the `domain-skeleton` branch.

## What it does

- **Serves web pages** — HTML rendered with Thymeleaf (home, browse, vehicle, rent request, return, profile, settings, dashboard, terms, privacy and more), with plain CSS and JavaScript. The interface is available in English and Arabic (right-to-left), in dark and light mode.
- **Exposes a REST API** — JSON endpoints (GET / POST / DELETE) for accounts, vehicles, rent requests, returns, comments, ratings, notifications and profile pictures. Data is stored in the database.
- **Handles the whole rental flow** — owners list vehicles, renters send requests with a pickup point, owners accept or decline, renters return (on time, early, late) or extend, then rate the experience.

## Two kinds of controllers

The server is built from two controller types:

| Type | Package | Annotation | Returns |
|---|---|---|---|
| Page controllers | `controllers.pageController` | `@Controller` | an HTML view (a Thymeleaf template) |
| REST controllers | `controllers.REST_API` | `@RestController` | JSON data |

Business logic lives in `services`, data access in `repository` (Spring Data JPA) and the data model in `entity`.

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1 (Spring MVC) |
| Security | Spring Security (session login, CSRF), Argon2 password hashing, email one-time codes |
| Database | MySQL 8 in production, H2 for the local demo (JPA / Hibernate) |
| Templates | Thymeleaf, plain JavaScript and CSS, Leaflet / OpenStreetMap maps |
| Build | Maven (wrapper included) |
| Hosting | Docker on Railway |

## Run

Requirements: JDK 25.

```
cd gorent
./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev,mock"
```

Then open http://localhost:8080. The `mock` profile uses an in-memory database with demo data. Demo accounts (password `Demo@1234`): `ahmed_riyadh`, `sara_jeddah`, `khalid_dammam`, `noura_madinah`, `faisal_abha`, `lama_tabuk` and `demo_renter`.

Registration and login send a code by email. For local testing run Mailpit (`docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit`) and read the codes at http://localhost:8025. On Windows, `run-demo.bat` does the setup.

## Configuration

Copy `gorent/.env.example` to `gorent/.env`. **Never commit `.env`, API keys or passwords.**

| Variable | Purpose |
|---|---|
| `OTP_HMAC_SECRET` | secret for one-time codes (base64, 32+ bytes) |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | MySQL connection (production) |
| `MAIL_USERNAME`, `MAIL_PASSWORD`, `RESEND_API_KEY` | email sending |
| `APP_UPLOAD_DIR` | where uploaded photos are stored |
| `APP_ADMIN_EMAILS` | comma-separated admin emails |
| `APP_SEED_SAMPLE_VEHICLES` | `false` stops the sample vehicles being added |

## Deploy

The live site runs on Railway with a MySQL database and a volume for uploads. See [DEPLOY-RAILWAY.md](DEPLOY-RAILWAY.md). To deploy a change, run `railway up` from the `gorent` folder.

## Project layout

```
gorent/
  src/main/java/com/gorent/gorent/   controllers, services, repository, entity, configurations
  src/main/resources/templates/       Thymeleaf pages
  src/main/resources/static/          css, js, assets
  src/main/resources/sample-vehicles/ photos for the sample vehicles
docs/                                 technical documentation
```
