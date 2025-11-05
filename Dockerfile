# Use an official OpenJDK image as base
FROM eclipse-temurin:21-jdk-jammy
# Set working directory inside container
WORKDIR /app
COPY src/main/resources/application.properties /app/resources/application.properties

# Copy the JAR file from target directory to the container
COPY target/interview-scheduler-gateway-0.0.1-SNAPSHOT.jar app.jar

# Expose the port Eureka runs on
EXPOSE 8765

# Run the jar file
ENTRYPOINT ["java", "-jar", "app.jar"]
