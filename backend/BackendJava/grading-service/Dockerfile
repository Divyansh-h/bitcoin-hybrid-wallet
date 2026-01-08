FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app

# Copy all pom.xml files first
COPY pom.xml .
COPY common/pom.xml common/
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY user-service/pom.xml user-service/
COPY grading-service/pom.xml grading-service/

# Install maven and download dependencies
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/* && \
    mvn dependency:go-offline -pl common,grading-service -am -DexcludeGroupIds=com.arcane || true

# Copy source code
COPY common/src common/src
COPY grading-service/src grading-service/src

# Build
RUN mvn package -pl common,grading-service -am -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN mkdir -p /app/uploads

COPY --from=builder /app/grading-service/target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
