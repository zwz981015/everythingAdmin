# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

everythingAdmin is a Vue 3 + Spring Boot 3.2 admin system with JWT authentication, MySQL 8.0, and Redis 7.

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
npm run dev          # Start dev server (port 5173, proxies /api to 8080)
npm run build        # Production build (vue-tsc -b && vite build)
npm run lint         # ESLint with auto-fix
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
- Key tables: `sys_user`, `sys_menu`, `sys_role`, `sys_user_role`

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

## Development Ports
- Backend: **8080**
- Frontend dev server: **5173** (proxies `/api` to 8080)

## Default Credentials (Dev)
- Frontend login: `admin` / `admin123`
- MySQL: `root` / `root` (database: `everything_admin`)
