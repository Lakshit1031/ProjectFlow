# syntax=docker/dockerfile:1
ARG JDK_IMAGE=eclipse-temurin:27-jdk
FROM node:22-alpine AS web
WORKDIR /build/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM ${JDK_IMAGE} AS build
WORKDIR /build
COPY . .
COPY --from=web /build/apigateway/src/main/resources/static/ apigateway/src/main/resources/static/
RUN chmod +x mvnw && sh mvnw -B -DskipTests package

FROM ${JDK_IMAGE} AS runtime
ARG MODULE
WORKDIR /app
RUN groupadd -r projectflow && useradd -r -g projectflow projectflow
COPY --from=build /build/${MODULE}/target/${MODULE}-0.0.1-SNAPSHOT.jar /app/app.jar
USER projectflow
ENTRYPOINT ["java","-jar","/app/app.jar"]
