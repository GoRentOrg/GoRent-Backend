#!/usr/bin/env bash
# GoRent - run the whole site on your own computer. No database, email account or secrets needed.
# Needs Java 25 (JDK). Verification codes are printed in this terminal.
cd "$(dirname "$0")/gorent" || exit 1
command -v java >/dev/null || { echo "Java 25 not found. Install the Temurin 25 JDK from https://adoptium.net"; exit 1; }
echo "Starting GoRent at http://localhost:8080 (use --server.port=N via SERVER_PORT if busy)  (demo login: ahmed_riyadh / Demo@1234)"
echo "Email codes appear below. Press Ctrl+C to stop."
(sleep 30; (xdg-open http://localhost:8080 || open http://localhost:8080) >/dev/null 2>&1) &
./mvnw spring-boot:run -Dspring-boot.run.profiles=mock,standalone
