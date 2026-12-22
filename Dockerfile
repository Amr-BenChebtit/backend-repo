# Stage 1 : compilation et tests avec Maven
FROM maven:3.10-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp clean verify

# Stage 2 : image finale, avec seulement le JRE et le jar
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/target/backend.jar app.jar
RUN adduser -D appuser
USER appuser
ARG APP_VERSION=dev
ENV APP_VERSION=$APP_VERSION
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx128m", "-jar", "app.jar"]
