FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY . .
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/gorent-0.0.1-SNAPSHOT.jar app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN sed -i 's/\r$//' docker-entrypoint.sh && chmod +x docker-entrypoint.sh && touch .env && mkdir -p /app/uploads
ENV SPRING_PROFILES_ACTIVE=cloud \
    APP_UPLOAD_DIR=/app/uploads \
    DB_USERNAME=unused \
    DB_PASSWORD=unused \
    MAIL_USERNAME=noreply@example.com \
    MAIL_PASSWORD=unused
ENTRYPOINT ["./docker-entrypoint.sh"]
