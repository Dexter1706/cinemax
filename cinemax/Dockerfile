# ---------- Etapa 1: compilar el JAR con Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---------- Etapa 2: imagen liviana para ejecutar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=America/Bogota
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# Memoria ajustada al plan gratis de Render (512 MB)
ENTRYPOINT ["sh", "-c", "java -Xmx300m -Xss512k -XX:+UseSerialGC -Duser.timezone=America/Bogota -jar app.jar"]
