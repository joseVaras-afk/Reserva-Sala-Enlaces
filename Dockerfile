# Etapa 1: Compilar con Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Imagen final solo con Java
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/computacion-1.0.0.jar app.jar

EXPOSE 8080

# Script de inicio que convierte DATABASE_URL de postgres:// a jdbc:postgresql://
ENTRYPOINT ["sh", "-c", "\
  if [ -n \"$DATABASE_URL\" ]; then \
    export JDBC_DATABASE_URL=$(echo $DATABASE_URL | sed 's|postgres://\\([^:]*\\):\\([^@]*\\)@\\(.*\\)|jdbc:postgresql://\\3?user=\\1\\&password=\\2|'); \
    export SPRING_DATASOURCE_URL=$JDBC_DATABASE_URL; \
    export SPRING_DATASOURCE_USERNAME=$(echo $DATABASE_URL | sed 's|postgres://\\([^:]*\\):.*|\\1|'); \
    export SPRING_DATASOURCE_PASSWORD=$(echo $DATABASE_URL | sed 's|postgres://[^:]*:\\([^@]*\\)@.*|\\1|'); \
  fi; \
  java -jar app.jar"]
