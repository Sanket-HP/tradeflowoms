# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build package, skipping tests during build for speed
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copy compiled jar from builder stage
COPY --from=build /app/target/tradeflow-oms-1.0.0.jar app.jar

# Expose HTTP port for API and FIX Simulator Acceptor port
EXPOSE 8080
EXPOSE 9876

# Set environment defaults
ENV DB_HOST=postgres
ENV DB_PORT=5432
ENV DB_NAME=tradeflow_db
ENV DB_USER=tradeflow_user
ENV DB_PASS=tradeflow_pass

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
