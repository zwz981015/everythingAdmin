# 贡献指南

## 开发环境搭建

1. 克隆仓库
2. 启动 Docker 服务：`cd docker && docker-compose up -d`
3. 后端构建：`cd everything-admin && mvn clean install`
4. 前端安装与启动：`cd everything-admin-ui && npm install && npm run dev`
5. 访问开发环境：前端 http://localhost:5173，后端 http://localhost:8088/api

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.3 + Java 17 |
| ORM | MyBatis-Plus |
| 前端框架 | Vue 3 + TypeScript |
| CSS | UnoCSS |
| UI 组件 | Element Plus |
| 状态管理 | Pinia |
| 构建工具 | Vite 5 |
| 测试 | Vitest + JUnit 5 |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7 |

## 可用命令

### 前端 (everything-admin-ui/)

| 命令 | 说明 |
|------|------|
| `npm run dev` | 启动开发服务器，热重载 (端口 5173) |
| `npm run build` | 生产构建 (类型检查 + Vite 打包) |
| `npm run lint` | ESLint 检查并自动修复 |
| `npm run test` | 运行全部单元测试 (vitest run) |
| `npm run test:watch` | 监听模式运行测试 |
| `npm run test:coverage` | 运行测试并生成覆盖率报告 |

### 后端 (everything-admin/)

| 命令 | 说明 |
|------|------|
| `mvn clean install` | 构建全部模块 |
| `mvn test -pl everything-system` | 运行后端测试 |
| `mvn -pl everything-system clean package` | 仅构建 system 模块 |

### Docker

```bash
cd docker && docker-compose up -d    # 启动 MySQL + Redis
```

## 测试

### 前端测试

- 框架：Vitest + @vue/test-utils
- 运行：`npm run test`
- 覆盖率：目标 80%+，当前 90%+
- 测试文件位置：`src/**/__tests__/*.test.ts`

### 后端测试

- 框架：JUnit 5 + Mockito
- 运行：`mvn test -pl everything-system`
- 覆盖率：目标 80%+

## 代码规范

- 提交格式：`<type>: <描述>` (feat, fix, refactor, docs, test, chore, perf, ci)
- 前端：ESLint + Prettier 自动格式化
- 后端：遵循 Spring Boot 分层架构 (controller → service → mapper)
- TDD：先写测试再写实现

## Pull Request 流程

1. 从 main 分支创建功能分支
2. 为新功能编写测试
3. 确保所有测试通过
4. 提交 PR 并附上清晰的描述