FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src/ src/
RUN mvn -B -ntp clean package
CMD ["mvn", "-B", "-ntp", "test"]

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
COPY --from=build /workspace/target/time-tracker-1.1.0.jar /app/tracker.jar
USER 10001:10001
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "/app/tracker.jar"]
