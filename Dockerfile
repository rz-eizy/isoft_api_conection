# Etapa 1: Compilación del JAR con Maven y JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Descargar dependencias primero para aprovechar la caché de capas
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar el código fuente y compilar el JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Imagen final ligera con JRE 21 y usuario no root
FROM eclipse-temurin:21-jre
WORKDIR /app

# Crear grupo y usuario sin privilegios de root
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Variables de entorno requeridas
ENV APP_ENV=production
ENV APP_PORT=3001

# Copiar el JAR compilado desde la primera etapa y asignar permisos
COPY --from=builder /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

# Ejecutar la aplicación con usuario no root
USER appuser

# Exponer el puerto configurado
EXPOSE 3001

ENTRYPOINT ["java", "-jar", "app.jar"]