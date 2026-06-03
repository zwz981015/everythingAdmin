# 环境配置

## 必需服务

| 服务 | 版本 | 端口 | 说明 |
|------|------|------|------|
| MySQL | 8.0 | 3306 | 主数据库 |
| Redis | 7.x | 6379 | 缓存与会话管理 |

## 环境变量

配置文件：`everything-admin/.env`（从 `.env.example` 复制）

| 变量 | 必填 | 说明 | 默认值 |
|------|------|------|--------|
| `JWT_SECRET` | 是 | JWT 签名密钥（至少32字符） | - |
| `DB_USERNAME` | 否 | MySQL 用户名 | `root` |
| `DB_PASSWORD` | 否 | MySQL 密码 | `root` |
| `REDIS_HOST` | 否 | Redis 地址 | `localhost` |
| `REDIS_PORT` | 否 | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | 否 | Redis 密码 | 空 |
| `FILE_UPLOAD_PATH` | 否 | 文件上传路径 | `./uploads` |

> **注意**：数据库 JDBC URL 硬编码在 `application.yml` 中，仅用户名和密码通过环境变量配置。
> RustFS 对象存储凭据存储于数据库 `sys_config` 表中，通过 `ConfigService` 读取。

## Docker 启动

```bash
cd docker
docker-compose up -d
```

## 默认账号（开发环境）

| 服务 | 用户名 | 密码 |
|------|--------|------|
| 管理后台 | admin | admin123 |
| MySQL | root | root |