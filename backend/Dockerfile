FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

RUN ./mvnw dependency:go-offline

RUN addgroup --system --gid 1001 spring && \
    adduser --system --gid 1001 spring

USER spring:spring

RUN ./mvnw package -DskipTests

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "target/certificate-generator-1.0.0.jar"]
