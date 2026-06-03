# everythingAdmin 功能差距分析与实施计划

**日期**: 2026-06-03
**当前完成度**: ~65-70%
**对标系统**: RuoYi-Vue-Pro, JeecgBoot, Ant Design Pro, Vben Admin

---

## 已实现功能清单

| # | 领域 | 功能 | 状态 | 备注 |
|---|------|------|------|------|
| 1 | 认证授权 | JWT 登录/登出 | 完整 | 支持验证码开关 |
| 2 | 认证授权 | RBAC 角色权限 | 完整 | 菜单+按钮级 |
| 3 | 认证授权 | 数据权限 (DataScope) | 完整 | 全部/本部门/本人/自定义 |
| 4 | 认证授权 | 在线用户管理 | 完整 | 强制下线 |
| 5 | 用户管理 | 用户 CRUD + 批量操作 | 完整 | Excel 导入导出 |
| 6 | 角色管理 | 角色 CRUD + 权限分配 | 完整 | 批量删除 |
| 7 | 菜单管理 | 树形菜单 CRUD | 完整 | 目录/菜单/按钮 |
| 8 | 部门管理 | 树形部门 CRUD | 完整 | Excel 导入导出 |
| 9 | 字典管理 | 数据字典 | 完整 | 类型+字典项 |
| 10 | 系统配置 | Key-Value 配置 | 完整 | 分组管理 |
| 11 | 定时任务 | Quartz 调度 | 完整 | 暂停/恢复/立即执行/日志 |
| 12 | 文件管理 | 上传/下载/预览 | 完整 | 支持 S3 (RustFS) |
| 13 | 代码生成 | 表导入/代码预览/下载 | 完整 | ZIP 打包 |
| 14 | 日志审计 | 登录日志 + 操作日志 | 完整 | @OperLog AOP |
| 15 | 监控 | 服务器监控 + Redis 管理 | 完整 | CPU/内存/JVM/磁盘 |
| 16 | 通知 | 用户通知系统 | 基础 | 未读计数/标记已读 |
| 17 | 自定义表单 | 低代码表单引擎 | 完整 | 设计器/模板/公开表单/菜单关联 |
| 18 | 仪表盘 | 统计面板 + 图表 | 完整 | ECharts 折线图/饼图 |
| 19 | 前端体验 | 深色模式 + i18n + 响应式 | 完整 | vue-i18n, useTheme |
| 20 | 安全 | 限流 + 安全头 + TraceId | 完整 | CSP, HSTS, RateLimit |
| 21 | API 文档 | Swagger/OpenAPI 3.0 | 完整 | 嵌入式 iframe |
| 22 | 数据导出 | Excel 导出中心 | 完整 | 用户/角色/部门/配置 |

---

## 缺失功能详细分析

### P0 — 企业级安全必需 (优先实施)

#### 1. 操作日志详情查看

**现状**: `LogOperationController` 只有分页列表接口，前端 `logOperation/index.vue` 只展示列表。
**差距**: 成熟系统支持查看请求参数、响应体、异常堆栈、耗时、IP 等详情。
**方案**:
- 后端: `OperLogAspect` 已捕获详细信息，需确保 `sys_log_operation` 表存储了 request_params, response_body, error_msg 字段
- 前端: 新增 `LogOperationDetail.vue` 弹窗组件，展示 JSON 格式的请求/响应数据
- 新增: 异常堆栈折叠展示、请求耗时颜色标识 (>3s 红色警告)

**工作量**: 0.5 天
**文件变更**:
- `everything-admin-ui/src/views/system/logOperation/index.vue` — 添加详情按钮和弹窗
- `everything-admin-ui/src/views/system/logOperation/components/LogDetailModal.vue` — 新建详情组件

---

#### 2. 数据回收站

**现状**: 使用 `deleted` 字段软删除，但无界面查看/恢复已删除数据。
**差距**: RuoYi 等系统提供回收站，支持查看、搜索、恢复、彻底删除。
**方案**:
- 后端: 新增 `RecycleController`，复用各 Service 的查询并过滤 `deleted=1`
- 新增接口: `GET /system/recycle/page?type=user|role|dept|...`, `PUT /system/recycle/restore/{type}/{id}`, `DELETE /system/recycle/{type}/{id}`
- 前端: 新增 `/system/recycle` 页面，按类型 Tab 切换，支持批量恢复/彻底删除
- 菜单: 在系统管理下新增"回收站"菜单项

**工作量**: 2 天
**文件变更**:
- `everything-system/.../controller/RecycleController.java` — 新建
- `everything-system/.../service/RecycleService.java` — 新建
- `everything-system/.../service/impl/RecycleServiceImpl.java` — 新建
- `everything-admin-ui/src/views/system/recycle/index.vue` — 新建
- `everything-admin-ui/src/api/modules/recycle.ts` — 新建

---

#### 3. API 限流配置化

**现状**: `RateLimitFilter` 硬编码限流规则。
**差距**: 应支持按接口/用户角色/IP 配置不同限流策略。
**方案**:
- 数据库: 新增 `sys_rate_limit` 表 (id, path_pattern, limit_count, limit_seconds, limit_type[ip|user|role], status)
- 后端: 重构 `RateLimitFilter` 从数据库读取规则，使用 Redis 滑动窗口计数
- 前端: 新增限流规则管理页面
- 热更新: 规则变更后自动刷新，无需重启

**工作量**: 2 天
**文件变更**:
- `V1.0.11__sys_rate_limit.sql` — 新建迁移
- `everything-system/.../entity/RateLimitRule.java` — 新建
- `everything-system/.../controller/RateLimitController.java` — 新建
- `everything-system/.../service/RateLimitService.java` — 新建
- `everything-system/.../filter/RateLimitFilter.java` — 重构
- `everything-admin-ui/src/views/system/rateLimit/index.vue` — 新建

---

#### 4. 多因素认证 (MFA/TOTP)

**现状**: 只有密码登录。
**差距**: 企业场景需要 TOTP (Google Authenticator) 二次验证。
**方案**:
- 数据库: `sys_user` 新增 `mfa_enabled`, `mfa_secret` 字段
- 后端: 集成 `java-totp` 库，新增 `/auth/mfa/bind`, `/auth/mfa/verify`, `/auth/mfa/enable` 接口
- 登录流程: 密码验证后，若用户启用 MFA 则返回 `requireMfa: true`，前端跳转验证码输入页
- 前端: 个人设置页新增 MFA 绑定 (扫码+验证码)、登录流程增加 MFA 验证步骤

**工作量**: 2 天
**文件变更**:
- `V1.0.12__user_mfa.sql` — 新建迁移
- `everything-system/.../controller/AuthController.java` — 新增 MFA 接口
- `everything-system/.../service/MfaService.java` — 新建
- `everything-admin-ui/src/views/login/MfaVerify.vue` — 新建
- `everything-admin-ui/src/views/profile/components/MfaSetup.vue` — 新建

---

#### 5. 密码策略管理

**现状**: 只有最小长度配置。
**差距**: 需要密码过期、历史密码检查、复杂度要求 (大小写+数字+特殊字符)。
**方案**:
- 数据库: 新增 `sys_password_policy` 表 (id, min_length, require_uppercase, require_digit, require_special, max_age_days, history_count, lock_attempts, lock_minutes)
- 后端: `UserService` 修改密码时校验策略，`AuthService` 登录时检查密码过期和锁定
- 前端: 新增密码策略管理页面，登录时密码过期提示修改

**工作量**: 2 天
**文件变更**:
- `V1.0.13__sys_password_policy.sql` — 新建迁移
- `everything-system/.../controller/PasswordPolicyController.java` — 新建
- `everything-system/.../service/PasswordPolicyService.java` — 新建
- `everything-admin-ui/src/views/system/passwordPolicy/index.vue` — 新建

---

#### 6. 登录失败锁定

**现状**: 无登录失败次数限制。
**差距**: 连续 N 次登录失败应锁定账户一段时间。
**方案**:
- 后端: `AuthService.login()` 中使用 Redis 记录失败次数，超过阈值返回锁定信息
- 数据库: `sys_user` 新增 `login_fail_count`, `lock_until` 字段
- 前端: 登录页显示剩余尝试次数、锁定倒计时
- 管理: 管理员可手动解锁

**工作量**: 1 天
**文件变更**:
- `everything-system/.../service/impl/AuthServiceImpl.java` — 修改登录逻辑
- `everything-admin-ui/src/views/login/index.vue` — 显示锁定信息

---

#### 7. 用户组管理

**现状**: 只有角色，没有用户组。
**差距**: 用户组可以更灵活地批量管理用户权限。
**方案**:
- 数据库: 新增 `sys_user_group`, `sys_user_group_member`, `sys_group_menu` 表
- 后端: 新增 `UserGroupController` 完整 CRUD + 成员管理 + 菜单权限分配
- 前端: 新增用户组管理页面，支持拖拽添加成员
- 权限: 用户最终权限 = 角色权限 ∪ 用户组权限

**工作量**: 3 天
**文件变更**:
- `V1.0.14__sys_user_group.sql` — 新建迁移
- `everything-system/.../entity/UserGroup.java` — 新建
- `everything-system/.../controller/UserGroupController.java` — 新建
- `everything-system/.../service/UserGroupService.java` — 新建
- `everything-admin-ui/src/views/system/userGroup/index.vue` — 新建
- `everything-admin-ui/src/api/modules/userGroup.ts` — 新建

---

### P1 — 功能完善

#### 8. 消息模板 + 多渠道推送

**现状**: 通知只有手动创建，缺少模板和推送渠道。
**差距**: 需要消息模板引擎和邮件/钉钉/企微推送。
**方案**:
- 数据库: 新增 `sys_message_template` (id, code, title_template, content_template, channel), `sys_message_channel` (id, type[email|dingtalk|wechat], config_json), `sys_message_log` (id, template_id, channel, receiver, status, error_msg)
- 后端: `MessageService` 支持模板渲染 + 多渠道发送 + 发送日志
- 前端: 消息模板管理、渠道配置、发送日志查看
- 集成: 通知创建时自动匹配模板和渠道推送

**工作量**: 4 天
**文件变更**:
- `V1.0.15__sys_message.sql` — 新建迁移
- `everything-system/.../entity/MessageTemplate.java` — 新建
- `everything-system/.../entity/MessageChannel.java` — 新建
- `everything-system/.../entity/MessageLog.java` — 新建
- `everything-system/.../controller/MessageTemplateController.java` — 新建
- `everything-system/.../controller/MessageChannelController.java` — 新建
- `everything-system/.../service/MessageService.java` — 新建
- `everything-system/.../service/impl/MessageServiceImpl.java` — 新建
- `everything-admin-ui/src/views/system/messageTemplate/index.vue` — 新建
- `everything-admin-ui/src/views/system/messageChannel/index.vue` — 新建
- `everything-admin-ui/src/views/system/messageLog/index.vue` — 新建

---

#### 9. 工作流引擎 (Flowable)

**现状**: 无工作流能力。
**差距**: 审批流/请假/报销等 OA 场景需要。
**方案**:
- 依赖: 引入 `flowable-spring-boot-starter`
- 后端: 流程定义管理、流程实例管理、任务管理、审批记录
- 前端: 流程设计器 (集成 bpmn.js)、我的待办/已办、审批详情页
- 集成: 与自定义表单关联，表单提交触发工作流

**工作量**: 10-15 天 (复杂功能)
**文件变更**:
- `pom.xml` — 添加 flowable 依赖
- `everything-system/.../controller/FlowController.java` — 新建
- `everything-system/.../controller/TaskController.java` — 新建
- `everything-system/.../service/FlowService.java` — 新建
- `everything-admin-ui/src/views/workflow/designer/index.vue` — 新建 (bpmn.js)
- `everything-admin-ui/src/views/workflow/todo/index.vue` — 新建
- `everything-admin-ui/src/views/workflow/done/index.vue` — 新建
- `everything-admin-ui/src/views/workflow/detail/index.vue` — 新建

---

#### 10. 多租户 (SaaS)

**现状**: 无租户概念。
**差距**: 需要租户隔离、租户管理、套餐管理。
**方案**:
- 数据库: 新增 `sys_tenant`, `sys_tenant_package` 表，所有业务表新增 `tenant_id` 字段
- 后端: MyBatis-Plus 租户拦截器 `TenantLineInnerInterceptor`，租户 CRUD + 套餐管理
- 前端: 租户管理页面、租户套餐 (菜单权限包)
- 隔离: 数据库级别或 Schema 级别隔离

**工作量**: 8-10 天
**文件变更**:
- `V1.0.16__sys_tenant.sql` — 新建迁移 (含所有业务表 tenant_id 字段)
- `everything-system/.../entity/Tenant.java` — 新建
- `everything-system/.../entity/TenantPackage.java` — 新建
- `everything-system/.../controller/TenantController.java` — 新建
- `everything-system/.../config/MyBatisPlusConfig.java` — 添加租户拦截器
- `everything-admin-ui/src/views/system/tenant/index.vue` — 新建
- `everything-admin-ui/src/views/system/tenantPackage/index.vue` — 新建

---

#### 11. 文件预览增强 (Office/PDF)

**现状**: 只有图片预览。
**差距**: 需要 Word/Excel/PDF/PPT 在线预览。
**方案**:
- 方案 A (推荐): 集成 kkFileView (独立部署)
- 方案 B: 前端集成 pdf.js (PDF) + xlsx.js (Excel) + mammoth.js (Word)
- 后端: 文件预览 URL 生成接口，支持预览 token 过期
- 前端: `FilePreviewDialog.vue` 增强，根据文件类型切换渲染器

**工作量**: 2-3 天
**文件变更**:
- `everything-system/.../controller/FileController.java` — 新增预览 URL 接口
- `everything-admin-ui/src/views/system/file/FilePreviewDialog.vue` — 重构增强
- `everything-admin-ui/package.json` — 添加 pdf.js, xlsx.js, mammoth.js

---

#### 12. 大文件分片上传

**现状**: 单次上传，大文件会超时。
**差距**: 需要分片上传 + 断点续传 + 秒传。
**方案**:
- 后端: 新增分片上传接口 `POST /system/file/upload/chunk`，合并接口 `POST /system/file/upload/merge`
- 使用文件 MD5 实现秒传 (已存在则跳过)
- Redis 记录已上传分片，支持断点续传
- 前端: 修改上传组件，大文件自动切片，显示分片进度

**工作量**: 3 天
**文件变更**:
- `everything-system/.../controller/FileController.java` — 新增分片上传接口
- `everything-system/.../service/FileService.java` — 新增分片上传方法
- `everything-system/.../service/impl/FileServiceImpl.java` — 实现分片逻辑
- `everything-admin-ui/src/components/common/ChunkUpload.vue` — 新建分片上传组件

---

#### 13. 操作审计增强 (数据变更 Diff)

**现状**: 操作日志只记录请求参数。
**差距**: 需要数据变更前后对比 (Before/After Diff)。
**方案**:
- 后端: `@OperLog` 注解增强，支持 `diffFields` 属性指定需要对比的字段
- `OperLogAspect` 在更新操作前查询旧数据，计算变更 diff 存入 `before_data`, `after_data` 字段
- 前端: 日志详情弹窗新增"数据变更"Tab，高亮显示变更字段

**工作量**: 2 天
**文件变更**:
- `everything-system/.../annotation/OperLog.java` — 增强注解
- `everything-system/.../aspect/OperLogAspect.java` — 增强切面
- `V1.0.17__log_diff_fields.sql` — 新增字段迁移
- `everything-admin-ui/src/views/system/logOperation/components/LogDetailModal.vue` — 新建

---

#### 14. 国际化语言包后台管理

**现状**: i18n 已实现前端切换，但语言包是硬编码的 JSON。
**差距**: 需要后台管理翻译条目。
**方案**:
- 数据库: 新增 `sys_i18n_locale` (id, locale_code, locale_name), `sys_i18n_message` (id, locale_id, message_key, message_value)
- 后端: 语言包 CRUD + 导入导出 JSON
- 前端: 语言包管理页面，支持在线编辑翻译
- 集成: 前端启动时从后端加载语言包 (带缓存)

**工作量**: 2 天
**文件变更**:
- `V1.0.18__sys_i18n.sql` — 新建迁移
- `everything-system/.../controller/I18nController.java` — 新建
- `everything-system/.../service/I18nService.java` — 新建
- `everything-admin-ui/src/views/system/i18n/index.vue` — 新建

---

#### 15. Excel 导入增强

**现状**: 有导入功能但缺少模板下载和错误反馈。
**差距**: 需要模板下载、错误行高亮、导入结果详情。
**方案**:
- 后端: 导入接口返回详细结果 (成功数、失败数、失败行及原因)
- 前端: 导入弹窗增加模板下载按钮、错误详情表格 (高亮失败行)、导入进度条
- 模板: 各导入功能提供标准模板 Excel 下载

**工作量**: 1.5 天
**文件变更**:
- `everything-system/.../service/ImportService.java` — 新建通用导入服务
- `everything-admin-ui/src/components/common/ImportDialog.vue` — 新建通用导入组件
- 各导入页面修改为使用新组件

---

### P2 — 体验提升

#### 16. 全站搜索 (Cmd+K)

**现状**: 无全局搜索。
**差距**: Vben Admin 等支持 Cmd+K 快速搜索菜单、用户、配置。
**方案**:
- 前端: 新增 `CommandPalette.vue` 组件，监听 Cmd+K / Ctrl+K 快捷键
- 搜索源: 侧边栏菜单 (标题+路径)、最近访问、收藏
- 后端 (可选): 新增 `/system/search` 接口支持跨实体搜索
- UI: 模态框 + 输入框 + 实时过滤结果列表

**工作量**: 1.5 天
**文件变更**:
- `everything-admin-ui/src/components/common/CommandPalette.vue` — 新建
- `everything-admin-ui/src/composables/useCommandPalette.ts` — 新建
- `everything-admin-ui/src/components/layout/index.vue` — 集成

---

#### 17. 标签页导航 (Tabs)

**现状**: 无多页签，切换页面需要重新加载。
**差距**: 所有成熟后台标配，支持 KeepAlive 缓存。
**方案**:
- 前端: 新增 `TabBar.vue` 组件放在 header 下方
- 路由: 监听路由变化自动添加 Tab，支持关闭/关闭其他/关闭全部/刷新当前
- KeepAlive: 使用 Vue `<KeepAlive>` 缓存已访问页面组件
- 持久化: Tab 列表存 localStorage，刷新后恢复
- 右键菜单: 关闭左侧/右侧/其他/刷新

**工作量**: 2 天
**文件变更**:
- `everything-admin-ui/src/components/layout/TabBar.vue` — 新建
- `everything-admin-ui/src/components/layout/index.vue` — 修改布局
- `everything-admin-ui/src/composables/useTabBar.ts` — 新建
- `everything-admin-ui/src/stores/tab.ts` — 新建

---

#### 18. 面包屑增强

**现状**: 有面包屑组件但功能基础。
**差距**: 需要可点击跳转、最后一级不链接、层级折叠。
**方案**:
- 修改 `Breadcrumb.vue`，支持点击跳转、最后一级纯文本
- 层级超过 3 层时折叠中间层级 (显示 ... 下拉菜单)

**工作量**: 0.5 天
**文件变更**:
- `everything-admin-ui/src/components/layout/Breadcrumb.vue` — 修改增强

---

#### 19. 仪表盘自定义 Widget

**现状**: 固定布局的仪表盘。
**差距**: 需要拖拽自定义 Widget。
**方案**:
- 依赖: 引入 `vue-grid-layout` 或 `gridstack.js`
- 数据库: 新增 `sys_dashboard_widget` (id, user_id, widget_type, x, y, w, h, config_json)
- 前端: Widget 组件库 (统计卡片/折线图/饼图/待办/最近活动/快捷操作)
- 支持: 拖拽排序、调整大小、添加/删除 Widget

**工作量**: 3-4 天
**文件变更**:
- `V1.0.19__sys_dashboard_widget.sql` — 新建迁移
- `everything-system/.../controller/DashboardWidgetController.java` — 新建
- `everything-admin-ui/src/views/dashboard/CustomDashboard.vue` — 新建
- `everything-admin-ui/src/views/dashboard/widgets/*.vue` — 各 Widget 组件

---

#### 20. 收藏/快捷方式

**现状**: 无收藏功能。
**差距**: 用户常用菜单快捷入口。
**方案**:
- 数据库: 新增 `sys_user_favorite` (id, user_id, menu_id, sort_order)
- 后端: `GET/POST/DELETE /system/user/favorites`
- 前端: 侧边栏顶部或仪表盘显示收藏菜单，支持拖拽排序

**工作量**: 1 天
**文件变更**:
- `V1.0.20__sys_user_favorite.sql` — 新建迁移
- `everything-system/.../controller/UserFavoriteController.java` — 新建
- `everything-admin-ui/src/components/layout/FavoriteMenus.vue` — 新建

---

#### 21. 操作引导 (Tour)

**现状**: 无新手引导。
**差距**: 新用户首次登录需要功能引导。
**方案**:
- 前端: 使用 Element Plus 的 `ElTour` 组件或 `shepherd.js`
- 配置: 引导步骤定义在 JSON 中，按页面分组
- 存储: `localStorage` 记录已完成的引导
- 触发: 首次登录自动触发，之后可在个人设置中重置

**工作量**: 1 天
**文件变更**:
- `everything-admin-ui/src/components/common/TourGuide.vue` — 新建
- `everything-admin-ui/src/composables/useTour.ts` — 新建
- `everything-admin-ui/src/config/tourSteps.ts` — 引导步骤配置

---

#### 22. 键盘快捷键

**现状**: 无全局快捷键。
**差距**: 效率工具型快捷键。
**方案**:
- 前端: 新增 `useKeyboardShortcuts` composable
- 快捷键: Cmd+K 搜索, Cmd+S 保存, Esc 关闭弹窗, Cmd+B 切换侧边栏, Cmd+/ 显示快捷键列表
- 配置: 可在设置中自定义快捷键
- 提示: 各按钮旁显示快捷键提示

**工作量**: 1 天
**文件变更**:
- `everything-admin-ui/src/composables/useKeyboardShortcuts.ts` — 新建
- `everything-admin-ui/src/config/shortcuts.ts` — 快捷键配置

---

#### 23. 实时在线状态 (WebSocket 增强)

**现状**: WebSocketConfig 已配置但未充分利用。
**差距**: 实时在线状态、消息推送。
**方案**:
- 后端: 用户登录/登出时广播状态变更到 `/topic/online`
- 前端: `useWebSocket` composable 监听在线状态变更，实时更新在线用户列表
- 通知: 新通知通过 WebSocket 实时推送到 `/queue/notification/{userId}`

**工作量**: 1.5 天
**文件变更**:
- `everything-system/.../service/impl/AuthServiceImpl.java` — 登录/登出广播
- `everything-system/.../service/impl/NotificationServiceImpl.java` — WebSocket 推送
- `everything-admin-ui/src/composables/useWebSocket.ts` — 增强

---

#### 24. 页面水印

**现状**: 无水印。
**差距**: 安全场景防截图。
**方案**:
- 前端: 新增 `useWatermark` composable，使用 Canvas 绘制水印
- 水印内容: 用户名 + 时间戳
- 配置: 系统配置中开关水印功能
- 实现: MutationObserver 防止水印被删除

**工作量**: 0.5 天
**文件变更**:
- `everything-admin-ui/src/composables/useWatermark.ts` — 新建
- `everything-admin-ui/src/components/layout/index.vue` — 集成

---

### P3 — 平台扩展能力

#### 25. API 版本管理

**现状**: 无版本控制。
**方案**: URL 路径版本 `/api/v1/`, `/api/v2/`，通过 Spring MVC 的 `RequestMappingHandlerMapping` 实现。
**工作量**: 1 天

#### 26. 第三方登录 (OAuth2)

**现状**: 只有账密登录。
**方案**: 集成 JustAuth 库，支持 GitHub/微信/钉钉/GitLab SSO。
**工作量**: 3 天

#### 27. API 网关集成

**现状**: 单体应用，无网关。
**方案**: Spring Cloud Gateway 统一鉴权、路由、限流。
**工作量**: 5 天

#### 28. 数据库备份管理

**现状**: 无备份管理。
**方案**: 定时备份 + 手动备份 + 恢复 + 备份策略配置。
**工作量**: 2 天

#### 29. 配置热更新

**现状**: sys_config 修改后需重启。
**方案**: ConfigService 监听 Redis Pub/Sub，配置变更时自动刷新缓存。
**工作量**: 1 天

#### 30. 代码生成器增强

**现状**: 只生成后端代码。
**方案**: 前端代码生成 + 在线编辑模板 + 自定义模板管理。
**工作量**: 3-4 天

#### 31. 数据可视化/报表

**现状**: 只有简单 ECharts 图表。
**方案**: 集成报表设计器 (如 JimuReport) 或自建图表配置。
**工作量**: 5-8 天

#### 32. 表单工作流

**现状**: 自定义表单无审批流。
**方案**: 自定义表单与 Flowable 工作流串联。
**工作量**: 5 天 (依赖 #9)

#### 33. 租户级数据隔离

**现状**: 无租户隔离。
**方案**: 自定义表单数据增加 tenant_id 隔离。
**工作量**: 2 天 (依赖 #10)

#### 34. 文件版本管理

**现状**: 文件无版本概念。
**方案**: 文件增加版本号，支持查看历史和回滚。
**工作量**: 2 天

---

### P4 — 前端工程化

#### 35. Mock 数据服务

**方案**: 引入 MSW (Mock Service Worker) 或 Vite 插件 mock。
**工作量**: 1 天

#### 36. 骨架屏 (Skeleton)

**方案**: 各列表页和详情页添加 ElSkeleton 占位。
**工作量**: 1 天

#### 37. 错误边界 (ErrorBoundary)

**方案**: Vue ErrorCaptured + 全局错误页面。
**工作量**: 0.5 天

#### 38. 请求重试/取消

**方案**: Axios 拦截器增加重试 (axios-retry) 和重复请求取消。
**工作量**: 0.5 天

#### 39. 性能监控 (前端 Web Vitals)

**方案**: 集成 web-vitals 库，上报 FCP/LCP/CLS/INP。
**工作量**: 1 天

#### 40. E2E 测试覆盖扩展

**方案**: 补充 Playwright 测试覆盖核心流程 (登录→用户管理→权限分配→表单)。
**工作量**: 3 天

---

## 实施路线图

### Phase 1: 安全加固 (预计 2-3 周)

| 序号 | 功能 | 工作量 | 依赖 |
|------|------|--------|------|
| 1 | 操作日志详情查看 | 0.5 天 | 无 |
| 6 | 登录失败锁定 | 1 天 | 无 |
| 5 | 密码策略管理 | 2 天 | 无 |
| 4 | MFA/TOTP 多因素认证 | 2 天 | 无 |
| 2 | 数据回收站 | 2 天 | 无 |
| 3 | API 限流配置化 | 2 天 | 无 |
| 24 | 页面水印 | 0.5 天 | 无 |
| | **小计** | **10 天** | |

### Phase 2: 体验提升 (预计 2-3 周)

| 序号 | 功能 | 工作量 | 依赖 |
|------|------|--------|------|
| 17 | 标签页导航 (Tabs) | 2 天 | 无 |
| 16 | 全站搜索 (Cmd+K) | 1.5 天 | 无 |
| 18 | 面包屑增强 | 0.5 天 | 无 |
| 15 | Excel 导入增强 | 1.5 天 | 无 |
| 23 | WebSocket 实时增强 | 1.5 天 | 无 |
| 20 | 收藏/快捷方式 | 1 天 | 无 |
| 22 | 键盘快捷键 | 1 天 | 无 |
| 21 | 操作引导 (Tour) | 1 天 | 无 |
| 13 | 操作审计 Diff | 2 天 | 无 |
| 14 | 语言包后台管理 | 2 天 | 无 |
| 11 | 文件预览增强 | 2 天 | 无 |
| 36 | 骨架屏 | 1 天 | 无 |
| 37 | 错误边界 | 0.5 天 | 无 |
| 38 | 请求重试/取消 | 0.5 天 | 无 |
| | **小计** | **18 天** | |

### Phase 3: 功能扩展 (预计 3-4 周)

| 序号 | 功能 | 工作量 | 依赖 |
|------|------|--------|------|
| 12 | 大文件分片上传 | 3 天 | 无 |
| 8 | 消息模板 + 多渠道推送 | 4 天 | 无 |
| 7 | 用户组管理 | 3 天 | 无 |
| 19 | 仪表盘自定义 Widget | 3 天 | 无 |
| 29 | 配置热更新 | 1 天 | 无 |
| 28 | 数据库备份管理 | 2 天 | 无 |
| 30 | 代码生成器增强 | 3 天 | 无 |
| 26 | 第三方登录 (OAuth2) | 3 天 | 无 |
| 40 | E2E 测试覆盖 | 3 天 | 无 |
| | **小计** | **25 天** | |

### Phase 4: 平台能力 (预计 4-6 周)

| 序号 | 功能 | 工作量 | 依赖 |
|------|------|--------|------|
| 9 | 工作流引擎 (Flowable) | 10 天 | 无 |
| 10 | 多租户 (SaaS) | 8 天 | 无 |
| 32 | 表单工作流 | 5 天 | #9 |
| 33 | 租户级数据隔离 | 2 天 | #10 |
| 31 | 数据可视化/报表 | 5 天 | 无 |
| 27 | API 网关集成 | 5 天 | 无 |
| 34 | 文件版本管理 | 2 天 | 无 |
| 39 | 前端性能监控 | 1 天 | 无 |
| | **小计** | **38 天** | |

---

## 总工作量估算

| Phase | 工作量 | 累计 |
|-------|--------|------|
| Phase 1: 安全加固 | 10 天 | 10 天 |
| Phase 2: 体验提升 | 18 天 | 28 天 |
| Phase 3: 功能扩展 | 25 天 | 53 天 |
| Phase 4: 平台能力 | 38 天 | 91 天 |
| **总计** | **91 天** | ~4.5 个月 (单人) |

---

## 技术选型参考

| 功能 | 推荐方案 | 备选 |
|------|----------|------|
| 工作流 | Flowable 7.x | Activiti 7 |
| 多租户 | MyBatis-Plus TenantLine | Schema 隔离 |
| 文件预览 | kkFileView | 前端 pdf.js + mammoth.js |
| 第三方登录 | JustAuth | Spring Security OAuth2 Client |
| 报表 | JimuReport | Apache Superset |
| 表格拖拽 | vue-grid-layout | gridstack.js |
| 全局搜索 | 自定义 CommandPalette | Algolia DocSearch |
| Mock | MSW | vite-plugin-mock |
| MFA | java-otp (devsprint/java-otp) | Google Authenticator lib |
| 邮件 | Spring Boot Mail + Thymeleaf | - |
| 钉钉/企微 | HTTP 调用 SDK | JustAuth |

---

## 风险评估

| 风险 | 影响 | 概率 | 缓解措施 |
|------|------|------|----------|
| 工作流引擎复杂度高 | 高 | 高 | 先实现简单审批流，逐步迭代 |
| 多租户改造侵入性大 | 高 | 中 | 提前规划，使用拦截器而非改所有 SQL |
| 第三方登录审批周期长 | 中 | 中 | 提前申请 OAuth App，先开发后对接 |
| 性能退化 (新功能增加查询) | 中 | 中 | 每个 Phase 做性能基准测试 |
| 前端包体积增长 | 低 | 高 | 路由懒加载 + 按需引入 |
