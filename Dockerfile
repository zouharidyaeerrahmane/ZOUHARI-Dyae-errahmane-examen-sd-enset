# Dockerfile generique multi-stage pour tous les micro-services Spring Boot.
# Usage : docker build --build-arg MODULE=beneficiary-service -t banking/beneficiary-service .
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# 1. Copie des POM pour beneficier du cache Maven
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY discovery-service/pom.xml discovery-service/pom.xml
COPY config-service/pom.xml config-service/pom.xml
COPY gateway-service/pom.xml gateway-service/pom.xml
COPY beneficiary-service/pom.xml beneficiary-service/pom.xml
COPY transfer-service/pom.xml transfer-service/pom.xml
COPY chatbot-service/pom.xml chatbot-service/pom.xml
RUN mvn -B -q -DskipTests dependency:go-offline

# 2. Compilation du module cible et de ses dependances
COPY . .
ARG MODULE=beneficiary-service
RUN mvn -B -q -pl ${MODULE} -am -DskipTests package

# 3. Image d'execution minimale
FROM eclipse-temurin:17-jre-alpine
ARG MODULE=beneficiary-service
RUN addgroup -S banking && adduser -S banking -G banking
WORKDIR /app
COPY --from=build /workspace/${MODULE}/target/*.jar /app/app.jar
RUN chown -R banking:banking /app
USER banking
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC"
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=5 \
  CMD wget -qO- http://localhost:${SERVER_PORT:-8080}/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
