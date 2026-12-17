FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY common common
COPY gateway gateway
COPY identity-service identity-service
COPY product-service product-service
COPY inventory-service inventory-service
COPY trade-service trade-service
COPY promotion-service promotion-service
COPY aftersale-service aftersale-service
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG SERVICE=gateway
COPY --from=build /app/${SERVICE}/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]