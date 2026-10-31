# Configuration

All settings live in `src/main/resources/application.properties`. Secrets are
read from environment variables so they never need to be committed.

## Environment variables

| Variable             | Description                        | Default      |
| -------------------- | ---------------------------------- | ------------ |
| `GORENT_DB_USER`     | MySQL username                     | `gorent`     |
| `GORENT_DB_PASSWORD` | MySQL password                     | `change-me`  |

Example:

```bash
export GORENT_DB_USER=gorent
export GORENT_DB_PASSWORD=your-strong-password
mvn spring-boot:run
```

## Key properties

| Property                              | Purpose                                   | Default |
| ------------------------------------- | ----------------------------------------- | ------- |
| `server.port`                         | HTTP port the service listens on          | `8080`  |
| `spring.datasource.url`               | JDBC URL for the MySQL database            | local   |
| `spring.jpa.hibernate.ddl-auto`       | Schema handling (`validate` recommended)   | `validate` |
| `gorent.rent-request.lifespan-days`   | Days a rent request stays valid            | `7`     |
| `gorent.return-request.lifespan-days` | Days a return request stays valid          | `7`     |
| `gorent.otp.length`                   | One-time passcode length                   | `6`     |
| `gorent.otp.ttl-seconds`              | One-time passcode lifetime in seconds      | `300`   |

## Database

- Target engine is **MySQL 9.x**, hosted locally in the region of operation.
- `ddl-auto` is set to `validate`: the schema is managed separately (by the
  database team) and the application only checks that it matches the entities.
  It does not create or alter tables on startup.

## Security notes

- Never commit real credentials. Keep local overrides in an untracked
  `application-local.properties` (already ignored by Git).
- Passwords are hashed with Argon2id; no plaintext password is ever stored.
