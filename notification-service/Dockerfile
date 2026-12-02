# syntax=docker/dockerfile:1
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle ./gradle
COPY shared-contracts ./shared-contracts
COPY security-common ./security-common
COPY notification-service ./notification-service
RUN --mount=type=cache,id=poster-gradle-cache,target=/root/.gradle,sharing=locked \
    chmod +x ./gradlew && ./gradlew :notification-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=builder /app/notification-service/build/libs/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
