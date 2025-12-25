# Build stage using Maven image (contains mvn)
FROM maven:3.9.4-eclipse-temurin-17 AS build

WORKDIR /app

# copy maven wrapper if your project uses it (optional)
# COPY apps/backend/mvnw ./
# COPY apps/backend/.mvn ./.mvn

# copy only pom first to leverage cache for dependencies
COPY apps/backend/pom.xml ./

# copy source
COPY apps/backend/src ./src

# If you use additional resources (application.properties under resources), they are in src already.
# Build the jar (skip tests for faster builds; remove -DskipTests to run tests)
RUN mvn -B -f pom.xml clean package -DskipTests

# Runtime stage
FROM openjdk:17-jdk-slim

WORKDIR /app

# copy the fat jar from the build stage
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
