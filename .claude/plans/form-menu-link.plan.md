# Plan: 表单管理 × 菜单管理 关联

**Complexity**: Medium
**Estimated**: 后端 3-4h + 前端 4-5h + 测试 2-3h = 9-12h

## Summary

将自定义表单与菜单系统关联，使管理员可以将设计好的表单「发布」为侧边栏菜单项，用户通过导航直接访问和填写表单。核心思路：新增通用 `FormRender.vue` 渲染组件，菜单通过 `form_key` 字段关联表单。

## Patterns to Mirror

| Category | Source | Pattern |
|---|---|---|
| 菜单创建 | `V1.0.3__gen_menu.sql:1-4` | INSERT INTO sys_menu + 自动授权超管 |
| Entity 字段 | `Menu.java:29` | private String 字段，Lombok @Data |
| Service 异常 | `MenuServiceImpl.java:43` | throw new ServiceException("消息") |
| 前端弹窗 | `FormModal.vue` | defineExpose({ open }) + emit('refresh') |
| API 模块 | `formDefinition.ts` | export const xxxApi = { method: () => request.get/post(...) } |
| i18n | `locales/zh.ts` | 嵌套对象 form.xxx |

## Files to Change

| File | Action | Why |
|---|---|---|
| `sql/V1.0.9__sys_menu_form_key.sql` | CREATE | ALTER TABLE 加 form_key 字段 + 注释 |
| `entity/Menu.java` | UPDATE | 新增 formKey 字段 |
| `service/impl/MenuServiceImpl.java` | UPDATE | buildTree 输出 formKey；新增 publishFormAsMenu 方法 |
| `service/MenuService.java` | UPDATE | 新增接口方法 |
| `controller/MenuController.java` | UPDATE | 新增发布表单为菜单的端点 |
| `controller/SysFormDefinitionController.java` | UPDATE | 新增查询关联菜单的端点 |
| `api/types/index.ts` | UPDATE | Menu 接口加 formKey |
| `api/modules/menu.ts` | UPDATE | 新增 publishForm 方法 |
| `api/modules/formDefinition.ts` | UPDATE | 新增 getMenuByFormId 方法 |
| `views/system/form/index.vue` | UPDATE | 操作列加「发布菜单」按钮 |
| `views/system/form/components/PublishMenuDialog.vue` | CREATE | 发布菜单弹窗 |
| `views/system/menu/components/MenuModal.vue` | UPDATE | 类型=C 时加表单选择器 |
| `views/system/form/render.vue` | CREATE | 通用表单渲染页面 |
| `router/index.ts` | UPDATE | 注册 form/render 路由 |
| `i18n/locales/zh.ts` | UPDATE | 新增翻译 key |
| `i18n/locales/en.ts` | UPDATE | 新增翻译 key |

---

## Phase 1: 数据库 + 后端 Entity

### Task 1.1: 创建数据库迁移脚本
- **文件**: `everything-admin/everything-system/src/main/resources/sql/V1.0.9__sys_menu_form_key.sql`
- **内容**:
  ```sql
  -- 菜单关联表单：新增 form_key 字段
  ALTER TABLE sys_menu ADD COLUMN form_key VARCHAR(100) DEFAULT NULL COMMENT '关联表单key' AFTER component;
  ALTER TABLE sys_menu ADD INDEX idx_form_key (form_key);
  ```
- **验证**: `docker exec -i mysql mysql -uroot -proot everything_admin -e "DESCRIBE sys_menu" | grep form_key`

### Task 1.2: 更新 Menu Entity
- **文件**: `everything-admin/everything-system/src/main/java/com/everything/system/entity/Menu.java`
- **变更**: 在 `component` 字段后新增 `private String formKey;`
- **验证**: `mvn -pl everything-system compile`

---

## Phase 2: 后端 Service + Controller

### Task 2.1: 更新 MenuService 接口
- **文件**: `everything-admin/everything-system/src/main/java/com/everything/system/service/MenuService.java`
- **新增方法**:
  ```java
  void publishFormAsMenu(Long parentId, String formKey, String formName, String icon, Integer sort);
  ```
- **验证**: 编译通过

### Task 2.2: 更新 MenuServiceImpl
- **文件**: `everything-admin/everything-system/src/main/java/com/everything/system/service/impl/MenuServiceImpl.java`
- **变更**:
  1. `buildChildren` 方法中 `node.put("formKey", menu.getFormKey())`（约 line 190）
  2. 新增 `publishFormAsMenu` 实现：
     - 查询 formKey 是否已有菜单，有则抛 ServiceException
     - 创建 Menu 记录：type=C, component="system/form/render", path="system/form/render"
     - 自动授权超级管理员角色（role_id=1）
- **镜像**: 参考 `V1.0.3__gen_menu.sql` 的菜单创建 + 授权模式
- **验证**: 编译通过

### Task 2.3: 更新 MenuController
- **文件**: `everything-admin/everything-system/src/main/java/com/everything/system/controller/MenuController.java`
- **新增端点**:
  ```java
  @Operation(summary = "发布表单为菜单")
  @OperLog("发布表单为菜单")
  @PreAuthorize("hasAuthority('system:menu:add')")
  @PostMapping("/publish-form")
  public Result<Void> publishFormAsMenu(@RequestBody PublishFormMenuDTO dto)
  ```
- **新增 DTO**: 创建 `PublishFormMenuDTO` record(parentId, formKey, formName, icon, sort)
- **验证**: 编译通过

### Task 2.4: 更新 SysFormDefinitionController
- **文件**: `everything-admin/everything-system/src/main/java/com/everything/system/controller/SysFormDefinitionController.java`
- **新增端点**:
  ```java
  @Operation(summary = "获取表单关联的菜单")
  @GetMapping("/{id}/menu")
  public Result<Menu> getMenuByFormId(@PathVariable Long id)
  ```
  - 通过 formDefinition 查询 formKey，再查 Menu 表
- **验证**: 编译通过

---

## Phase 3: 前端类型 + API

### Task 3.1: 更新 TypeScript 类型
- **文件**: `everything-admin-ui/src/api/types/index.ts`
- **变更**: Menu 接口新增 `formKey?: string`
- **验证**: `npm run build` 类型检查通过

### Task 3.2: 更新 Menu API 模块
- **文件**: `everything-admin-ui/src/api/modules/menu.ts`
- **新增**:
  ```typescript
  publishForm: (data: { parentId: number; formKey: string; formName: string; icon?: string; sort?: number }) =>
    request.post('/system/menu/publish-form', data),
  ```
- **验证**: 类型检查通过

### Task 3.3: 更新 FormDefinition API 模块
- **文件**: `everything-admin-ui/src/api/modules/formDefinition.ts`
- **新增**:
  ```typescript
  getMenuByFormId: (id: number) =>
    request.get(`/system/form/definition/${id}/menu`),
  ```
- **验证**: 类型检查通过

---

## Phase 4: 前端 — 发布表单为菜单

### Task 4.1: 创建 PublishMenuDialog 组件
- **文件**: `everything-admin-ui/src/views/system/form/components/PublishMenuDialog.vue`
- **功能**:
  - 弹窗选择：父菜单目录（el-tree-select）、图标（icon picker，复用 MenuModal 的模式）、排序
  - 确认后调用 `menuApi.publishForm()`
  - 成功后 emit('refresh')
- **镜像**: 复用 `MenuModal.vue` 的图标选择器模式（line 39-63）
- **验证**: 组件可正常打开/关闭

### Task 4.2: 更新表单列表页
- **文件**: `everything-admin-ui/src/views/system/form/index.vue`
- **变更**:
  1. import PublishMenuDialog + Promotion 图标
  2. 操作列新增「发布菜单」按钮（line 57-74 区域）
  3. template 中添加 `<PublishMenuDialog ref="publishMenuRef" @refresh="loadData" />`
- **验证**: 页面正常渲染，按钮可点击

### Task 4.3: 更新 i18n
- **文件**: `everything-admin-ui/src/i18n/locales/zh.ts` + `en.ts`
- **新增 key**:
  ```
  form.publishMenu: 发布为菜单 / Publish as Menu
  form.publishMenuSuccess: 发布成功 / Published successfully
  form.publishMenuDuplicate: 该表单已发布为菜单 / This form is already published
  form.selectParentMenu: 请选择父菜单 / Please select parent menu
  form.menuName: 菜单名称 / Menu Name
  form.formKey: 关联表单 / Linked Form
  ```
- **验证**: 页面无翻译缺失

---

## Phase 5: 前端 — 菜单关联表单

### Task 5.1: 更新 MenuModal
- **文件**: `everything-admin-ui/src/views/system/menu/components/MenuModal.vue`
- **变更**:
  1. form reactive 新增 `formKey: ''`
  2. 当 `form.type === 'C'` 时，显示「关联表单」下拉选择器（在组件路径字段之后）
  3. 选择表单后自动填充：`form.component = 'system/form/render'`，`form.formKey = 选中的 formKey`
  4. 加载可选表单列表：调用 `formDefinitionApi.page({ status: 1, pageSize: 999 })`
  5. handleClose 重置 formKey
  6. handleSubmit 时 formKey 随 Menu 对象一起提交
- **验证**: 编辑菜单时可选择关联表单，选择后 component 自动填充

---

## Phase 6: 前端 — 表单渲染页面

### Task 6.1: 创建 FormRender 页面
- **文件**: `everything-admin-ui/src/views/system/form/render.vue`
- **功能**:
  - 从 `route.query.formKey` 获取 formKey
  - 调用 `publicFormApi.getByKey(formKey)` 加载表单定义
  - 使用 `DynamicForm` 组件渲染表单
  - 提交时使用认证 API `formDataApi.create()`（携带用户 token）
  - 提交成功显示成功提示
  - 加载中 / 表单不存在 / 表单已禁用 状态处理
- **镜像**: 复用 `views/public/FormSubmit.vue` 的渲染逻辑
- **验证**: 访问 `/system/form/render?formKey=test` 可正常渲染表单

### Task 6.2: 注册路由
- **文件**: `everything-admin-ui/src/router/index.ts`
- **变更**: 在 layout children 中新增:
  ```typescript
  {
    path: 'system/form/render',
    name: 'FormRender',
    component: () => import('@/views/system/form/render.vue'),
    meta: { title: '表单', requiresAuth: true }
  }
  ```
- **验证**: 路由可正常访问

### Task 6.3: 侧边栏导航适配
- **文件**: `everything-admin-ui/src/components/layout/components/SidebarMenuItem.vue`
- **检查**: el-menu 的 router 模式使用 `'/' + menu.path` 导航
- **可能变更**: 如果菜单 path 设为 `system/form/render`，点击后导航到 `/system/form/render`
- **需确认**: formKey 如何传递 — 通过菜单的 path 带参数，或在 FormRender 页面中从菜单树查找
- **推荐方案**: FormRender 页面加载时，从 `userStore.menus` 中查找当前 path 对应的 formKey
- **验证**: 侧边栏点击表单菜单可正确导航并渲染

---

## Phase 7: 删除关联保护

### Task 7.1: 删除表单时检查菜单关联
- **文件**: `everything-admin/everything-system/src/main/java/com/everything/system/service/impl/SysFormDefinitionServiceImpl.java`
- **变更**: `deleteCascade` 方法中，查询 sys_menu 是否有引用此 formKey 的记录，有则抛出 ServiceException 提示先删除菜单
- **验证**: 删除已发布为菜单的表单时，后端返回错误提示

### Task 7.2: 菜单删除不影响表单
- **现状**: 已满足，菜单删除逻辑只清理 sys_role_menu，不涉及表单
- **验证**: 删除菜单后表单数据仍在

---

## Phase 8: 测试

### Task 8.1: 后端单元测试
- **文件**: `everything-admin/everything-system/src/test/java/com/everything/system/service/MenuServiceTest.java`（新建或更新）
- **测试用例**:
  - `publishFormAsMenu_正常发布` — 创建菜单并验证 formKey
  - `publishFormAsMenu_重复发布_抛异常` — 同一 formKey 发布两次
  - `buildTree_包含formKey` — 验证树节点输出 formKey

### Task 8.2: 前端单元测试
- **测试用例**:
  - PublishMenuDialog 打开/关闭
  - FormRender 加载表单、提交表单

### Task 8.3: E2E 测试
- **流程**:
  1. 登录 → 进入表单管理
  2. 创建表单 → 设计字段 → 保存
  3. 点击「发布菜单」→ 选择父目录 → 确认
  4. 刷新页面 → 侧边栏出现新菜单
  5. 点击菜单 → 表单渲染页面 → 填写提交
  6. 进入表单数据 → 验证数据已记录

---

## Validation

```bash
# 后端编译
cd everything-admin && mvn -pl everything-system clean compile

# 后端测试
mvn -pl everything-system test

# 前端类型检查
cd everything-admin-ui && npm run build

# 前端测试
npm run test

# E2E
npm run test:e2e
```

## Risks

| Risk | Likelihood | Mitigation |
|---|---|---|
| 删除表单后菜单成为死链 | 中 | Task 7.1: 删除前检查关联菜单 |
| form_key 修改后菜单失效 | 低 | form_key 编辑时同步更新关联菜单 |
| 路由冲突（form/render vs form/index） | 低 | 使用独立路径 system/form/render |
| 大量表单时下拉选择器性能 | 低 | 使用搜索 + 分页加载 |

## Acceptance

- [ ] 数据库 form_key 字段已添加
- [ ] 后端编译通过
- [ ] 前端构建通过
- [ ] 表单列表页可「发布为菜单」
- [ ] 菜单编辑弹窗可「关联表单」
- [ ] 侧边栏显示表单菜单项
- [ ] 点击菜单可渲染并提交表单
- [ ] 删除表单时有菜单关联保护
- [ ] 所有测试通过
