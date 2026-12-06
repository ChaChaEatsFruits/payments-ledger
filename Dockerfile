# Build stage: full JDK + Maven wrapper, produces the runnable jar
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
# Source is copied after dependencies so code changes don't re-download them (layer caching)
COPY src src
RUN ./mvnw -B -q package -DskipTests

# Run stage: only a JRE and the jar, no compiler or build tools
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
