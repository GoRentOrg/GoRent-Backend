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

## Run locally (2 steps, nothing to configure)

1. Install the **JDK 25** (Temurin from https://adoptium.net).
2. Double-click **`run-local.bat`** (Windows) or run `./run-local.sh` (Mac / Linux).

The site opens at http://localhost:8080 after about 30 seconds. It uses a built-in in-memory database filled with demo users and sample vehicles, so you need no database server, no email account and no secrets. Everything resets when you stop it.

- **Demo login:** `ahmed_riyadh` / `Demo@1234` (also `sara_jeddah`, `khalid_dammam`, `noura_madinah`, `faisal_abha`, `lama_tabuk`, `demo_renter`).
- **Email codes:** sign-up and login codes are not emailed in local mode. They are printed in the console window, between lines of `=====`.
- **Admin features:** sign up with an email listed in `APP_ADMIN_EMAILS`, or set that variable before starting.

Manual command (same thing): `cd gorent` then `./mvnw spring-boot:run "-Dspring-boot.run.profiles=mock,standalone"`.

To run with real emails or a real MySQL database, use `run-demo.bat` / `run-mysql.bat` and see Configuration below.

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
