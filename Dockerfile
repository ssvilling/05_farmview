FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/app.jar app.jar
EXPOSE 7070
CMD ["java", "-jar", "app.jar"]