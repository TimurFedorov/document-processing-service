FROM eclipse-temurin:21-jre-noble AS builder
WORKDIR /builder
ARG JAR_FILE=@project.build.finalName@.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:21-jre-noble
LABEL org.opencontainers.image.authors="tfedorov"
RUN locale-gen ru_RU.UTF-8 && update-locale LANG=ru_RU.UTF-8

WORKDIR /opt/document-processing-service
COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./

ENTRYPOINT ["java", "-jar", "application.jar"]
