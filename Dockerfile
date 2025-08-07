FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/auth_service-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]