# Runbook

## Deployment

### Prerequisites

- Docker and Docker Compose
- Java 17 (JDK)
- Node.js 18+ with npm

### Step-by-Step Deployment

#### 1. Start Infrastructure

```bash
cd docker
docker-compose up -d
```

Verify containers are running:

```bash
docker ps --filter "name=everything-"
```

Expected: `everything-mysql` and `everything-redis` containers running.

#### 2. Build Backend

```bash
cd everything-admin
mvn clean package -DskipTests
```

#### 3. Run Backend

```bash
java -jar everything-system/target/everything-system-1.0.0-SNAPSHOT.jar
```

Or with environment variables:

```bash
JWT_SECRET=your-secret-key-here \
java -jar everything-system/target/everything-system-1.0.0-SNAPSHOT.jar
```

#### 4. Build Frontend

```bash
cd everything-admin-ui
npm run build
```

Deploy the `dist/` directory to your web server or CDN.

## Health Checks

| Endpoint | Expected | Purpose |
|----------|----------|---------|
| `GET /api/dashboard/stats` | `{"code":200,...}` | 后端存活检查（需登录） |
| `GET /health` | `{"status":"UP"}` | Spring Actuator 健康检查（无需认证） |
| `GET /api/system/captcha/generate` | Captcha 图片 | 认证子系统可用 |
| Redis `PING` | `PONG` | Redis connection OK |
| MySQL connection | Query succeeds | Database connection OK |

### Docker Health

```bash
docker exec everything-mysql mysqladmin ping -u root -proot
docker exec everything-redis redis-cli ping
```

## Common Issues

### Backend won't start

| Symptom | Cause | Fix |
|---------|-------|-----|
| `JWT_SECRET` not set | Missing env var | Set `JWT_SECRET` (min 32 chars) in `.env` |
| `Connection refused` on port 3306 | MySQL not running | `cd docker && docker-compose up -d mysql` |
| `Connection refused` on port 6379 | Redis not running | `cd docker && docker-compose up -d redis` |
| `Access denied` for MySQL | Wrong credentials | Check `DB_USERNAME`/`DB_PASSWORD` in `.env` |
| Port 8088 already in use | Another process on port | `lsof -i :8088` then kill the process |

### Frontend issues

| Symptom | Cause | Fix |
|---------|-------|-----|
| API calls return 404 | Backend not running | Start backend on port 8088 |
| CORS errors | Proxy misconfigured | Check `vite.config.ts` proxy target |
| Blank page | Build error | Run `npm run build` and check for errors |
| WebSocket not connecting | Backend WS endpoint down | Verify `/ws` endpoint is accessible |

### Database issues

| Symptom | Cause | Fix |
|---------|-------|-----|
| Table doesn't exist | Init script didn't run | Re-run `docker-compose down -v && docker-compose up -d` |
| Data missing after restart | Volume not mounted | Check `docker-compose.yml` volume mounts |

## Rollback

### Backend Rollback

```bash
# Keep previous JAR before deploying
cp everything-system/target/everything-system-1.0.0-SNAPSHOT.jar \
   everything-system/target/everything-system-1.0.0-SNAPSHOT.jar.bak

# To rollback, restart with backup
java -jar everything-system/target/everything-system-1.0.0-SNAPSHOT.jar.bak
```

### Frontend Rollback

Keep previous `dist/` directory. Swap the deployed directory back.

### Database Rollback

```bash
# Restore from backup
docker exec -i everything-mysql mysql -u root -proot everything_admin < backup.sql
```

## Configuration

### Environment Variables

See [ENV.md](ENV.md) for full variable reference.

Key variables that affect runtime:
- `JWT_SECRET` — Changing this invalidates all existing tokens
- `DB_*` — Changing these requires backend restart
- `REDIS_*` — Changing these requires backend restart

### Spring Profiles

| Profile | 用途 | Swagger | Actuator |
|---------|------|---------|----------|
| `default` | 开发/测试 | 启用 | health, info, metrics |
| `prod` | 生产 | 禁用 | 仅 health |

```bash
# 生产模式启动
java -jar everything-system-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

生产环境下 Swagger 和详细的 Actuator 端点被禁用（见 `application-prod.yml`），日志级别为 info。

### Runtime Config

Business configuration (S3 credentials, feature flags) is stored in the `sys_config` database table and managed via the admin UI at `/system/config`. Changes take effect immediately without restart.

## Monitoring

### Logs

- Backend logs: stdout/stderr from the Java process
- Docker logs: `docker-compose logs -f`
- Login logs: `sys_log_login` table (accessible via admin UI)
- Operation logs: `sys_log_operation` table (accessible via admin UI)

### Key Metrics to Watch

- Online user count: `GET /api/system/online/count`
- Server resources: `GET /api/monitor/server` (CPU, memory, disk)
- Dashboard stats: `GET /api/dashboard/stats`
