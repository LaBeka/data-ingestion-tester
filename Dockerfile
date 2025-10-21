FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# ---------- 2. Runtime stage ----------
FROM eclipse-temurin:21-jdk-jammy

WORKDIR /data-quality
EXPOSE 8090

COPY --from=builder /app/target/data-quality-0.0.1-SNAPSHOT.jar app.jar

ENV SPRING_PROFILES_ACTIVE=docker

ENTRYPOINT ["java", "-jar", "app.jar"]
