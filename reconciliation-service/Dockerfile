FROM eclipse-temurin:21-jre
WORKDIR /app
RUN addgroup --system clearing && adduser --system --ingroup clearing clearing
USER clearing
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
