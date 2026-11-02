# GoRent Backend — Technical Documentation

*As of 2026-11-01 · Author: Hassan Al-Habbas*

> Technical reference for the GoRent backend server: what it does, how it is
> built, and how to run it.

## About this document

This document describes the current GoRent backend — a Spring Boot server that
serves HTML pages and a small REST API, with **no database**. It is written for
the project team and for anyone learning the codebase.

| Attribute | Detail |
| --- | --- |
| Purpose | Reference for the runnable GoRent server |
| Audience | Project team and developers new to Spring Boot |
| Scope | Server only — page controllers, REST controllers, HTML and JavaScript |
| Status | Runnable server; no database, no business logic yet |
| Earlier design | The domain model / services / persistence are saved on the `domain-skeleton` branch |

## Contents

1. [Overview](#1-overview)
2. [How the server works](#2-how-the-server-works)
3. [The two controller types](#3-the-two-controller-types)
4. [Web pages](#4-web-pages)
5. [REST API](#5-rest-api)
6. [Project layout](#6-project-layout)
7. [Running the server](#7-running-the-server)
8. [Glossary](#8-glossary)

---

## 1. Overview

The GoRent backend is a Spring Boot web server. Right now it does two things:

1. **Serves web pages** — it sends rendered HTML to the browser.
2. **Answers REST requests** — the browser (or any client) sends data over HTTP,
   the server processes it and returns a result as JSON.

There is deliberately **no database** and no business logic yet. The goal of this
stage is a server that runs cleanly, so the rest of the system can be built on top
of it. Any data created through the REST API is kept in memory and is lost when
the server restarts.

## 2. How the server works

Everything happens over HTTP. A browser makes a request to a URL; Spring routes
that request to a **controller** method; the method returns something; Spring
turns it into an HTTP response.

```text
   Browser ──HTTP request──▶  Spring  ──▶  Controller method
                                                  │
   Browser ◀──HTTP response──  Spring  ◀──────────┘
                                 (HTML page, or JSON data)
```

The only difference between serving a page and answering an API call is **what
the controller returns** — an HTML view, or data. That distinction is the next
section.

## 3. The two controller types

| Type | Package | Annotation | A method returns… | Example |
| --- | --- | --- | --- | --- |
| **Page controller** | `web` | `@Controller` | a *view name* → Spring renders the matching Thymeleaf template to HTML | `HomeController` → `/` |
| **REST controller** | `api` | `@RestController` | a *value* → Spring serializes it straight to the response as JSON | `StatusController` → `/api/status` |

**Page controllers** power what a person sees. `return "home";` tells Spring to
render `templates/home.html` and send that HTML to the browser.

**REST controllers** power data exchange. `@RestController` makes every return
value the response body (JSON). `@RequestBody` turns an incoming JSON body into a
Java object so the method can read what the client sent.

Both are just Spring MVC; the annotation is what decides page-vs-data.

## 4. Web pages

HTML lives in `src/main/resources/templates/` (Thymeleaf templates) and the
demo page's JavaScript in `src/main/resources/static/`. There is no CSS yet —
the pages are plain HTML, functionality only.

| Page controller | URL | Template |
| --- | --- | --- |
| `HomeController` | `/` | `templates/home.html` |
| `InfoController` | `/info` | `templates/info.html` |
| `DemoController` | `/demo` | `templates/demo.html` |

The **demo page** (`/demo`) is the one that ties the layers together: its script
`static/js/app.js` calls the REST endpoints from the browser with `fetch()`, so
you can see page controllers and REST controllers working side by side.

## 5. REST API

All REST endpoints return JSON. Data is stored in memory only.

| Method | Path | Controller | What it does |
| --- | --- | --- | --- |
| GET | `/api/status` | `StatusController` | Reports that the server is up |
| POST | `/api/echo` | `EchoController` | Returns the JSON you post, plus a field count |
| GET | `/api/messages` | `MessageController` | Lists messages held in memory |
| POST | `/api/messages` | `MessageController` | Adds a message from `{"text":"…"}` |
| DELETE | `/api/messages/{id}` | `MessageController` | Removes a message by id |

`MessageController` keeps its data in a `Map` in memory, so creating, listing and
deleting work end to end without any database.

## 6. Project layout

```text
gorent/
├── pom.xml                       Maven build (Spring MVC + Thymeleaf only)
├── mvnw, mvnw.cmd, .mvn/         Maven wrapper
└── src/main/
    ├── java/com/gorent/gorent/
    │   ├── GorentApplication.java   Spring Boot entry point
    │   ├── web/                     page controllers (@Controller)
    │   │   ├── HomeController.java
    │   │   ├── InfoController.java
    │   │   └── DemoController.java
    │   └── api/                     REST controllers (@RestController)
    │       ├── StatusController.java
    │       ├── EchoController.java
    │       └── MessageController.java
    └── resources/
        ├── templates/               HTML pages (Thymeleaf)
        │   ├── home.html
        │   ├── info.html
        │   └── demo.html
        ├── static/                  served as-is
        │   └── js/app.js
        └── application.properties   app name and port
```

No `model`, `repository` or `service` packages at this stage — that design is kept
on the `domain-skeleton` branch for when the business logic is built.

## 7. Running the server

From the `gorent/` directory:

```bash
./mvnw spring-boot:run
```

The server starts on port 8080 (see `application.properties`). Open
<http://localhost:8080> for the pages, or call the API directly, e.g.:

```bash
curl http://localhost:8080/api/status
curl -X POST http://localhost:8080/api/messages \
     -H "Content-Type: application/json" -d '{"text":"hello"}'
```

Nothing to configure — there is no database to connect.

## 8. Glossary

| Term | Plain meaning |
| --- | --- |
| **Spring Boot** | The framework that wires the app together and runs an embedded web server. |
| **Spring MVC** | Maps HTTP requests to Java methods (controllers). |
| **`@Controller`** | Marks a page controller; its methods return a view (HTML) name. |
| **`@RestController`** | Marks a REST controller; its methods return data (JSON). |
| **Thymeleaf** | The template engine that turns an HTML template into a finished page. |
| **View / template** | An HTML file under `templates/` that a page controller renders. |
| **`@RequestBody`** | Binds an incoming JSON body to a Java object. |
| **Endpoint** | One URL + HTTP verb pair, e.g. `POST /api/messages`. |
| **In-memory** | Stored in the running program's memory, not a database; lost on restart. |
