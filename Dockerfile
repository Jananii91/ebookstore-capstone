# =========================================================================
# Stage 1: Build the Spring Boot application using Maven
# =========================================================================
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

# Copy pom.xml and download dependencies (cached layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy full source code and package the application jar
COPY src ./src
RUN mvn clean package -DskipTests

# =========================================================================
# Stage 2: Lightweight production runner image
# =========================================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-root group and user for container security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy built executable jar from builder stage
COPY --from=builder /app/target/ebookstore-1.0.0.jar app.jar

# Expose port 8080 for web traffic
EXPOSE 8080

# Configure Spring Profile and JVM options
ENV JAVA_OPTS="-XX:+UseG1GC -XX:+UseStringDeduplication"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
