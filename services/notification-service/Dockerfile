# Builder stage
FROM gradle:8.9.0-jdk21-alpine AS builder
WORKDIR /home/gradle/src
COPY . .
RUN gradle :services:notification-service:bootJar --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /home/gradle/src/services/notification-service/build/libs/notification-service-0.1.0.jar /app/app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","/app/app.jar"]

