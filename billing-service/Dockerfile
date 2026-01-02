FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Second stage: Run the application
# FROM openjdk:21-jdk-slim AS runner
# FROM bellsoft/liberica-jre:21-alpine AS runner
FROM eclipse-temurin:21-jre-jammy AS runner
WORKDIR /app
# Create non-root user
RUN addgroup --system app && adduser --system --group app
USER app

COPY --from=build ./app/target/billing-service-0.0.1-SNAPSHOT.jar ./app.jar

EXPOSE 4001
EXPOSE 9001

# JVM tuning for production
ENTRYPOINT ["java", "-Xms512m", "-Xmx1024m", "-jar", "app.jar"]
