# Use Maven image for build
FROM maven:3.9.9-eclipse-temurin-21 AS build

# Set work directory
WORKDIR /app

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src
COPY .env .env

# Build the JAR file
RUN mvn clean package -DskipTests

# Use a smaller JDK runtime image
FROM eclipse-temurin:21-jdk
WORKDIR /app

# Copy compiled JAR from build stage
COPY --from=build /app/target/*.jar app.jar
COPY .env .env

# Run the application
CMD [ "java", "-jar", "app.jar" ]