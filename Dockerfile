# 1. Switched to Java 21 Runtime (JRE) for a smaller footprint
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# 2. Fixed path to point to Gradle's output folder
COPY build/libs/*-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]