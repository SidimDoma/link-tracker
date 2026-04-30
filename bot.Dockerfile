FROM eclipse-temurin:25-jdk

WORKDIR /app

COPY bot/target/bot*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
