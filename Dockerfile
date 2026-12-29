# Multi-stage build tuned for Render Free Tier (512 MB RAM, 0.1 vCPU)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/skillgap-twin-ai-0.1.0-SNAPSHOT.jar app.jar

EXPOSE 8090
ENTRYPOINT ["sh", "-c", "exec java -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xmx280m -XX:MaxMetaspaceSize=128m -Xss512k -Dserver.address=0.0.0.0 -Dserver.port=${PORT:-8090} -Dspring.profiles.active=prod -jar app.jar"]
