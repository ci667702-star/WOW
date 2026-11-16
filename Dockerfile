FROM gradle:9.7.1-jdk21 AS build
WORKDIR /workspace
COPY . .
RUN gradle bootJar --no-daemon && \
    mkdir -p /out && \
    find build/libs -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' -exec cp {} /out/app.jar \;
RUN echo "90a6f1a7978a1b1b096dca6c57511ca48d3b8cf052f8e704baf358f34ea2f21b  docker/rds/global-bundle.pem" | sha256sum -c - && \
    java docker/rds/BuildTruststore.java docker/rds/global-bundle.pem /out/rds-truststore.p12 rds-truststore

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Seoul
RUN groupadd --system --gid 10001 app && \
    useradd --system --uid 10001 --gid app --home-dir /app app && \
    mkdir -p /app/uploads && chown -R app:app /app
COPY --from=build --chown=app:app /out/app.jar /app/app.jar
COPY --from=build --chown=app:app /out/rds-truststore.p12 /app/rds-truststore.p12
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Asia/Seoul", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
