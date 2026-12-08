FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace/api

COPY logging/ /workspace/logging/
COPY api/.mvn/ .mvn/
COPY api/mvnw api/pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY api/src/ src/
RUN --mount=type=cache,target=/root/.m2/repository ./mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /workspace/api/target/*.jar app.jar

ENV SERVER_PORT=8180
EXPOSE 8180
RUN install -d -o 10001 -g 10001 /app/data/logs
ENV APP_LOG_DIR=/app/data/logs
USER 10001:10001

ENTRYPOINT ["java", "-jar", "app.jar"]
