FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src src
RUN mvn -q -DskipTests package
# Reuse the Java 21 image already available in the local Docker cache. The
# build image also contains the same Java runtime and keeps local Demo startup
# independent of an external registry proxy.
FROM maven:3.9-eclipse-temurin-21
WORKDIR /app
COPY --from=build /app/target/lottery-admin-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
