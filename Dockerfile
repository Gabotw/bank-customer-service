# Imagen del microservicio customer-service
# Requiere el jar construido antes: mvn clean package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
