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
    mvn dependency:go-offline -pl common,auth-service -am -DexcludeGroupIds=com.arcane || true

# Copy source code
COPY common/src common/src
COPY auth-service/src auth-service/src

# Build
RUN mvn package -pl common,auth-service -am -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /app/auth-service/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
