FROM eclipse-temurin:11-jre AS downloader

ARG DATOMIC_VERSION=1.0.7075
ARG DATOMIC_USER
ARG DATOMIC_PASSWORD

RUN apt-get update && apt-get install -y curl unzip && rm -rf /var/lib/apt/lists/*

RUN curl -f -u "${DATOMIC_USER}:${DATOMIC_PASSWORD}" \
    "https://my.datomic.com/repo/com/datomic/datomic-pro/${DATOMIC_VERSION}/datomic-pro-${DATOMIC_VERSION}.zip" \
    -o /tmp/datomic-pro.zip && \
    unzip /tmp/datomic-pro.zip -d /opt && \
    mv /opt/datomic-pro-${DATOMIC_VERSION} /opt/datomic


FROM eclipse-temurin:11-jre

RUN apt-get update && apt-get install -y netcat-openbsd postgresql-client && rm -rf /var/lib/apt/lists/*

WORKDIR /opt/datomic

COPY --from=downloader /opt/datomic .
COPY transactor.properties .
COPY entrypoint.sh .
RUN chmod +x entrypoint.sh

EXPOSE 4334 4335

ENTRYPOINT ["./entrypoint.sh"]
