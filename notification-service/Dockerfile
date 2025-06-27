FROM eclipse-temurin:21-jdk AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn package -DskipTests -f pom.xml

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN addgroup --system clearing && adduser --system --ingroup clearing clearing
USER clearing
COPY --from=builder /build/target/*.jar app.jar
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
