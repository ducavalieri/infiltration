# Estágio 1: build com Maven e JDK 25
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends git \
    && rm -rf /var/lib/apt/lists/*

RUN git clone --depth 1 https://github.com/ducavalieri/infiltration.git .
RUN mvn clean package -DskipTests

# Estágio 2: runtime enxuto com JRE 25
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/*.jar /app/app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar", "127.0.0.1", "4444"]