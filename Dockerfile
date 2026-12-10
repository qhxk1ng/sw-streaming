FROM maven:3.9-eclipse-temurin-23 AS builder
WORKDIR /build/server
COPY server/pom.xml .
RUN mvn -B dependency:go-offline || true
COPY server/src ./src
RUN mvn -B -DskipTests package \
    && mvn -B dependency:copy-dependencies -DincludeArtifactIds=spring-security-crypto,jbcrypt -DoutputDirectory=/build/deps

FROM eclipse-temurin:23-jre
WORKDIR /app/red5-server
COPY red5-server /app/red5-server
COPY --from=builder /build/server/target/swms-server-0.7.jar /app/red5-server/plugins/swms-server-0.7.jar
COPY --from=builder /build/deps/*.jar /app/red5-server/lib/
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh /app/red5-server/red5.sh

EXPOSE 5080 1935 8088
CMD ["/usr/local/bin/docker-entrypoint.sh"]
