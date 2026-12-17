FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /opt
COPY --from=build /build/target/task-tracker-spring-0.1.0-SNAPSHOT.jar /opt/app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/opt/app.jar"]
