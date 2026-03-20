# Etapa 1: Compilar con Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Imagen final con Java + Python3 para parsear la URL de DB
FROM eclipse-temurin:17-jre-alpine
RUN apk add --no-cache python3

WORKDIR /app
COPY --from=build /app/target/computacion-1.0.0.jar app.jar
COPY entrypoint.sh entrypoint.sh
RUN chmod +x entrypoint.sh

EXPOSE 8080

ENTRYPOINT ["/app/entrypoint.sh"]
