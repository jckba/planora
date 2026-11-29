# ==========================================
# Stage 1 - Extract Spring Boot layers
# ==========================================
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /workspace

COPY backend/build/libs/planora-backend.jar application.jar

RUN java -Djarmode=tools -jar application.jar \
    extract --layers --destination extracted

# ==========================================
# Stage 2 - Runtime
# ==========================================
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL authors="dvjmca"

WORKDIR /app

RUN addgroup -S planora \
    && adduser -S -G planora planora

COPY --from=builder --chown=planora:planora \
    /workspace/extracted/dependencies/ ./

COPY --from=builder --chown=planora:planora \
    /workspace/extracted/spring-boot-loader/ ./

COPY --from=builder --chown=planora:planora \
    /workspace/extracted/snapshot-dependencies/ ./

COPY --from=builder --chown=planora:planora \
    /workspace/extracted/application/ ./

USER planora

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/application.jar"]
