# Contributing to everythingAdmin

## Prerequisites

- **Java 17** (JDK)
- **Node.js 18+** with npm
- **Docker** and Docker Compose
- **Maven 3.8+**

## Development Setup

### 1. Start Infrastructure

```bash
cd docker
docker-compose up -d
```

This starts MySQL 8.0 (port 3306) and Redis 7 (port 6379).

### 2. Backend Setup

```bash
cd everything-admin
mvn clean install
```

Run the application:

```bash
mvn -pl everything-system spring-boot:run
```

Backend starts on **port 8088**.

### 3. Frontend Setup

```bash
cd everything-admin-ui
npm install
npm run dev
```

Frontend dev server starts on **port 5173** with API proxy to backend.

### 4. Login

Navigate to `http://localhost:5173` and login with `admin` / `admin123`.

## Available Scripts

<!-- AUTO-GENERATED -->
### Frontend (`everything-admin-ui/`)

| Command | Description |
|---------|-------------|
| `npm run dev` | Start Vite dev server with hot reload (port 5173) |
| `npm run build` | Type-check with vue-tsc then build for production |
| `npm run preview` | Preview production build locally |
| `npm run lint` | Run ESLint with auto-fix on `.vue`, `.js`, `.ts` files |
| `npm test` | Run unit tests with Vitest (single run) |
| `npm run test:watch` | Run tests in watch mode during development |
| `npm run test:coverage` | Run tests with V8 coverage report |
| `npm run test:e2e` | 运行 E2E 测试（Playwright headless） |
| `npm run test:e2e:ui` | 以 Playwright UI 模式运行 E2E 测试 |
| `npm run test:e2e:report` | 查看 Playwright HTML 测试报告 |

### Backend (`everything-admin/`)

| Command | Description |
|---------|-------------|
| `mvn clean install` | Build all modules |
| `mvn -pl everything-system clean package` | Build system module only |
| `mvn -pl everything-system spring-boot:run` | Run the backend application |

### Docker

| Command | Description |
|---------|-------------|
| `cd docker && docker-compose up -d` | Start MySQL + Redis containers |
| `docker-compose down` | Stop all containers |
| `docker-compose logs -f` | Tail container logs |
<!-- /AUTO-GENERATED -->

## Project Structure

```
everythingAdmin/
├── docker/                        # Docker config (MySQL 8.0 + Redis 7)
│   ├── docker-compose.yml
│   ├── mysql/init.sql             # Database initialization
│   └── redis/
├── everything-admin/              # Backend (Spring Boot 3.3 Maven multi-module)
│   ├── pom.xml                    # Parent POM
│   ├── everything-common/         # Shared module (exceptions, result types, utils)
│   └── everything-system/         # Main application (controllers, services, entities)
└── everything-admin-ui/           # Frontend (Vue 3 + TypeScript + UnoCSS + Element Plus)
    ├── src/
    │   ├── api/                   # API request modules
    │   ├── views/                 # Page components
    │   ├── stores/                # Pinia state management
    │   ├── router/                # Vue Router config
    │   └── i18n/                  # Internationalization
    └── vite.config.ts
```

## Code Style

### Backend (Java)

- **Framework**: Spring Boot 3.3 with Java 17
- **ORM**: MyBatis-Plus 3.5.6
- **Utilities**: Hutool 5.8.26, Commons-Lang3
- **Build tool**: Maven

### Frontend (TypeScript/Vue)

- **Framework**: Vue 3.4+ with TypeScript 5.3+
- **UI Library**: Element Plus 2.6+
- **CSS**: UnoCSS 0.58+
- **State**: Pinia 2.1+
- **HTTP Client**: Axios 1.6+
- **Charts**: ECharts 6.0+
- **i18n**: Vue I18n 9.14+
- **WebSocket**: @stomp/stompjs + sockjs-client

## API Response Format

All API responses follow this envelope:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1713273600000
}
```

## Authentication

1. `POST /api/auth/login` with `{username, password}` returns JWT
2. JWT is cached in Redis with prefix `admin:token:`
3. Frontend stores JWT in localStorage
4. Axios interceptor adds `Authorization: Bearer <token>` header

## Testing

### Backend Tests

```bash
cd everything-admin
mvn test                              # Run all tests
mvn test -Dtest=MenuServiceTest       # Run single test class
mvn test -pl everything-system        # Run tests in system module only
```

Backend tests use JUnit 5 + Mockito + AssertJ. Test files are in `everything-system/src/test/java/com/everything/system/`.

### Frontend Tests

```bash
cd everything-admin-ui
npm test                    # Run all tests (single run)
npm run test:watch          # Watch mode during development
npm run test:coverage       # Run with V8 coverage report
```

Frontend tests use Vitest. Test files are co-located with source in `__tests__/` directories.

### Frontend Type Check

```bash
cd everything-admin-ui
npm run build  # Includes vue-tsc type checking
```

### E2E 测试

```bash
cd everything-admin-ui
npm run test:e2e         # 运行所有 E2E 测试（headless 模式）
npm run test:e2e:ui      # Playwright UI 模式运行（交互式调试）
npm run test:e2e:report  # 查看 HTML 测试报告
```

E2E 测试使用 Playwright，规格文件位于 `e2e/` 目录：

| 规格文件 | 覆盖内容 |
|----------|----------|
| `auth.spec.ts` | 登录/登出流程 |
| `dashboard.spec.ts` | 仪表盘页面 |
| `user-management.spec.ts` | 用户管理 CRUD |
| `role-management.spec.ts` | 角色管理 |
| `dept-management.spec.ts` | 部门管理 |
| `menu-management.spec.ts` | 菜单管理 |
| `profile.spec.ts` | 个人资料页 |
| `a11y.spec.ts` | WCAG 可访问性检查 |
| `perf.spec.ts` | 性能审计（Bundle/Load/Asset/Runtime） |

## Pull Request Checklist

- [ ] Code compiles without errors
- [ ] Backend tests pass (`mvn test`)
- [ ] Frontend type check passes (`npm run build`)
- [ ] No hardcoded credentials or secrets
- [ ] API responses follow the standard envelope format
- [ ] New endpoints include proper authorization checks
