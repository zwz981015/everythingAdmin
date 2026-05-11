# 构建阶段
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# 复制 pom.xml 和源码
COPY pom.xml .
COPY everything-common/pom.xml everything-common/
COPY everything-system/pom.xml everything-system/

# 下载依赖（利用 Maven 缓存）
RUN mvn dependency:go-offline -pl everything-system -am

# 复制源码并构建
COPY everything-common/src everything-common/src
COPY everything-system/src everything-system/src

RUN mvn clean package -pl everything-system -am -DskipTests

# 运行阶段
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# 创建非 root 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# 复制构建产物
COPY --from=builder /app/everything-system/target/*.jar app.jar

# 设置文件权限
RUN chown -R appuser:appgroup /app

USER appuser

# 环境变量占位符（运行时必须设置）
ENV JWT_SECRET= \
    SPRING_DATASOURCE_URL= \
    SPRING_DATASOURCE_USERNAME= \
    SPRING_DATASOURCE_PASSWORD= \
    SPRING_DATA_REDIS_HOST= \
    SPRING_DATA_REDIS_PORT=6379

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8088/api/dashboard/stats || exit 1

EXPOSE 8088

ENTRYPOINT ["java", "-jar", "-Xms256m", "-Xmx512m", "/app/app.jar"]
