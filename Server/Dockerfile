FROM openjdk:21-slim

# This of course assumes that the jar file has been built (e.g., using 
# gradle). This can be done in several ways:
#
# - manually before building the Docker image,
# - letting gradle call docker build after building the jar,
# - using a multi stage Dockerfile,
# - or, as we're doing here, by letting the CI/CD pipeline
#   build the jar before.

COPY Server/build/libs/spring-template-0.0.1-SNAPSHOT.jar /app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app.jar"]
