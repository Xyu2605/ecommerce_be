FROM eclipse-temurin:23-jdk

WORKDIR /app

ENV TZ=Asia/Ho_Chi_Minh 

COPY target/ecommerce_be-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]