# ==========================================
# Build Stage
# ==========================================
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /workspace

COPY backend/gradlew .
COPY backend/gradle gradle
COPY backend/build.gradle* backend/settings.gradle* ./

RUN chmod +x gradlew && ./gradlew dependencies --no-daemon

COPY backend/src src
RUN ./gradlew bootJar -x test --no-daemon

# ==========================================
# Runtime Stage
# ==========================================

FROM eclipse-temurin:21-jre-alpine
LABEL authors="dvjmca"

WORKDIR /app

RUN addgroup -S planora \
    && adduser -S -G planora planora

COPY --from=build --chown=planora:planora /workspace/build/libs/planora-backend.jar app.jar

USER planora

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
