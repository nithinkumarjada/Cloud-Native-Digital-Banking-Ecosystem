ARG SERVICE_NAME
FROM eclipse-temurin:17-jre
WORKDIR /app
ARG SERVICE_NAME
COPY ${SERVICE_NAME}/target/${SERVICE_NAME}-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
