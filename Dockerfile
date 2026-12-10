# Etapa 1: Compilación usando Java 21 y el Maven Wrapper del proyecto
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copiar el Maven Wrapper y pom.xml para descargar dependencias en caché
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copiar el código fuente y empaquetar el .jar omitiendo tests
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# Etapa 2: Imagen ligera para ejecutar la aplicación (ideal para los 512 MB de Render Free)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
