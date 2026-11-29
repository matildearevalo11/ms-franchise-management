FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle gradle.properties lombok.config ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew --no-daemon --version
COPY domain domain
COPY infrastructure infrastructure
COPY applications applications
RUN ./gradlew --no-daemon :app-service:bootJar -x test

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build /workspace/applications/app-service/build/libs/ms-franchise-management.jar ms-franchise-management.jar
RUN chown -R appuser:appgroup /app
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -XX:+HeapDumpOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom"
USER appuser
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT [ "/bin/sh", "-c", "exec java $JAVA_OPTS -jar /app/ms-franchise-management.jar" ]
