
# Build stage
FROM maven:3.9-eclipse-temurin-27 AS build

WORKDIR /app

# Copy Maven configuration and source code
COPY pom.xml .
COPY src ./src

# Build Spring Boot executable JAR
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:27-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Start Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
