# Builder stage
FROM gradle:8.9.0-jdk21-alpine AS builder
WORKDIR /home/gradle/src
COPY . .
RUN gradle :services:read-model-service:bootJar --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /home/gradle/src/services/read-model-service/build/libs/read-model-service-0.1.0.jar /app/app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]

