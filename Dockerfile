# ---- Etapa de build: compila o projeto com Maven ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Etapa de execução: só a JRE + o jar final (imagem final bem menor) ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/eventos-esports.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "--enable-native-access=ALL-UNNAMED", "-jar", "app.jar"]
