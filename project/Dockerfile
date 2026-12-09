# 1. Java 25 환경에서 실행용 JAR 빌드
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src
# Windows 줄바꿈도 Linux에서 실행할 수 있도록 정리합니다.
RUN sed -i 's/\r$//' gradlew && sh gradlew --no-daemon --max-workers=2 bootJar -x test

# 2. 빌드 도구 없이 실행용 JAR만 배포
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar /app/app.jar
RUN mkdir -p /app/data /app/uploads/item && chown -R 10001:10001 /app
USER 10001:10001

# Render 시연: 시작할 때 예시 데이터를 등록하고 재시작하면 초기 상태로 돌아갑니다.
ENV SPRING_DATASOURCE_URL=jdbc:h2:mem:share-platform \
    APP_DEMO_DATA_ENABLED=true \
    SERVER_FORWARD_HEADERS_STRATEGY=framework \
    SPRING_H2_CONSOLE_ENABLED=false \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60.0 -Djava.awt.headless=true"

EXPOSE 10000
# Render가 제공하는 PORT를 사용하며, 없으면 10000번으로 실행합니다.
ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${PORT:-10000} -jar /app/app.jar"]
