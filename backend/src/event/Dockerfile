FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace/event

COPY logging/ /workspace/logging/
COPY event/.mvn/ .mvn/
COPY event/mvnw event/pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY event/src/ src/
RUN --mount=type=cache,target=/root/.m2/repository ./mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /workspace/event/target/*.jar app.jar

ENV SERVER_PORT=8082
EXPOSE 8082
RUN install -d -o 10001 -g 10001 /app/data/logs /app/event-images
ENV EVENT_IMAGES_DIR=/app/event-images
ENV APP_LOG_DIR=/app/data/logs
USER 10001:10001

ENTRYPOINT ["java", "-jar", "app.jar"]
