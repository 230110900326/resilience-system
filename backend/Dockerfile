# 云部署（Render 等容器平台）：多阶段构建，产物为可执行 jar
# 本地构建镜像：docker build -t resilience-backend ./backend
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# 先拉依赖，利用层缓存加速后续构建
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Render 等平台会注入 PORT；数据目录放 /tmp 保证容器内可写
ENV H2_DATA_DIR=/tmp/resilience-data
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
