FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .

# Force Maven to recheck cached misses while resolving the parent and imported BOMs.
RUN mvn -B -U validate || (sleep 5 && mvn -B -U validate) || (sleep 15 && mvn -B -U validate)

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]