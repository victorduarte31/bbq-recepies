# ====== Stage 1: build ======
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# cache de dependências
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ====== Stage 2: runtime ======
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app app

COPY --from=build /workspace/target/quarkus-app/lib/      ./lib/
COPY --from=build /workspace/target/quarkus-app/*.jar     ./
COPY --from=build /workspace/target/quarkus-app/app/      ./app/
COPY --from=build /workspace/target/quarkus-app/quarkus/  ./quarkus/

RUN chown -R app:app /app
USER app

EXPOSE 8080

ENV JAVA_OPTS_APPEND="-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS_APPEND -jar quarkus-run.jar"]
