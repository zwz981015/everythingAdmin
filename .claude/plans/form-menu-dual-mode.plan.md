# Plan: 表单发布为菜单 — 支持数据管理 + 表单填写两种模式

**Complexity**: Medium
**Estimated**: 后端 2-3h + 前端 4-5h + 测试 2-3h = 8-11h

## Summary

发布表单为菜单时，管理员可选择两种模式：
- **数据管理 (data)**：点击进入该表单的数据列表页，支持增删改查、搜索、导出
- **表单填写 (render)**：点击进入表单填写页，用户填写并提交

两种模式复用同一个发布入口（PublishMenuDialog），通过 `menu_mode` 字段区分路由目标。

## 模式对比

| 模式 | 路由 | 目标页面 | 用途 |
|---|---|---|---|
| `data` | `system/form-data/:formKey` | 新建 FormDataByFormKey.vue | 管理员管理已提交数据 |
| `render` | `system/form/render/:formKey` | 已有 render.vue | 用户填写提交表单 |

## Patterns to Mirror

| Category | Source | Pattern |
|---|---|---|
| Entity 新字段 | `Menu.java:33` `formKey` | `private String 字段` |
| 路由带参 | `router/index.ts:158` | `:formKey` 动态路由 |
| 数据 CRUD | `data.vue` | formDataApi + DynamicForm + el-table |
| 发布弹窗 | `PublishMenuDialog.vue` | defineExpose({ open }) |
| i18n | `zh.ts:697` | `form.xxx: '中文'` |

## Files to Change

| File | Action | Why |
|---|---|---|
| `V1.0.9__sys_menu_form_key.sql` | UPDATE | 新增 `menu_mode` 字段 |
| `Menu.java` | UPDATE | 新增 `menuMode` 字段 |
| `MenuServiceImpl.java` | UPDATE | `publishFormAsMenu` 接收并存储 menuMode，按 mode 设置不同 path |
| `MenuController.java` | UPDATE | `PublishFormMenuDTO` 新增 menuMode |
| `PublishFormMenuDTO.java` | UPDATE | 新增 menuMode 字段 |
| `SysFormDefinitionController.java` | UPDATE | 新增 `GET /key/{formKey}/detail` 带权限端点 |
| `SysFormDefinitionService.java` | UPDATE | 新增 `getDetailByKey` |
| `SysFormDefinitionServiceImpl.java` | UPDATE | 实现 `getDetailByKey` |
| `FormDataByFormKey.vue` | CREATE | 通过 formKey 自动加载的数据管理列表页 |
| `router/index.ts` | UPDATE | 注册 `system/form-data/:formKey` 路由 |
| `types/index.ts` | UPDATE | Menu 接口加 menuMode |
| `menu.ts` | UPDATE | publishForm 参数加 menuMode |
| `PublishMenuDialog.vue` | UPDATE | 新增模式选择器（数据管理/表单填写） |
| `MenuModal.vue` | UPDATE | 关联表单时可选模式；path 根据模式设置 |
| `render.vue` | UPDATE | route.params 修复 |
| `zh.ts` / `en.ts` | UPDATE | 新增 i18n keys |
| 测试文件 | UPDATE | 补充测试 |

---

## Phase 1: 数据库 + Entity

### Task 1.1: 迁移脚本新增 menu_mode 字段
- **文件**: `sql/V1.0.9__sys_menu_form_key.sql`（追加）
- **SQL**:
  ```sql
  ALTER TABLE sys_menu ADD COLUMN menu_mode VARCHAR(20) DEFAULT 'data' COMMENT '菜单模式: data=数据管理, render=表单填写' AFTER form_key;
  ```
- **验证**: `docker exec mysql ... DESCRIBE sys_menu`

### Task 1.2: Menu Entity 新增 menuMode
- **文件**: `Menu.java`
- **变更**: `formKey` 后新增 `private String menuMode;`
- **验证**: 编译通过

---

## Phase 2: 后端 — 发布接口支持 menuMode

### Task 2.1: 更新 DTO
- **文件**: `PublishFormMenuDTO.java`
- **变更**: record 新增 `String menuMode` 参数
- **验证**: 编译通过

### Task 2.2: 更新 MenuService + Impl
- **文件**: `MenuService.java` + `MenuServiceImpl.java`
- **变更**:
  - 接口方法新增 `menuMode` 参数
  - 实现中按 menuMode 设置不同 path：
    - `data` → `"system/form-data/" + formKey`
    - `render` → `"system/form/render/" + formKey`
  - 存储 `menu.setMenuMode(menuMode)`
- **验证**: 编译通过

### Task 2.3: 更新 Controller
- **文件**: `MenuController.java`
- **变更**: `publishFormAsMenu` 方法传递 menuMode
- **验证**: 编译通过

---

## Phase 3: 后端 — formKey 查询详情端点

### Task 3.1: Service 层
- **文件**: `SysFormDefinitionService.java` + `Impl`
- **新增**: `FormDefinitionDetailVO getDetailByKey(String formKey)`
- **逻辑**: 按 formKey 查 definition（status=1），再查 fields，返回 VO
- **异常**: 不存在或禁用时抛 ServiceException
- **验证**: 编译通过

### Task 3.2: Controller 层
- **文件**: `SysFormDefinitionController.java`
- **新增端点**:
  ```java
  @GetMapping("/key/{formKey}/detail")
  @PreAuthorize("hasAuthority('system:form:definition:query')")
  public Result<FormDefinitionDetailVO> getDetailByKey(@PathVariable String formKey)
  ```
- **验证**: 编译通过

---

## Phase 4: 前端 — FormDataByFormKey 数据管理页

### Task 4.1: 创建组件
- **文件**: `everything-admin-ui/src/views/system/form/FormDataByFormKey.vue`
- **功能**:
  1. `route.params.formKey` 获取 formKey
  2. 调用 `formDefinitionApi.getDetailByKey(formKey)` 加载表单定义 + 字段
  3. 自动加载数据列表 `formDataApi.page({ formId })`
  4. 完整 CRUD：表格、新增、编辑、删除、批量删除、搜索、排序、导出
  5. 不显示表单选择下拉（已通过 formKey 确定）
  6. 页面标题 = 表单名称
- **复用**: 复制 `data.vue` 核心逻辑并适配（去掉表单选择器，formKey 自动加载）
- **验证**: 组件可渲染

### Task 4.2: 注册路由
- **文件**: `router/index.ts`
- **新增**:
  ```typescript
  {
    path: 'system/form-data/:formKey',
    name: 'FormDataByFormKey',
    component: () => import('@/views/system/form/FormDataByFormKey.vue'),
    meta: { title: '表单数据', requiresAuth: true }
  }
  ```
- **验证**: 路由可访问

---

## Phase 5: 前端 — 发布弹窗支持模式选择

### Task 5.1: 更新 PublishMenuDialog
- **文件**: `PublishMenuDialog.vue`
- **变更**:
  1. 新增模式选择 radio：`data`（数据管理）/ `render`（表单填写）
  2. 表单 reactive 新增 `menuMode: 'data'`
  3. 提交时传递 `menuMode` 给 `menuApi.publishForm()`
  4. 选 render 模式时显示提示："用户将直接填写表单，不显示数据列表"
- **验证**: 弹窗可选择模式

### Task 5.2: 更新前端类型和 API
- **文件**: `types/index.ts` — Menu 接口加 `menuMode?: string`
- **文件**: `menu.ts` — publishForm 参数加 `menuMode?: string`
- **验证**: 类型检查通过

### Task 5.3: 更新 MenuModal
- **文件**: `MenuModal.vue`
- **变更**:
  1. form reactive 新增 `menuMode: 'data'`
  2. 关联表单选择后，显示模式选择 radio
  3. `onFormSelect` 按 menuMode 设置不同 path
  4. 编辑已有菜单时加载并显示 menuMode
- **验证**: 关联表单时可选模式

---

## Phase 6: 前端 — i18n

### Task 6.1: 新增翻译 keys
- **文件**: `zh.ts` + `en.ts`
- **新增**:
  ```
  form.menuMode: 菜单模式 / Menu Mode
  form.menuModeData: 数据管理 / Data Management
  form.menuModeRender: 表单填写 / Form Submission
  form.menuModeDataDesc: 显示数据列表，支持增删改查 / Show data list with CRUD
  form.menuModeRenderDesc: 用户填写并提交表单 / User fills and submits form
  form.selectLinkedForm: 请选择关联表单 / Select linked form
  ```

---

## Phase 7: 顺便修复 render.vue

### Task 7.1: 路由参数优化
- **文件**: `render.vue`
- **变更**: `route.path.split('/').pop()` → `route.params.formKey as string`

---

## Phase 8: 测试

### Task 8.1: 后端测试
- `publishFormAsMenu_modeData_pathCorrect` — mode=data 时 path 为 `system/form-data/{formKey}`
- `publishFormAsMenu_modeRender_pathCorrect` — mode=render 时 path 为 `system/form/render/{formKey}`
- `getDetailByKey_success` — 正常返回
- `getDetailByKey_notFound` — 抛异常
- `buildTree_containsMenuMode` — 树节点包含 menuMode

### Task 8.2: 前端测试
- `FormDataByFormKey` 加载、CRUD 操作
- `PublishMenuDialog` 模式选择
- `MenuModal` 按模式设置 path

### Task 8.3: E2E 测试
1. 发布表单为菜单（数据管理模式）→ 侧边栏出现 → 点击进入数据列表 → 增删改查
2. 发布表单为菜单（表单填写模式）→ 侧边栏出现 → 点击进入表单填写页 → 提交成功
3. MenuModal 关联表单时可选模式

## Validation

```bash
cd everything-admin && mvn -pl everything-system clean compile && mvn -pl everything-system test
cd everything-admin-ui && npm run build && npm run test && npm run test:e2e
```

## Risks

| Risk | Likelihood | Mitigation |
|---|---|---|
| data.vue 逻辑复杂提取困难 | 中 | 直接复制适配，不重构原 data.vue |
| 已发布菜单缺 menuMode 值 | 中 | SQL 默认值 `'data'` + 迁移更新 |
| 两种模式路由冲突 | 低 | 路径不同：`form-data` vs `form/render` |

## Acceptance

- [ ] `menu_mode` 字段写入数据库
- [ ] 发布弹窗可选择「数据管理」或「表单填写」模式
- [ ] 数据管理模式：点击菜单进入数据列表页，完整 CRUD
- [ ] 表单填写模式：点击菜单进入表单填写页（已有功能）
- [ ] MenuModal 关联表单时支持模式选择
- [ ] 已有 `data.vue` 共享页面不受影响
- [ ] render.vue 路由参数修复
- [ ] 全部测试通过

---

## 现状分析（参考）

| 组件 | 现状 | 说明 |
|---|---|---|
| `render.vue` | 当前发布菜单目标页 | 只能填写提交，不能查看/管理已提交数据 |
| `data.vue` | 完整的数据管理页（共享） | 需手动从下拉框选表单，不支持 formKey 路由 |
| `SysFormDataController` | 完整 CRUD 端点 | page/getById/create/update/delete/batchDelete/export |
| `DynamicForm` | 表单渲染组件 | 支持 12 种字段类型，支持 edit 模式（预填数据） |
| `formDataApi` | 前端 API 模块 | 7 个端点，覆盖所有 CRUD 操作 |
| `formDefinitionApi.getDetailByKey` | **不存在** | 需新建带权限端点 |

## 关键文件路径（参考）

| 用途 | 路径 |
|---|---|
| Menu Entity | `everything-admin/everything-system/src/main/java/com/everything/system/entity/Menu.java` |
| MenuService | `everything-admin/everything-system/src/main/java/com/everything/system/service/MenuService.java` |
| MenuServiceImpl | `everything-admin/everything-system/src/main/java/com/everything/system/service/impl/MenuServiceImpl.java` |
| MenuController | `everything-admin/everything-system/src/main/java/com/everything/system/controller/MenuController.java` |
| PublishFormMenuDTO | `everything-admin/everything-system/src/main/java/com/everything/system/dto/PublishFormMenuDTO.java` |
| SysFormDefinitionController | `everything-admin/everything-system/src/main/java/com/everything/system/controller/SysFormDefinitionController.java` |
| SysFormDefinitionService | `everything-admin/everything-system/src/main/java/com/everything/system/service/SysFormDefinitionService.java` |
| SysFormDefinitionServiceImpl | `everything-admin/everything-system/src/main/java/com/everything/system/service/impl/SysFormDefinitionServiceImpl.java` |
| SQL 迁移 | `everything-admin/everything-system/src/main/resources/sql/V1.0.9__sys_menu_form_key.sql` |
| 路由 | `everything-admin-ui/src/router/index.ts` |
| 类型 | `everything-admin-ui/src/api/types/index.ts` |
| menu API | `everything-admin-ui/src/api/modules/menu.ts` |
| formDefinition API | `everything-admin-ui/src/api/modules/formDefinition.ts` |
| PublishMenuDialog | `everything-admin-ui/src/views/system/form/components/PublishMenuDialog.vue` |
| MenuModal | `everything-admin-ui/src/views/system/menu/components/MenuModal.vue` |
| data.vue | `everything-admin-ui/src/views/system/form/data.vue` |
| render.vue | `everything-admin-ui/src/views/system/form/render.vue` |
| i18n zh | `everything-admin-ui/src/i18n/locales/zh.ts` |
| i18n en | `everything-admin-ui/src/i18n/locales/en.ts` |
| 后端测试 | `everything-admin/everything-system/src/test/java/com/everything/system/service/MenuServiceTest.java` |
