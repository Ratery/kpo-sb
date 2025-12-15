FROM gradle:8.7-jdk17 AS build
ENV JAVA_TOOL_OPTIONS="-Dhttps.protocols=TLSv1.2,TLSv1.1,TLSv1"
ENV GRADLE_OPTS="-Dhttps.protocols=TLSv1.2,TLSv1.1,TLSv1"
WORKDIR /workspace
COPY .. .
RUN gradle :file-storage-service:bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/file-storage-service/build/libs/file-storage-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
