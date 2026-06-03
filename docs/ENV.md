# Environment Variables

<!-- AUTO-GENERATED -->
> Generated from `everything-admin/.env.example` and `docker/docker-compose.yml`

## Backend Configuration

### JWT

| Variable | Required | Description | Example |
|----------|----------|-------------|---------|
| `JWT_SECRET` | Yes | JWT signing key (min 32 characters) | `your-super-secret-jwt-key-at-least-32-chars` |
| `JWT_EXPIRATION` | No | Token expiration in ms (default: 86400000 = 24h) | `86400000` |

### 文件上传

| Variable | 必填 | 说明 | 默认值 |
|----------|------|------|--------|
| `FILE_UPLOAD_PATH` | 否 | 本地文件上传目录 | `./uploads` |

### 对象存储（RustFS）

> 对象存储凭据存储在数据库 `sys_config` 表中，通过 `ConfigService` 读取，**不使用环境变量**。
> 在管理后台「系统配置」页面中管理这些配置，修改后立即生效，无需重启。

| 配置键 | 说明 |
|--------|------|
| `rustfs.endpoint` | S3 兼容端点 URL |
| `rustfs.access-key` | S3 访问密钥 |
| `rustfs.secret-key` | S3 秘密密钥 |
| `rustfs.bucket` | S3 存储桶名称 |
| `rustfs.region` | S3 区域 |

### Database (MySQL 8.0)

| Variable | Required | Description | Default |
|----------|----------|-------------|---------|
| `DB_USERNAME` | 否 | MySQL 用户名 | `root` |
| `DB_PASSWORD` | 否 | MySQL 密码 | `root` |

> JDBC URL 硬编码在 `application.yml` 中（`jdbc:mysql://localhost:3306/everything_admin`）。
> 如需修改，请编辑 `application.yml` 中的 `spring.datasource.url`。

### Redis 7

| Variable | Required | Description | Default |
|----------|----------|-------------|---------|
| `REDIS_HOST` | 是 | Redis 地址 | `localhost` |
| `REDIS_PORT` | 是 | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | 否 | Redis 密码（空 = 无认证） | *(空)* |

## Spring Profiles

| Profile | 激活方式 | 说明 |
|---------|----------|------|
| `default` | 默认激活 | 开发环境 — Swagger 开启、Actuator 暴露 health/info/metrics、debug 日志 |
| `prod` | `--spring.profiles.active=prod` | 生产环境 — Swagger 关闭、仅暴露 health、info 级别日志 |

### 生产环境（application-prod.yml）

```bash
# 以生产模式启动
java -jar everything-system-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

| 配置项 | 开发（默认） | 生产（prod） |
|--------|-------------|-------------|
| Swagger UI | 启用 (`/api/swagger-ui.html`) | 禁用 |
| Actuator 端点 | `health, info, metrics` | 仅 `health` |
| Actuator 详情 | `when_authorized` | `never` |
| 日志级别 | `debug` | `info` |

## Docker 服务

`docker/docker-compose.yml` 定义了以下服务：

| 服务 | 镜像 | 端口 | 凭据 |
|------|------|------|------|
| MySQL | `mysql:8.0` | `3306` | root / root |
| Redis | `redis:7-alpine` | `6379` | *(无)* |

### MySQL 容器环境变量

| 变量 | 值 |
|------|-----|
| `MYSQL_ROOT_PASSWORD` | `root` |
| `MYSQL_DATABASE` | `everything_admin` |
| `TZ` | `Asia/Shanghai` |

## 默认凭据（开发环境）

| 服务 | 用户名 | 密码 |
|------|--------|------|
| 前端登录 | `admin` | `admin123` |
| MySQL | `root` | `root` |
<!-- /AUTO-GENERATED -->
