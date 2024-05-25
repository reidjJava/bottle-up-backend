FROM openjdk:21-jdk-slim

ENV GRADLE_VERSION=7.5.1
RUN apt-get update && apt-get install -y \
    wget \
    unzip \
    curl \
    postgresql \
    postgresql-contrib \
    && wget https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip \
    && unzip gradle-${GRADLE_VERSION}-bin.zip -d /opt \
    && ln -s /opt/gradle-${GRADLE_VERSION} /opt/gradle \
    && rm gradle-${GRADLE_VERSION}-bin.zip \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*

ENV GRADLE_HOME=/opt/gradle
ENV PATH=${GRADLE_HOME}/bin:${PATH}

USER postgres
RUN /etc/init.d/postgresql start && \
    psql --command "CREATE USER bottleup WITH SUPERUSER PASSWORD 'bottleup';" && \
    createdb -O bottleup bottleup

USER root

WORKDIR /app

COPY . /app

RUN gradle build -x test --no-daemon

COPY src/main/resources/application.yml /app/src/main/resources/application.yml

CMD service postgresql start && java -jar build/libs/bottle-up-backend-0.0.1-SNAPSHOT.jar
