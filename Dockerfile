FROM maven:3.9.11-amazoncorretto-24-al2023 AS builder
ENV TZ=Asia/Bangkok
WORKDIR /app

COPY pom.xml ./
RUN mvn dependency:go-offline -B
COPY src ./src/

ARG JAVA_VERSION=0.0.1-SNAPSHOT
RUN mvn clean package -DskipTests -Dapp.version=${JAVA_VERSION}


FROM openjdk:26-ea-jdk-slim-bookworm
ENV TZ=Asia/Bangkok
WORKDIR /app

RUN apt update && apt install -y iputils-ping telnet && rm -rf /var/lib/apt/lists/*
COPY .env ./
COPY --from=builder /app/target/load-balance-api-*.jar app.jar

ENTRYPOINT ["java","-jar","app.jar"]
