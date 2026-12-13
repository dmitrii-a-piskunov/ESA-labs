FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B package

WORKDIR /opt
RUN curl -fsSLo glassfish.zip https://repo.maven.apache.org/maven2/org/glassfish/main/distributions/glassfish/8.0.5/glassfish-8.0.5.zip \
    && jar xf glassfish.zip \
    && chmod +x glassfish8/bin/asadmin glassfish8/glassfish/bin/asadmin \
    && curl -fsSLo glassfish8/glassfish/domains/domain1/lib/postgresql-42.7.15.jar \
        https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar

FROM eclipse-temurin:25-jdk
COPY --from=build /opt/glassfish8 /opt/glassfish8
COPY --from=build /build/target/task-tracker-0.1.0-SNAPSHOT.war /opt/task-tracker.war
COPY docker/start-glassfish.sh /opt/start-glassfish.sh
RUN sed -i 's/\r$//' /opt/start-glassfish.sh
EXPOSE 8080
ENTRYPOINT ["sh", "/opt/start-glassfish.sh"]
