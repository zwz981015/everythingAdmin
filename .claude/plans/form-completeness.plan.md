# Plan: 表单模块完整性提升

**Selected Milestone**: 从"能管理"到"能使用" — 全面补齐表单系统差距
**Complexity**: Large (4 phases, ~20 tasks)
**Source**: Gap analysis comparing current CRUD vs production-ready form system

## Summary

当前表单模块有完整的管理端 CRUD（定义+字段+数据），但缺少安全校验、数据保护、对外提交入口和导入导出能力。本计划按优先级分 4 个阶段补齐差距，让表单从"管理员后台工具"变成"可用的业务功能"。

## Patterns to Mirror

| Category | Source | Pattern |
|---|---|---|
| Validation | `SysFormDefinitionController.java:60-68` | 手动 null/blank 校验 + `ServiceException` 抛业务异常 |
| Error handling | `GlobalExceptionHandler.java:31-38` | `Result.error(400, message)` 返回校验错误 |
| Excel export | `ExportController.java:44-48` | `ExportService.exportToExcel()` + `ResponseEntity<byte[]>` + Content-Disposition |
| Excel model | `UserExcelModel.java` | `@ExcelProperty("列名")` + `@ColumnWidth` 注解 |
| Delete-then-replace | `SysFormFieldServiceImpl.java:24-42` | `@Transactional` + `deleteByFormId` + `saveBatch` |
| Copy detail | `SysFormDefinitionController.java:107-111` | `getDetail(id)` 返回 definition + fields |
| Frontend dialog | `data.vue:135-136,271-276` | `formVisible` ref + `formMode` ref + `initFormData()` |
| Store pattern | `stores/user.ts` | Composition API `defineStore('name', () => { ... })` |
| Public route | `router/index.ts:11` | `meta: { requiresAuth: false }` |
| E2E test | `form-management.spec.ts` | `test.describe` + `beforeAll` API setup + `afterAll` cleanup |

## Files to Change

| File | Action | Why |
|---|---|---|
| **Phase 1: Safety** | | |
| `everything-system/.../controller/SysFormDataController.java` | UPDATE | 提交数据时校验 dataJson 是否符合字段定义 |
| `everything-system/.../service/SysFormDataService.java` | UPDATE | 新增 `validateDataJson(formId, dataJson)` 方法 |
| `everything-system/.../service/impl/SysFormDataServiceImpl.java` | UPDATE | 实现 dataJson 校验逻辑：获取字段定义 → 逐字段验证 required/type/range |
| `everything-system/.../controller/SysFormDefinitionController.java` | UPDATE | 新增 `POST /{id}/duplicate` 复制端点（含字段） |
| `everything-system/.../service/SysFormDefinitionService.java` | UPDATE | 新增 `duplicate(id)` 方法 |
| `everything-system/.../service/impl/SysFormDefinitionServiceImpl.java` | UPDATE | 实现复制逻辑：复制定义 + 复制字段（id=null） |
| `everything-system/.../controller/SysFormFieldController.java` | UPDATE | 删除/更新字段时检查是否存在关联数据，返回影响行数提示 |
| `everything-system/.../service/SysFormFieldService.java` | UPDATE | 新增 `countDataByFormId(formId)` 方法 |
| `everything-system/.../service/impl/SysFormFieldServiceImpl.java` | UPDATE | 实现数据影响检查 |
| `src/views/system/form/index.vue` | UPDATE | 复制按钮调用新后端端点（含字段） |
| `src/views/system/form/components/FormDesigner.vue` | UPDATE | 删除字段时弹出影响确认 |
| `src/i18n/locales/zh.ts` | UPDATE | 新增校验/复制/影响提示 i18n keys |
| `src/i18n/locales/en.ts` | UPDATE | 同上 |
| **Phase 2: Export** | | |
| `everything-system/.../model/excel/FormDataExcelModel.java` | CREATE | 动态列 Excel 模型（按字段定义生成列） |
| `everything-system/.../controller/SysFormDataController.java` | UPDATE | 将 `/export` 从 JSON 改为 `ResponseEntity<byte[]>` xlsx 下载 |
| `everything-system/.../service/SysFormDataService.java` | UPDATE | 新增 `exportToExcel(formId)` 方法 |
| `everything-system/.../service/impl/SysFormDataServiceImpl.java` | UPDATE | 实现 EasyExcel 动态导出（根据字段定义生成表头） |
| `src/views/system/form/data.vue` | UPDATE | 导出按钮改为 xlsx 下载（blob + URL.createObjectURL） |
| `src/api/modules/formData.ts` | UPDATE | export 方法加 `responseType: 'blob'` |
| **Phase 3: Public Form Page** | | |
| `src/views/public/FormSubmit.vue` | CREATE | 公开表单填写页面（无登录，按 formKey 加载） |
| `src/router/index.ts` | UPDATE | 新增 `/f/:formKey` 路由，`requiresAuth: false` |
| `everything-system/.../controller/SysFormDefinitionController.java` | UPDATE | 新增 `GET /key/{formKey}` 公开端点（不需认证或低权限） |
| `everything-system/.../controller/SysFormDataController.java` | UPDATE | 新增 `POST /public` 公开提交端点（不需要认证） |
| `src/i18n/locales/zh.ts` | UPDATE | 公开页面 i18n keys |
| `src/i18n/locales/en.ts` | UPDATE | 同上 |
| **Phase 4: Templates + Field Types** | | |
| `everything-system/.../sql/V1.0.8__sys_form_template.sql` | CREATE | 表单模板预置数据（INSERT 到 sys_form_definition） |
| `src/views/system/form/index.vue` | UPDATE | 新增"从模板创建"入口 |
| `src/views/system/form/components/TemplatePicker.vue` | CREATE | 模板选择弹窗（模板列表 + 预览） |
| `src/types/form.ts` | UPDATE | 扩展 `FormFieldType` 加 rate/slider/cascader |
| `src/components/DynamicForm/index.vue` | UPDATE | 渲染 rate/slider/cascader 字段类型 |
| `src/views/system/form/components/FormDesigner.vue` | UPDATE | 字段类型面板加入新类型 |

## Tasks

### Phase 1: 安全底线（4 tasks, ~6h）

#### Task 1.1: 后端 dataJson 提交校验
- **Action**: `SysFormDataController.create()` 调用前，先通过 `SysFormFieldService.listByFormId()` 获取字段定义，逐字段校验 dataJson：
  - `required=true` → 字段值不能为空
  - `fieldType=number` → 值必须是数字
  - `fieldType=date/datetime` → 值必须是合法日期格式
  - `validationRules` JSON 解析 → 校验 minLength/maxLength/min/max/pattern
- **Mirror**: `SysFormDefinitionController.java:60-68` 手动校验 + `Result.error(400, message)` 返回
- **Validate**: `curl POST /system/form/data` 提交缺少必填字段的数据 → 返回 400 + 具体错误信息
- **Test**: `SysFormDataControllerTest.java` — 必填字段缺失、类型不匹配、超出范围

#### Task 1.2: 复制表单包含字段
- **Action**: 新增 `POST /system/form/definition/{id}/duplicate` 端点
  - 加载源定义 + 字段
  - 创建新定义（formName=`原名_副本`, formKey=`原key_copy_N`）
  - 批量插入字段（id=null, formId=新ID）
  - 事务保证原子性
- **Mirror**: `SysFormDefinitionServiceImpl.deleteCascade()` 的事务模式 + `FormDefinitionDetailVO` record
- **Validate**: 复制一个有 5 个字段的表单 → 新表单有相同 5 个字段
- **Test**: MockMvc 测试复制端点（含字段验证）

#### Task 1.3: 字段变更数据影响提示
- **Action**:
  - 后端: `GET /system/form/field/count/{formId}` 返回该表单已提交数据条数
  - 前端: FormDesigner 保存时，如果有字段被删除且数据条数>0，弹出 `ElMessageBox.confirm` 警告
- **Mirror**: `data.vue` 的 `ElMessageBox.confirm` 删除确认模式
- **Validate**: 删除有数据的字段 → 弹窗提示"此表单已有 N 条数据，删除字段将导致旧数据缺少该字段，确认继续？"
- **Test**: 后端 MockMvc 测试 count 端点

#### Task 1.4: i18n keys 补充
- **Action**: 新增 keys:
  - `form.dataValidationFailed` / `form.duplicateSuccess` / `form.duplicateForm`
  - `form.fieldDeleteWarning` / `form.fieldDeleteConfirm` / `form.dataCount`
  - `form.required` / `form.invalidNumber` / `form.invalidDate` / `form.tooShort` / `form.tooLong` / `form.patternMismatch`
- **Validate**: `npm run test` 包含 i18n 测试通过

### Phase 2: 导出能力（3 tasks, ~3h）

#### Task 2.1: 后端 Excel 动态导出
- **Action**:
  - 不使用固定 `@ExcelProperty` 模型，改用 EasyExcel 动态表头
  - `SysFormDataServiceImpl.exportToExcel(formId)`:
    1. 查询字段定义 → 生成 `List<List<String>>` 表头
    2. 查询数据 → 解析 dataJson → 生成 `List<List<Object>>` 数据行
    3. `EasyExcel.write(outputStream).head(heads).sheet().doWrite(data)`
  - `SysFormDataController.export()` 改为返回 `ResponseEntity<byte[]>` xlsx
- **Mirror**: `ExportController.java:83-89` 的 `buildResponse()` 模式
- **Validate**: 访问 `GET /system/form/data/export?formId=1` → 下载 .xlsx 文件，Excel 打开列名正确
- **Test**: MockMvc 测试导出端点（检查 Content-Type 和 Content-Disposition）

#### Task 2.2: 前端导出按钮改造
- **Action**:
  - `formData.ts` export 方法添加 `responseType: 'blob'`
  - `data.vue` handleExport: 创建 `<a>` 标签 + `URL.createObjectURL(blob)` + `click()` 触发下载
- **Validate**: 点击导出按钮 → 浏览器下载 .xlsx 文件

#### Task 2.3: 测试补充
- **Action**: 为导出功能添加后端 + 前端测试
- **Validate**: `npm run test` + `mvn clean test` 通过

### Phase 3: 公开提交页面（3 tasks, ~4h）

#### Task 3.1: 后端公开 API
- **Action**:
  - `GET /system/form/definition/key/{formKey}` — 无需认证，返回定义+字段（仅 status=1 的表单）
  - `POST /system/form/data/public` — 无需认证，提交数据（仍执行 dataJson 校验）
  - `submitterId` 设为 null（公开提交无用户信息）
- **Mirror**: `router/index.ts:11` 的 `requiresAuth: false` 模式
- **Validate**: 未登录访问 `GET /system/form/definition/key/test_form` → 返回表单定义
- **Test**: MockMvc 测试公开端点（无 token 访问）

#### Task 3.2: 公开表单填写页面
- **Action**: 创建 `src/views/public/FormSubmit.vue`
  - 路由: `/f/:formKey`
  - 加载: 调用公开 API 获取字段定义
  - 渲染: 复用 `DynamicForm` 组件
  - 提交: 调用公开提交 API
  - 成功: 显示提交成功页面
  - 错误: 显示校验错误信息
  - 样式: 居中卡片布局
- **Mirror**: `data.vue` 的 dialog 表单提交模式（但做成独立页面）
- **Validate**: 浏览器访问 `/f/test_form` → 显示表单 → 填写 → 提交成功
- **Test**: E2E 测试公开提交流程

#### Task 3.3: 路由注册 + i18n
- **Action**:
  - `router/index.ts`: 新增 `{ path: '/f/:formKey', meta: { requiresAuth: false } }`
  - i18n: `form.submitSuccess` / `form.submitFailed` / `form.formNotFound` / `form.formDisabled`
- **Validate**: 路由跳转 + i18n 显示正确

### Phase 4: 模板 + 扩展字段（4 tasks, ~5h）

#### Task 4.1: 表单模板数据
- **Action**: 创建 SQL 迁移 `V1.0.8__sys_form_template.sql`
  - 在 `sys_form_definition` 中插入 3-5 个模板（status=0 草稿态）:
    - 请假申请（姓名/部门/请假类型/起止时间/原因）
    - 满意度调查（评分/建议/联系方式）
    - 报名登记（姓名/手机/邮箱/备注）
  - 对应字段插入 `sys_form_field`
- **Validate**: 数据库查询模板表单及字段

#### Task 4.2: 模板选择器
- **Action**:
  - 创建 `src/views/system/form/components/TemplatePicker.vue`
  - `index.vue` 表单列表页新增"从模板创建"按钮
  - 模板选择器: 卡片列表展示模板，点击创建（复制模板定义+字段，status 改为 1）
- **Mirror**: `FormModal.vue` 的 dialog 模式
- **Validate**: 点击"从模板创建" → 选择请假模板 → 创建成功 → 设计器显示所有字段

#### Task 4.3: 扩展字段类型
- **Action**:
  - `src/types/form.ts`: `FormFieldType` 新增 `'rate' | 'slider' | 'cascader'`
  - `DynamicForm/index.vue`: 新增三种字段的渲染（`el-rate`, `el-slider`, `el-cascader`）
  - `FormDesigner.vue`: 字段类型面板新增三种类型
  - 后端不需改动（字段类型只是前端渲染差异，dataJson 存储方式不变）
- **Validate**: 设计器添加 rate 字段 → 预览显示星级评分 → 提交数据保存正确

#### Task 4.4: i18n + 测试
- **Action**: 补充模板和新字段类型的 i18n keys + 单元测试
- **Validate**: `npm run test` 通过

## Validation

```bash
# 后端编译 + 测试
cd everything-admin && mvn clean test

# 前端测试 + 构建
cd everything-admin-ui && npm run test
cd everything-admin-ui && npm run build

# 手动验证
# Phase 1: curl 提交缺字段数据 → 400 错误
# Phase 1: 复制表单 → 新表单含相同字段
# Phase 2: 下载 Excel → 打开列名正确
# Phase 3: 浏览器访问 /f/{formKey} → 显示表单 → 提交成功
# Phase 4: 从模板创建 → 字段自动生成
```

## Risks

| Risk | Likelihood | Mitigation |
|---|---|---|
| dataJson 校验逻辑与前端 validationRules 不一致 | Medium | 复用相同 rules JSON 格式，前后端共享校验定义 |
| EasyExcel 动态表头性能（大量数据导出） | Low | 限制单次导出最多 10000 条，加分页参数 |
| 公开端点被恶意提交（刷数据） | Medium | POST /public 加 rate limiting（通过 Nginx 或 Spring 拦截器） |
| 模板 SQL 迁移与现有数据冲突 | Low | 使用高版本号迁移脚本，模板 formKey 用 `tpl_` 前缀 |
| 新字段类型 el-cascader 需要级联数据源 | Medium | Phase 4 先实现基础版（静态 options），级联数据源留后续迭代 |

## Acceptance

### Phase 1
- [ ] 提交缺少必填字段的 dataJson → 返回 400 + 具体字段错误
- [ ] 提交类型不匹配的 dataJson → 返回 400
- [ ] 复制表单 → 新表单包含源表单所有字段
- [ ] 删除有数据的字段 → 弹窗显示数据条数警告
- [ ] 所有新增文案使用 i18n

### Phase 2
- [ ] 导出表单数据 → 下载 .xlsx 文件
- [ ] Excel 表头为字段 label，数据为提交的值
- [ ] 导出按钮前端交互正常

### Phase 3
- [ ] 未登录访问 `/f/{formKey}` → 显示表单
- [ ] 填写并提交 → 数据保存成功
- [ ] 提交禁用表单 → 显示"表单已停用"
- [ ] 提交不存在的 formKey → 显示 404

### Phase 4
- [ ] 从模板创建 → 字段自动生成
- [ ] rate/slider/cascader 字段可添加、配置、渲染、提交
- [ ] 所有测试通过（`npm run test` + `mvn clean test` + `npm run build`）
