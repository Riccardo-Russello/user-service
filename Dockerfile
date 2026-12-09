FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /build

COPY pom.xml .
COPY domain/pom.xml domain/pom.xml
COPY adapter/pom.xml adapter/pom.xml
COPY delivery/pom.xml delivery/pom.xml
COPY domain/src domain/src
COPY adapter/src adapter/src
COPY delivery/src delivery/src
RUN mvn -B -pl delivery -am -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/delivery/target/user-service-delivery-0.0.1-SNAPSHOT.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]