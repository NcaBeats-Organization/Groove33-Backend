FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -q -B dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -DskipTests package

FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S groove33 && adduser -S groove33 -G groove33
WORKDIR /app
COPY --from=build /app/target/groove33-backend-*.jar app.jar
RUN chown -R groove33:groove33 /app
USER groove33
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=5 \
  CMD sh -c 'wget -q -O - "http://127.0.0.1:${PORT:-8080}/actuator/health" || exit 1'

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+UseContainerSupport", "-jar", "app.jar"]
