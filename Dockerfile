# Etapa 1: build do JAR com Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

# Etapa 2: imagem final só com o Java e o JAR
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/monitoramento-maquinas.jar app.jar
# A Railway define a variável PORT; a aplicação lê em server.port=${PORT:8080}
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
