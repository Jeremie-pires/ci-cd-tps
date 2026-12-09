# Build stage: the full JDK and Maven, thrown away once the jar exists.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
# The pom alone first: the dependency layer stays cached until the pom changes.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# Runtime stage: a JRE and the self-contained jar, nothing else.
FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=build /app/target/demo-cicd-*.jar app.jar
USER 1000:1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
