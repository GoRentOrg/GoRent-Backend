# Build & Run

## Prerequisites

- **JDK 21** or newer (`java -version` to check)
- **Maven 3.9+** (`mvn -version`)
- A reachable **MySQL 9.x** instance (see [Configuration](CONFIGURATION.md))

## Common commands

Run all commands from the `backend/` directory.

| Command                 | What it does                                  |
| ----------------------- | --------------------------------------------- |
| `mvn clean compile`     | Compile the sources                           |
| `mvn test`              | Run the test suite                            |
| `mvn clean verify`      | Compile, run tests, and package              |
| `mvn spring-boot:run`   | Start the application locally                 |
| `mvn clean package`     | Produce the runnable JAR in `target/`         |

## Running the application

With the database configured and reachable:

```bash
mvn spring-boot:run
```

Or run the packaged JAR:

```bash
mvn clean package
java -jar target/gorent-backend-0.1.0-SNAPSHOT.jar
```

The service listens on port `8080` by default. See
[Configuration](CONFIGURATION.md) to change the port or the datasource.

> **Note:** the application expects a valid MySQL connection on startup. Set the
> database credentials as described in [Configuration](CONFIGURATION.md) before
> running.
