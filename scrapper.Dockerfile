FROM eclipse-temurin:25-jdk

WORKDIR /app

COPY scrapper/target/scrapper*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
