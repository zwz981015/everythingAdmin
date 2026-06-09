# everythingAdmin 使用文档

> 一个基于 Vue 3 + Spring Boot 3.3 的全功能后台管理系统

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [功能模块](#功能模块)
- [环境变量配置](#环境变量配置)
- [API 接口文档](#api-接口文档)
- [部署指南](#部署指南)
- [开发指南](#开发指南)
- [测试指南](#测试指南)
- [常见问题](#常见问题)

---

## 项目简介

everythingAdmin 是一个企业级后台管理系统，提供完整的用户权限管理、表单引擎、代码生成、系统监控等功能。系统采用前后端分离架构，支持 RBAC 权限控制、数据权限、多租户等企业级特性。

### 核心特性

- **用户权限管理**：用户、角色、菜单、部门的完整 RBAC 权限体系
- **自定义表单**：可视化表单设计器，支持拖拽布局、字段配置、数据管理
- **代码生成器**：基于数据库表自动生成 CRUD 代码（Entity、Mapper、Service、Controller）
- **系统监控**：服务器资源监控（CPU、内存、磁盘）、在线用户管理
- **操作日志**：登录日志、操作日志的完整审计追踪
- **文件管理**：文件上传、预览（Excel/Word）、存储管理
- **国际化**：支持中英文切换（vue-i18n）
- **实时通知**：基于 WebSocket 的消息推送
- **数据导入导出**：Excel 批量导入导出
- **定时任务**：基于 Quartz 的任务调度管理

---

## 技术栈

### 前端

| 技术         | 版本  | 用途       |
| ------------ | ----- | ---------- |
| Vue          | 3.4+  | 核心框架   |
| TypeScript   | 5.3+  | 类型安全   |
| Element Plus | 2.6+  | UI 组件库  |
| UnoCSS       | 0.58+ | 原子化 CSS |
| Pinia        | 2.1+  | 状态管理   |
| Vue Router   | 4.3+  | 路由管理   |
| Axios        | 1.6+  | HTTP 请求  |
| ECharts      | 6.0+  | 数据可视化 |
| Vue I18n     | 9.14+ | 国际化     |
| Vite         | 5.1+  | 构建工具   |
| Vitest       | 3.2+  | 单元测试   |
| Playwright   | 1.60+ | E2E 测试   |

### 后端

| 技术            | 版本   | 用途            |
| --------------- | ------ | --------------- |
| Java            | 17     | 编程语言        |
| Spring Boot     | 3.3    | 核心框架        |
| MyBatis-Plus    | 3.5.6  | ORM 框架        |
| MySQL           | 8.0    | 关系数据库      |
| Redis           | 7      | 缓存 & 会话存储 |
| JWT             | -      | 身份认证        |
| Quartz          | -      | 定时任务        |
| Swagger/OpenAPI | 3.0    | API 文档        |
| Hutool          | 5.8.26 | Java 工具库     |

### 基础设施

| 技术           | 用途                    |
| -------------- | ----------------------- |
| Docker         | 容器化部署              |
| Docker Compose | 服务编排                |
| Nginx          | 前端静态资源 & 反向代理 |
| GitHub Actions | CI/CD 流水线            |

---

## 快速开始

### 环境要求

- **Java 17** (JDK)
- **Node.js 18+** (推荐使用 pnpm)
- **Docker** 和 Docker Compose
- **Maven 3.8+**

### 1. 启动基础设施

```bash
cd docker
docker-compose up -d
```

启动 MySQL 8.0（端口 3306）和 Redis 7（端口 6379）。

验证容器状态：

```bash
docker ps --filter "name=everything-"
```

预期输出：`everything-mysql` 和 `everything-redis` 容器正在运行。

### 2. 配置环境变量

```bash
cd everything-admin
cp .env.example .env
```

编辑 `.env` 文件，设置 `JWT_SECRET`（至少 32 字符）：

```env
JWT_SECRET=your-super-secret-jwt-key-at-least-32-chars
DB_USERNAME=root
DB_PASSWORD=root
REDIS_HOST=localhost
REDIS_PORT=6379
```

### 3. 启动后端

```bash
cd everything-admin
mvn clean install
mvn -pl everything-system spring-boot:run
```

后端启动在 **端口 8088**，API 前缀为 `/api`。

### 4. 启动前端

```bash
cd everything-admin-ui
npm install
npm run dev
```

前端开发服务器启动在 **端口 5173**，自动代理 `/api` 请求到后端。

### 5. 登录系统

打开浏览器访问 `http://localhost:5173`，使用默认账号登录：

| 用户名  | 密码       |
| ------- | ---------- |
| `admin` | `admin123` |

---

## 项目结构

```
everythingAdmin/
├── docker/                              # Docker 配置
│   ├── docker-compose.yml               # 开发环境（MySQL + Redis）
│   ├── docker-compose.prod.yml          # 生产环境（含后端 + 前端）
│   ├── mysql/
│   │   ├── init.sql                     # 数据库初始化脚本
│   │   └── data/                        # MySQL 数据卷
│   └── redis/
│       └── data/                        # Redis 数据卷
│
├── everything-admin/                    # 后端（Spring Boot Maven 多模块）
│   ├── pom.xml                          # 父 POM
│   ├── .env.example                     # 环境变量模板
│   ├── Dockerfile                       # 后端 Docker 镜像
│   ├── everything-common/               # 公共模块
│   │   └── src/main/java/com/everything/common/
│   │       ├── annotation/              # 自定义注解（@DataScope）
│   │       ├── constant/                # 常量（Redis 前缀）
│   │       ├── enums/                   # 枚举（业务类型、状态）
│   │       ├── exception/               # 异常处理（全局异常处理器）
│   │       ├── result/                  # 统一返回结果（Result、PageResult）
│   │       ├── security/                # 安全工具（JWT、SecurityUtils）
│   │       └── util/                    # 工具类（日期、IP、字符串）
│   │
│   └── everything-system/               # 主应用模块
│       └── src/main/java/com/everything/system/
│           ├── controller/              # REST 控制器（25+）
│           ├── service/                 # 业务服务接口
│           ├── service/impl/            # 业务服务实现
│           ├── entity/                  # 实体类（28 个）
│           ├── mapper/                  # MyBatis Mapper 接口（25 个）
│           ├── config/                  # 配置类（安全、Redis、WebSocket 等）
│           ├── aspect/                  # 切面（数据权限、操作日志）
│           ├── dto/                     # 数据传输对象
│           └── quartz/                  # 定时任务
│
└── everything-admin-ui/                 # 前端（Vue 3 + TypeScript）
    ├── package.json
    ├── vite.config.ts                   # Vite 配置（含 API 代理）
    ├── vitest.config.ts                 # 单元测试配置
    ├── playwright.config.ts             # E2E 测试配置
    ├── uno.config.ts                    # UnoCSS 配置
    ├── Dockerfile                       # 前端 Docker 镜像
    ├── e2e/                             # E2E 测试文件（20 个规格）
    └── src/
        ├── main.ts                      # 应用入口
        ├── App.vue                      # 根组件
        ├── api/                         # API 请求层
        │   ├── request.ts               # Axios 实例（JWT 拦截器）
        │   ├── public.ts                # 公开 API（无需认证）
        │   ├── types/                   # TypeScript 类型定义
        │   └── modules/                 # API 模块（28 个）
        ├── views/                       # 页面组件
        │   ├── login/                   # 登录页
        │   ├── dashboard/               # 仪表盘
        │   ├── profile/                 # 个人资料
        │   ├── public/                  # 公开表单页
        │   ├── error/                   # 错误页（404）
        │   └── system/                  # 系统管理页面
        │       ├── user/                # 用户管理
        │       ├── role/                # 角色管理
        │       ├── menu/                # 菜单管理
        │       ├── dept/                # 部门管理
        │       ├── dict/                # 字典管理
        │       ├── config/              # 系统配置
        │       ├── file/                # 文件管理
        │       ├── form/                # 自定义表单
        │       ├── gen/                 # 代码生成
        │       ├── monitor/             # 系统监控
        │       ├── cache/               # 缓存管理
        │       ├── online/              # 在线用户
        │       ├── notification/        # 通知管理
        │       ├── logLogin/            # 登录日志
        │       ├── logOperation/        # 操作日志
        │       ├── job/                 # 定时任务
        │       ├── recycle/             # 回收站
        │       ├── swagger/             # API 文档
        │       ├── export/              # 数据导出
        │       ├── passwordPolicy/      # 密码策略
        │       ├── rateLimit/           # 限流规则
        │       ├── userGroup/           # 用户组
        │       └── i18n/                # 国际化管理
        ├── components/                  # 公共组件
        │   ├── layout/                  # 布局组件（侧边栏、面包屑、标签栏）
        │   ├── DynamicForm/             # 动态表单渲染器
        │   ├── ExportButton.vue         # 导出按钮
        │   ├── ImportDialog.vue         # 导入对话框
        │   ├── NotificationBell.vue     # 通知铃铛
        │   └── common/                  # 通用组件（命令面板、密码强度、引导等）
        ├── stores/                      # Pinia 状态管理
        │   ├── user.ts                  # 用户状态（token、权限、菜单）
        │   ├── tab.ts                   # 标签栏状态
        │   └── notification.ts          # 通知状态
        ├── router/                      # 路由配置
        │   └── index.ts                 # 静态路由 + 动态路由生成
        ├── composables/                 # 组合式函数
        │   ├── useCommandPalette.ts     # 命令面板（Ctrl+K）
        │   ├── useFavorite.ts           # 菜单收藏
        │   ├── useKeyboardShortcuts.ts  # 快捷键
        │   ├── useLocale.ts             # 国际化切换
        │   ├── useOnlineUsers.ts        # 在线用户
        │   ├── useResponsive.ts         # 响应式布局
        │   ├── useTheme.ts              # 主题管理
        │   ├── useTour.ts               # 操作引导
        │   ├── useWatermark.ts          # 水印
        │   └── useWebSocket.ts          # WebSocket 连接
        ├── i18n/                        # 国际化资源
        │   ├── index.ts
        │   └── locales/
        │       ├── zh.ts                # 中文
        │       └── en.ts                # 英文
        ├── directives/                  # 自定义指令
        │   └── permission.ts            # 按钮级权限指令
        ├── config/                      # 配置文件
        │   ├── shortcuts.ts             # 快捷键定义
        │   └── tourSteps.ts             # 引导步骤定义
        ├── types/                       # TypeScript 类型
        ├── utils/                       # 工具函数
        └── assets/                      # 静态资源
```

---

## 功能模块

### 1. 认证与安全

#### 登录认证

- 基于 JWT 的无状态认证
- JWT 存储在 Redis 中，支持主动失效
- 前端 Axios 拦截器自动附加 `Authorization: Bearer <token>` 请求头
- 路由守卫自动检查登录状态

#### 多因素认证（MFA）

- 支持 TOTP（基于时间的一次性密码）
- 用户可在个人资料页面启用/禁用 MFA
- 登录时需要二次验证

#### 密码策略

- 可配置密码最小长度、复杂度要求
- 支持密码过期策略
- 登录失败次数限制

#### 限流规则

- 基于 IP/用户的请求频率限制
- 可配置时间窗口和最大请求数
- 支持接口级限流规则

### 2. 用户权限管理

#### 用户管理

- 用户 CRUD（创建、查看、编辑、删除）
- 批量删除、批量导入导出
- 用户状态启用/禁用
- 角色分配
- 密码重置

#### 角色管理

- 角色 CRUD
- 菜单权限分配（按钮级精度）
- 数据权限范围配置（全部、本部门、自定义）
- 角色状态管理

#### 菜单管理

- 树形菜单结构
- 支持目录、菜单、按钮三种类型
- 动态路由生成（后端菜单 → 前端路由）
- 图标、排序、权限标识配置

#### 部门管理

- 树形部门结构
- 部门 CRUD
- 数据权限关联
- Excel 导入导出

#### 用户组

- 用户组管理
- 组成员管理
- 组菜单权限

### 3. 自定义表单

#### 表单设计器

- 可视化拖拽设计
- 支持多种字段类型：文本、数字、日期、选择器、开关等
- 字段验证规则配置
- 表单模板（预置常用表单）

#### 表单数据管理

- 数据列表查看
- 数据新增、编辑、删除
- 批量删除
- 数据导出（Excel）

#### 公开表单

- 生成公开访问链接（`/f/:formKey`）
- 无需登录即可填写
- 适用于收集外部用户信息

#### 表单菜单关联

- 将表单发布为侧边栏菜单
- 支持「数据管理」和「表单填写」两种模式
- 自动创建路由和菜单项

### 4. 代码生成器

- 读取数据库表结构
- 自动生成 Entity、Mapper、Service、Controller 代码
- 支持自定义模板
- 一键下载 ZIP 包
- 表结构同步

### 5. 系统监控

#### 服务器监控

- CPU 使用率、核心数
- 内存使用情况（已用/总量）
- 磁盘空间
- JVM 信息

#### 在线用户

- 实时在线用户列表
- 强制下线功能
- 在线用户数量统计

#### 缓存管理

- Redis 缓存信息查看
- 缓存键浏览
- 缓存值查看
- 缓存清理

### 6. 日志管理

#### 登录日志

- 记录用户登录/登出
- IP 地址、登录时间、登录状态

#### 操作日志

- 记录关键业务操作
- 操作类型、操作人、请求参数、响应结果
- 支持按时间范围查询

### 7. 文件管理

- 文件上传（支持 10MB 限制）
- 文件列表查看（网格/列表视图）
- 文件预览（Excel、Word 在线预览）
- 文件删除
- 对象存储支持（RustFS/S3 兼容）

### 8. 数据字典

- 字典类型管理
- 字典数据管理
- 前端通过字典类型获取选项列表
- 支持状态启用/禁用

### 9. 定时任务

- 基于 Quartz 调度框架
- 任务 CRUD
- 任务暂停/恢复/立即执行
- 任务执行日志
- Cron 表达式配置

### 10. 通知管理

- WebSocket 实时推送
- 系统通知发送
- 未读通知计数
- 通知标记已读/全部已读
- 通知铃铛组件（全局显示）

### 11. 国际化

- 支持中文、英文
- 前端 vue-i18n 管理
- 后端 sys_i18n 表存储翻译
- 管理后台可编辑翻译内容

### 12. 其他功能

- **回收站**：软删除的数据恢复
- **数据导出**：统一的 Excel 导出框架
- **操作引导**：新用户引导 Tour
- **命令面板**：Ctrl+K 快速搜索菜单
- **菜单收藏**：常用菜单快速访问
- **水印**：页面水印显示
- **快捷键**：全局键盘快捷键
- **面包屑导航**：层级路径导航

---

## 环境变量配置

### 后端环境变量

配置文件：`everything-admin/.env`（从 `.env.example` 复制）

| 变量               | 必填 | 说明                         | 默认值       |
| ------------------ | ---- | ---------------------------- | ------------ |
| `JWT_SECRET`       | 是   | JWT 签名密钥（至少 32 字符） | -            |
| `DB_USERNAME`      | 否   | MySQL 用户名                 | `root`       |
| `DB_PASSWORD`      | 否   | MySQL 密码                   | `root`       |
| `REDIS_HOST`       | 否   | Redis 地址                   | `localhost`  |
| `REDIS_PORT`       | 否   | Redis 端口                   | `6379`       |
| `REDIS_PASSWORD`   | 否   | Redis 密码                   | 空（无认证） |
| `FILE_UPLOAD_PATH` | 否   | 文件上传路径                 | `./uploads`  |

### 对象存储配置（RustFS/S3）

对象存储凭据存储在数据库 `sys_config` 表中，通过管理后台「系统配置」页面管理：

| 配置键              | 说明            |
| ------------------- | --------------- |
| `rustfs.endpoint`   | S3 兼容端点 URL |
| `rustfs.access-key` | S3 访问密钥     |
| `rustfs.secret-key` | S3 秘密密钥     |
| `rustfs.bucket`     | S3 存储桶名称   |
| `rustfs.region`     | S3 区域         |

### Spring Profiles

| Profile   | 激活方式                        | 说明                                |
| --------- | ------------------------------- | ----------------------------------- |
| `default` | 默认                            | 开发环境 — Swagger 开启、debug 日志 |
| `prod`    | `--spring.profiles.active=prod` | 生产环境 — Swagger 关闭、info 日志  |

生产环境差异：

- Swagger UI 禁用
- Actuator 仅暴露 `health` 端点
- 日志级别为 `info`

### Docker 服务

| 服务  | 镜像             | 端口   | 凭据        |
| ----- | ---------------- | ------ | ----------- |
| MySQL | `mysql:8.0`      | `3306` | root / root |
| Redis | `redis:7-alpine` | `6379` | 无          |

---

## API 接口文档

所有接口以 `/api` 为前缀，返回统一格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1713273600000
}
```

### 认证接口

| 方法 | 路径                 | 说明               |
| ---- | -------------------- | ------------------ |
| POST | `/api/auth/login`    | 用户登录，返回 JWT |
| POST | `/api/auth/logout`   | 用户登出           |
| GET  | `/api/auth/userinfo` | 获取当前用户信息   |
| PUT  | `/api/auth/password` | 修改密码           |
| PUT  | `/api/auth/profile`  | 更新个人资料       |

### 用户管理

| 方法   | 路径                             | 说明             |
| ------ | -------------------------------- | ---------------- |
| GET    | `/api/system/user/page`          | 分页查询用户     |
| GET    | `/api/system/user/{id}`          | 根据 ID 查询用户 |
| POST   | `/api/system/user`               | 创建用户         |
| PUT    | `/api/system/user`               | 更新用户         |
| DELETE | `/api/system/user/{id}`          | 删除用户         |
| PUT    | `/api/system/user/{id}/roles`    | 分配角色         |
| PUT    | `/api/system/user/{id}/password` | 重置密码         |
| PUT    | `/api/system/user/{id}/status`   | 更新状态         |
| GET    | `/api/system/user/export`        | 导出 Excel       |
| POST   | `/api/system/user/import`        | 导入 Excel       |

### 角色管理

| 方法   | 路径                           | 说明         |
| ------ | ------------------------------ | ------------ |
| GET    | `/api/system/role/page`        | 分页查询角色 |
| POST   | `/api/system/role`             | 创建角色     |
| PUT    | `/api/system/role`             | 更新角色     |
| DELETE | `/api/system/role/{id}`        | 删除角色     |
| PUT    | `/api/system/role/{id}/menus`  | 分配菜单权限 |
| PUT    | `/api/system/role/{id}/status` | 更新状态     |

### 菜单管理

| 方法   | 路径                    | 说明             |
| ------ | ----------------------- | ---------------- |
| GET    | `/api/system/menu/tree` | 获取菜单树       |
| GET    | `/api/system/menu/user` | 获取当前用户菜单 |
| POST   | `/api/system/menu`      | 创建菜单         |
| PUT    | `/api/system/menu`      | 更新菜单         |
| DELETE | `/api/system/menu/{id}` | 删除菜单         |

### 部门管理

| 方法   | 路径                      | 说明         |
| ------ | ------------------------- | ------------ |
| GET    | `/api/system/dept/tree`   | 获取部门树   |
| GET    | `/api/system/dept/page`   | 分页查询部门 |
| POST   | `/api/system/dept`        | 创建部门     |
| PUT    | `/api/system/dept/{id}`   | 更新部门     |
| DELETE | `/api/system/dept/{id}`   | 删除部门     |
| GET    | `/api/system/dept/export` | 导出 Excel   |
| POST   | `/api/system/dept/import` | 导入 Excel   |

### 自定义表单

| 方法   | 路径                                         | 说明                   |
| ------ | -------------------------------------------- | ---------------------- |
| GET    | `/api/system/form/definition/page`           | 分页查询表单定义       |
| GET    | `/api/system/form/definition/{id}/detail`    | 获取表单详情（含字段） |
| POST   | `/api/system/form/definition`                | 创建表单               |
| PUT    | `/api/system/form/definition`                | 更新表单               |
| DELETE | `/api/system/form/definition/{id}`           | 删除表单               |
| POST   | `/api/system/form/definition/{id}/duplicate` | 复制表单               |
| GET    | `/api/system/form/definition/key/{formKey}`  | 根据 key 获取表单      |
| GET    | `/api/system/form/field/list/{formId}`       | 获取表单字段列表       |
| POST   | `/api/system/form/field/batch`               | 批量创建字段           |
| GET    | `/api/system/form/data/page`                 | 分页查询表单数据       |
| POST   | `/api/system/form/data`                      | 创建表单数据           |
| POST   | `/api/system/form/data/public`               | 公开提交（无需认证）   |
| GET    | `/api/system/form/data/export`               | 导出表单数据           |

### 文件管理

| 方法   | 路径                        | 说明         |
| ------ | --------------------------- | ------------ |
| POST   | `/api/system/file/upload`   | 上传文件     |
| GET    | `/api/system/file/list`     | 分页查询文件 |
| GET    | `/api/system/file/{fileId}` | 获取文件信息 |
| DELETE | `/api/system/file/{fileId}` | 删除文件     |

### 系统监控

| 方法   | 路径                         | 说明           |
| ------ | ---------------------------- | -------------- |
| GET    | `/api/monitor/server`        | 服务器监控信息 |
| GET    | `/api/system/online/list`    | 在线用户列表   |
| GET    | `/api/system/online/count`   | 在线用户数量   |
| DELETE | `/api/system/online/{token}` | 强制下线       |
| GET    | `/api/system/cache/info`     | Redis 缓存信息 |
| GET    | `/api/system/cache/keys`     | 缓存键列表     |
| DELETE | `/api/system/cache/{key}`    | 删除缓存       |

### 通知管理

| 方法 | 路径                                    | 说明     |
| ---- | --------------------------------------- | -------- |
| GET  | `/api/system/notification/list`         | 通知列表 |
| GET  | `/api/system/notification/unread-count` | 未读数量 |
| POST | `/api/system/notification`              | 发送通知 |
| PUT  | `/api/system/notification/{id}/read`    | 标记已读 |
| PUT  | `/api/system/notification/read-all`     | 全部已读 |

### 定时任务

| 方法 | 路径                             | 说明     |
| ---- | -------------------------------- | -------- |
| GET  | `/api/system/job/page`           | 任务列表 |
| POST | `/api/system/job`                | 创建任务 |
| PUT  | `/api/system/job`                | 更新任务 |
| PUT  | `/api/system/job/pause/{jobId}`  | 暂停任务 |
| PUT  | `/api/system/job/resume/{jobId}` | 恢复任务 |
| PUT  | `/api/system/job/run/{jobId}`    | 立即执行 |
| GET  | `/api/system/job/log/page`       | 任务日志 |

### 其他接口

| 方法 | 路径                                 | 说明                 |
| ---- | ------------------------------------ | -------------------- |
| GET  | `/api/dashboard/stats`               | 仪表盘统计           |
| GET  | `/api/dashboard/trend`               | 用户趋势             |
| GET  | `/api/system/dict/items/{code}`      | 字典数据             |
| GET  | `/api/system/config/key/{configKey}` | 系统配置             |
| GET  | `/api/system/log-login/page`         | 登录日志             |
| GET  | `/api/system/log-operation/page`     | 操作日志             |
| GET  | `/api/system/gen/page`               | 代码生成表列表       |
| GET  | `/api/system/gen/preview/{tableId}`  | 预览生成代码         |
| GET  | `/api/health`                        | 健康检查（无需认证） |

### WebSocket

| 协议         | 端点                        | 说明               |
| ------------ | --------------------------- | ------------------ |
| STOMP/SockJS | `/ws`                       | WebSocket 连接端点 |
| 订阅         | `/topic/notifications`      | 广播通知           |
| 订阅         | `/user/queue/notifications` | 用户专属通知       |

完整 API 文档请参考 [API.md](./API.md)。启动后端后访问 `http://localhost:8088/api/swagger-ui.html` 查看 Swagger 文档。

---

## 部署指南

### 开发环境部署

使用 Docker Compose 启动基础设施，然后分别启动前后端：

```bash
# 1. 启动 MySQL + Redis
cd docker && docker-compose up -d

# 2. 配置环境变量
cd ../everything-admin && cp .env.example .env
# 编辑 .env 设置 JWT_SECRET

# 3. 启动后端
mvn clean install
mvn -pl everything-system spring-boot:run

# 4. 启动前端（新终端）
cd ../everything-admin-ui && npm install && npm run dev
```

### 生产环境部署

使用生产 Docker Compose 一键部署：

```bash
# 1. 设置环境变量
export JWT_SECRET=your-production-secret-key-at-least-32-chars
export DB_PASSWORD=your-secure-db-password
export APP_PORT=80  # 可选，默认 80

# 2. 构建并启动所有服务
cd docker
docker-compose -f docker-compose.prod.yml up -d --build
```

生产环境包含 4 个服务：

- **mysql**：MySQL 8.0（带健康检查）
- **redis**：Redis 7（带持久化和内存限制）
- **backend**：Spring Boot 应用（`prod` profile）
- **frontend**：Nginx 静态资源服务

### 手动部署

#### 后端

```bash
cd everything-admin
mvn clean package -DskipTests

# 以生产模式运行
java -jar everything-system/target/everything-system-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  -Djwt.secret=your-secret-key
```

#### 前端

```bash
cd everything-admin-ui
npm run build
```

将 `dist/` 目录部署到 Nginx，配置反向代理：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理
    location /api/ {
        proxy_pass http://localhost:8088;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # WebSocket 代理
    location /ws {
        proxy_pass http://localhost:8088/api/ws;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
}
```

### 健康检查

| 端点                               | 预期响应          | 用途                     |
| ---------------------------------- | ----------------- | ------------------------ |
| `GET /api/health`                  | `{"status":"UP"}` | 后端健康检查（无需认证） |
| `GET /api/system/captcha/generate` | 验证码图片        | 认证子系统可用           |
| Redis `PING`                       | `PONG`            | Redis 连接正常           |
| MySQL 连接                         | 查询成功          | 数据库连接正常           |

---

## 开发指南

### 前端开发

#### 添加新页面

1. 在 `src/views/system/` 下创建页面目录
2. 创建 `index.vue` 主页面
3. 在 `src/api/modules/` 下创建对应 API 模块
4. 在后端菜单管理中添加菜单项（自动生成路由）

#### API 请求

所有 API 请求通过 `src/api/request.ts` 中的 Axios 实例发送，自动处理：

- JWT Token 附加
- 401 响应自动跳转登录
- 统一错误处理

```typescript
import { userApi } from '@/api/modules/user'

// 分页查询
const { data } = await userApi.getPage({ page: 1, size: 10 })

// 创建
await userApi.create({ username: 'test', nickname: '测试用户' })
```

#### 权限控制

菜单权限由后端动态生成路由，按钮级权限通过自定义指令控制：

```vue
<template>
  <el-button v-permission="'system:user:add'">新增用户</el-button>
</template>
```

#### 状态管理

使用 Pinia 管理全局状态：

```typescript
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
userStore.token      // JWT Token
userStore.userInfo   // 用户信息
userStore.menus      // 菜单列表
userStore.buttons    // 按钮权限列表
```

### 后端开发

#### 添加新模块

1. 在 `entity/` 下创建实体类
2. 在 `mapper/` 下创建 Mapper 接口
3. 在 `service/` 下创建服务接口和实现
4. 在 `controller/` 下创建 REST 控制器
5. 运行代码生成器可自动生成以上代码

#### 数据权限

使用 `@DataScope` 注解实现行级数据权限：

```java
@DataScope(deptAlias = "d", userAlias = "u")
public List<User> selectUserList(User query) {
    return userMapper.selectUserList(query);
}
```

#### 操作日志

使用 `@OperLog` 注解自动记录操作日志：

```java
@OperLog(title = "用户管理", businessType = BusinessType.INSERT)
@PostMapping
public Result<Void> create(@RequestBody User user) {
    userService.create(user);
    return Result.success();
}
```

#### 统一返回

```java
// 成功
return Result.success();
return Result.success(data);
return Result.success("操作成功", data);

// 失败
return Result.error("操作失败");
return Result.error(400, "参数错误");
```

---

## 测试指南

### 前端单元测试

```bash
cd everything-admin-ui

# 运行所有测试
npm test

# 监听模式
npm run test:watch

# 生成覆盖率报告
npm run test:coverage
```

测试文件与源码同目录，位于 `__tests__/` 子目录中：

```
src/api/__tests__/           # API 模块测试（22 个）
src/components/__tests__/    # 组件测试（8 个）
src/composables/__tests__/   # 组合式函数测试（9 个）
src/stores/__tests__/        # Store 测试（3 个）
src/utils/__tests__/         # 工具函数测试（2 个）
```

### 前端 E2E 测试

```bash
cd everything-admin-ui

# 运行所有 E2E 测试（headless 模式）
npm run test:e2e

# 交互式 UI 模式
npm run test:e2e:ui

# 查看测试报告
npm run test:e2e:report
```

E2E 测试覆盖场景：

| 规格文件                     | 覆盖内容      |
| ---------------------------- | ------------- |
| `auth.spec.ts`               | 登录/登出流程 |
| `dashboard.spec.ts`          | 仪表盘页面    |
| `user-management.spec.ts`    | 用户管理 CRUD |
| `role-management.spec.ts`    | 角色管理      |
| `dept-management.spec.ts`    | 部门管理      |
| `menu-management.spec.ts`    | 菜单管理      |
| `form-management.spec.ts`    | 表单管理      |
| `form-data.spec.ts`          | 表单数据      |
| `form-designer-full.spec.ts` | 表单设计器    |
| `form-menu-link.spec.ts`     | 表单菜单关联  |
| `notification.spec.ts`       | 通知管理      |
| `profile.spec.ts`            | 个人资料      |
| `config-management.spec.ts`  | 系统配置      |
| `log-login.spec.ts`          | 登录日志      |
| `log-operation.spec.ts`      | 操作日志      |
| `security.spec.ts`           | 安全测试      |
| `a11y.spec.ts`               | 可访问性检查  |
| `perf.spec.ts`               | 性能审计      |

### 后端测试

```bash
cd everything-admin

# 运行所有测试
mvn test

# 运行指定测试类
mvn test -Dtest=MenuServiceTest

# 运行指定模块测试
mvn test -pl everything-system
```

测试使用 JUnit 5 + Mockito + AssertJ，位于 `everything-system/src/test/java/com/everything/system/`。

### CI/CD

GitHub Actions 自动化流水线（`.github/workflows/ci.yml`）：

- **触发条件**：push 或 PR 到 `main` 分支
- **前端流水线**：pnpm install → lint → 单元测试 → Playwright E2E → 构建
- **后端流水线**：Java 17 (Temurin) → `mvn clean verify`

---

## 常见问题

### 后端启动失败

| 症状                | 原因         | 解决方案                                      |
| ------------------- | ------------ | --------------------------------------------- |
| `JWT_SECRET` 未设置 | 缺少环境变量 | 在 `.env` 中设置 `JWT_SECRET`（至少 32 字符） |
| 连接 3306 端口被拒  | MySQL 未启动 | `cd docker && docker-compose up -d mysql`     |
| 连接 6379 端口被拒  | Redis 未启动 | `cd docker && docker-compose up -d redis`     |
| MySQL 访问被拒      | 凭据错误     | 检查 `.env` 中的 `DB_USERNAME`/`DB_PASSWORD`  |
| 8088 端口被占用     | 其他进程占用 | `lsof -i :8088` 查找并终止进程                |

### 前端问题

| 症状             | 原因               | 解决方案                           |
| ---------------- | ------------------ | ---------------------------------- |
| API 返回 404     | 后端未启动         | 确认后端在 8088 端口运行           |
| CORS 错误        | 代理配置问题       | 检查 `vite.config.ts` 中的代理配置 |
| 页面空白         | 构建错误           | 运行 `npm run build` 检查错误      |
| WebSocket 未连接 | 后端 WS 端口不可用 | 确认 `/ws` 端点可访问              |

### 数据库问题

| 症状           | 原因             | 解决方案                                         |
| -------------- | ---------------- | ------------------------------------------------ |
| 表不存在       | 初始化脚本未执行 | `docker-compose down -v && docker-compose up -d` |
| 重启后数据丢失 | 数据卷未挂载     | 检查 `docker-compose.yml` 中的卷配置             |

### 回滚操作

#### 后端回滚

```bash
# 部署前备份
cp everything-system/target/everything-system-1.0.0-SNAPSHOT.jar \
   everything-system/target/everything-system-1.0.0-SNAPSHOT.jar.bak

# 回滚时使用备份
java -jar everything-system/target/everything-system-1.0.0-SNAPSHOT.jar.bak
```

#### 前端回滚

保留之前的 `dist/` 目录，替换部署目录即可。

#### 数据库回滚

```bash
docker exec -i everything-mysql mysql -u root -proot everything_admin < backup.sql
```

### 关键注意事项

- 修改 `JWT_SECRET` 会使所有现有 Token 失效
- 修改 `DB_*` 或 `REDIS_*` 环境变量需要重启后端
- 业务配置（S3 凭据等）存储在数据库 `sys_config` 表中，修改后立即生效，无需重启
- 生产环境务必设置强密码的 `JWT_SECRET` 和 `DB_PASSWORD`

---

## 相关文档

- [API 接口文档](./API.md) — 完整的 REST API 参考
- [环境变量文档](./ENV.md) — 环境变量详细说明
- [贡献指南](./CONTRIBUTING.md) — 开发环境搭建和代码规范
- [运维手册](./RUNBOOK.md) — 部署、监控和故障排查
