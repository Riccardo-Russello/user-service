FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /build

COPY pom.xml .
COPY src/ src/
RUN mvn -B -pl :user-service-delivery -am -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/src/main/java/it/russello/contocorrente/delivery/target/user-service-delivery-0.0.1-SNAPSHOT.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]