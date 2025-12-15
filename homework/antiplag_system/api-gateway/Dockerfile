FROM gradle:8.7-jdk17 AS build
ENV JAVA_TOOL_OPTIONS="-Dhttps.protocols=TLSv1.2,TLSv1.1,TLSv1"
ENV GRADLE_OPTS="-Dhttps.protocols=TLSv1.2,TLSv1.1,TLSv1"
WORKDIR /workspace
COPY .. .
RUN gradle :api-gateway:bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/api-gateway/build/libs/api-gateway-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
