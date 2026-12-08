FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /opt/app

# First build the app
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN --mount=type=cache,target=/root/.m2 ./mvnw --batch-mode dependency:go-offline
COPY ./src ./src
RUN --mount=type=cache,target=/root/.m2 ./mvnw --batch-mode package -DskipTests \
    && mv target/*.jar target/app.jar

# Runtime stage (JRE only, smaller & more secure)
FROM eclipse-temurin:25-jre-alpine AS runner

WORKDIR /opt/app
# Create a non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder --chown=appuser:appgroup /opt/app/target/app.jar /opt/app/app.jar

USER appuser

# Allow H2 console connections from the host browser into the container
ENV SPRING_H2_CONSOLE_SETTINGS_WEB_ALLOW_OTHERS=true
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/opt/app/app.jar" ]
