# Use a Gradle image with JDK 17 to build the app
FROM gradle:8.13-jdk17 AS build
COPY --chown=gradle:gradle . /app
WORKDIR /app
RUN gradle build --no-daemon -x test

# Use a lightweight JDK 17 base image to run the app
FROM eclipse-temurin:17-jdk
VOLUME /tmp
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]