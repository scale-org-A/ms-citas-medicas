FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/ms-citas-medicas-0.0.1-SNAPSHOT.jar app.jar
COPY src/main/resources/wallet wallet

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
