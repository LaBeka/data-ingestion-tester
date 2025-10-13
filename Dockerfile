FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
# Package the application (skip tests for speed)
RUN mvn clean package -DskipTests

# ---------- 2. Runtime stage ----------
FROM eclipse-temurin:21-jdk-jammy

WORKDIR /data-quality
EXPOSE 8090

# Copy built JAR from builder stage
COPY --from=builder /data-quality/target/*.jar data-quality.jar

# Set active profile to docker (optional)
ENV SPRING_PROFILES_ACTIVE=docker

# Run the jar
ENTRYPOINT ["java","-jar","data-quality-platform.jar"]
