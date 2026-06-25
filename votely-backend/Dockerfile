FROM maven:3.9.12-eclipse-temurin-25 AS build
COPY pom.xml /build/pom.xml
COPY src /build/src
WORKDIR /build/
RUN mvn package -DskipTests

FROM eclipse-temurin:25-jre
COPY --from=build /build/target/votely-backend-0.0.1-SNAPSHOT.jar /app/votely-backend.jar
WORKDIR /app/
EXPOSE 8080
ENV DB_HOST=db
ENTRYPOINT ["java", "-jar", "votely-backend.jar"]