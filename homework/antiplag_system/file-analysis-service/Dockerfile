FROM gradle:8.7-jdk17 AS build
ENV JAVA_TOOL_OPTIONS="-Dhttps.protocols=TLSv1.2,TLSv1.1,TLSv1"
ENV GRADLE_OPTS="-Dhttps.protocols=TLSv1.2,TLSv1.1,TLSv1"
WORKDIR /workspace
COPY .. .
RUN gradle :file-analysis-service:bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/file-analysis-service/build/libs/file-analysis-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
