# Paso 1: Compilar la aplicación (Usamos Gradle 8.7 con Java 21)
FROM gradle:8.7-jdk21 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src

# Agregamos "-x test" para que no corra los tests en el deploy y no consuma recursos de más
RUN gradle bootJar -x test --no-daemon

# Paso 2: Ejecutar la aplicación
FROM eclipse-temurin:21-jre-jammy
EXPOSE 9000

COPY --from=build /home/gradle/src/build/libs/*.jar /app.jar

ENTRYPOINT ["java", "-jar", "/app.jar"]