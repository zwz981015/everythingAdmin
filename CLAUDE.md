# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

everythingAdmin is a Vue 3 + Spring Boot 3.3 admin system with JWT authentication, MySQL 8.0, and Redis 7.

```
everythingAdmin/
├── docker/                    # Docker config (MySQL 8.0 + Redis 7)
├── everything-admin/          # Backend (Spring Boot Maven multi-module)
│   ├── everything-common/     # Shared module (exceptions, result types, utils)
│   └── everything-system/     # Main application (controllers, services, entities)
└── everything-admin-ui/        # Frontend (Vue 3 + TypeScript + UnoCSS + Element Plus)
```

## Common Commands

### Frontend (`everything-admin-ui/`)
```bash
npm run dev            # 启动开发服务器 (端口 5173，代理 /api 到 8088)
npm run build          # 生产构建 (vue-tsc -b && vite build)
npm run lint           # ESLint 自动修复
npm run test           # 运行单元测试 (vitest run，279 个测试)
npm run test:watch     # 监听模式运行测试
npm run test:coverage  # 运行测试并生成覆盖率报告 (覆盖率 90%+)
npm run test:e2e       # 运行 E2E 测试 (Playwright，9 个规格文件)
npm run test:e2e:ui    # 以 UI 模式运行 E2E 测试
npm run test:e2e:report # 查看 E2E 测试报告
```

### Backend (`everything-admin/`)
```bash
mvn clean install              # Build all modules
mvn -pl everything-system clean package  # Build system module only
```

### Docker
```bash
cd docker && docker-compose up -d    # Start MySQL + Redis
```

## Architecture

### Backend Module Design
- **`everything-common`**: JAR module with shared code (Result, Exception, Security utils). All other modules depend on it.
- **`everything-system`**: Main Spring Boot application containing controllers, services, entities, mappers.

### API Response Format
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {...},
  "timestamp": 1713273600000
}
```

### Authentication Flow
1. `POST /api/auth/login` with `{username, password}` returns JWT
2. JWT cached in Redis with prefix `admin:token:`
3. Frontend stores JWT in localStorage, Axios interceptor adds `Authorization: Bearer <token>` header

### Database
- MySQL with soft delete (`deleted` column)
- MyBatis-Plus for ORM
- Key tables: `sys_user`, `sys_menu`, `sys_role`, `sys_user_role`, `sys_dept`, `sys_notification`, `sys_config`

### Configuration Management
- `sys_config` 表存储业务配置（如 RustFS 对象存储凭据）
- `ConfigService` 从数据库读取配置，无需在 `application.yml` 中硬编码
- `application.yml` 仅包含基础设施配置（数据库、Redis、JWT）
- `application-prod.yml` 生产环境覆盖配置（关闭 Swagger、限制 Actuator、info 日志）

### Frontend State
- Pinia store (`useUserStore`) manages `token` and `userInfo`
- Vue Router with route guards for authentication

## Key Paths

| Purpose | Path |
|---------|------|
| Backend entry | `everything-admin/everything-system/src/main/java/com/everything/system/SystemApplication.java` |
| Auth Controller | `everything-admin/everything-system/src/main/java/com/everything/system/controller/AuthController.java` |
| JWT Utils | `everything-admin/everything-common/src/main/java/com/everything/common/security/JwtUtils.java` |
| Global Exception Handler | `everything-admin/everything-common/src/main/java/com/everything/common/exception/GlobalExceptionHandler.java` |
| API Request module | `everything-admin-ui/src/api/request.ts` |
| User Store | `everything-admin-ui/src/stores/user.ts` |
| Vite config (API proxy) | `everything-admin-ui/vite.config.ts` |
| Backend config | `everything-admin/everything-system/src/main/resources/application.yml` |
| Production config | `everything-admin/everything-system/src/main/resources/application-prod.yml` |
| Env example | `everything-admin/.env.example` |

## Development Ports
- Backend: **8088**
- Frontend dev server: **5173** (proxies `/api` to 8088)

## Environment Variables

配置文件: `everything-admin/.env`（从 `.env.example` 复制）

| 变量 | 必填 | 说明 | 默认值 |
|------|------|------|--------|
| `JWT_SECRET` | 是 | JWT 签名密钥（至少32字符） | - |
| `DB_USERNAME` | 否 | MySQL 用户名 | `root` |
| `DB_PASSWORD` | 否 | MySQL 密码 | `root` |
| `REDIS_HOST` | 否 | Redis 地址 | `localhost` |
| `REDIS_PORT` | 否 | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | 否 | Redis 密码 | 空 |
| `FILE_UPLOAD_PATH` | 否 | 文件上传路径 | `./uploads` |

> RustFS 对象存储凭据存储在数据库 `sys_config` 表中，通过 `ConfigService` 读取，不使用环境变量。在管理后台「系统配置」页面中管理。

## Default Credentials (Dev)
- Frontend login: `admin` / `admin123`
- MySQL: `root` / `root` (database: `everything_admin`)
