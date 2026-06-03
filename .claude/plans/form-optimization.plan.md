# Plan: 自定义表单功能细节优化

**Selected Milestone**: Form Module UX Polish
**Complexity**: Medium

## Summary

在已有完整 CRUD 基础上，针对用户体验和交互细节进行打磨：修复搜索过滤 bug、补充缺失小功能（状态切换、复制表单/字段）、修复 i18n 硬编码、清理未实现的进度条。

## Patterns to Mirror

| Category | Source | Pattern |
|---|---|---|
| Error handling | `data.vue:255-266` | try/catch + ElMessage.error + ElMessageBox.confirm for destructive ops |
| CRUD API | `src/api/modules/formDefinition.ts` | RESTful convention: page/getById/create/update/delete |
| i18n | `src/i18n/locales/zh.ts` | Flat key under `form:` namespace |
| Validation | `FormDesigner.vue:372-383` | Iterating fields array, selectField on error, ElMessage.warning |
| Computed filtering | `data.vue:144-146` | computed property returning sorted/filtered array |

## Files to Change

| File | Action | Why |
|---|---|---|
| `src/views/system/form/data.vue` | UPDATE | Fix search filter bug, add submitter to detail dialog, add reset button to edit form |
| `src/views/system/form/index.vue` | UPDATE | Status quick-toggle (el-switch), add copy form button |
| `src/views/system/form/components/FormDesigner.vue` | UPDATE | Add copy field button, fieldName duplicate validation |
| `src/views/system/form/components/FormModal.vue` | UPDATE | Support copy mode (pre-fill data for new form) |
| `src/components/DynamicForm/index.vue` | UPDATE | i18n fix 3 hardcoded Chinese strings, remove unused upload progress bar |
| `src/i18n/locales/zh.ts` | UPDATE | Add new i18n keys |
| `src/i18n/locales/en.ts` | UPDATE | Add new i18n keys |

## Tasks

### Task 1: Fix filteredTableData search filter bug
- **File**: `data.vue:144-146`
- **Action**: In `filteredTableData` computed, apply `filterFormDataRows(tableData.value, searchKeyword.value)` before sorting
- **Validate**: Type `keyword` in search box -> table filters immediately

### Task 2: Detail dialog shows submitter info
- **File**: `data.vue:85-98`
- **Action**: Add `submitterId` and `submitTime` rows to `el-descriptions`
- **Validate**: Open detail dialog -> submitter ID and submit time visible

### Task 3: Status quick-toggle on form definition page
- **File**: `index.vue:43-49`
- **Action**: Replace static `el-tag` with `el-switch`, call `formDefinitionApi.update()` on toggle
- **Validate**: Click status toggle -> API call fires -> status changes without opening edit dialog

### Task 4: Copy form feature
- **Files**: `index.vue:53-67`, `FormModal.vue`
- **Action**: Add copy button in action column. On click, fetch form detail + fields, open FormModal in copy mode with pre-filled name (`原名_副本`) and key (`原key_copy`)
- **Validate**: Click copy -> modal opens with pre-filled data -> submit creates new form

### Task 5: Copy field + fieldName duplicate check in FormDesigner
- **File**: `FormDesigner.vue`
- **Action**:
  - Add copy button next to delete in field row (line 77-85)
  - In `handleSave` (line 372-383), add duplicate fieldName check before API call
- **Validate**: Click copy -> new field with `fieldName_copy` appears. Duplicate fieldName -> warning message shown

### Task 6: Reset button in data add/edit dialog
- **File**: `data.vue:103-106`
- **Action**: Add "Reset" button between Cancel and Submit. On click, reset `formData` to `initFormData(displayFields)` (add) or `initFormData(displayFields, originalParsedData)` (edit)
- **Validate**: In edit dialog, modify fields -> click reset -> values restore to original

### Task 7: DynamicForm i18n + progress bar cleanup
- **File**: `DynamicForm/index.vue`
- **Action**:
  - Replace `"移除"` with `$t('form.removeFile')`
  - Replace `"选择文件"` with `$t('form.selectFile')`
  - Replace `"上传失败"` with `$t('form.uploadFail')`
  - Remove `uploadPercent` reactive state, `<el-progress>` block, `.upload-progress` CSS
- **Validate**: File field renders with i18n text, no progress bar visible

### Task 8: Add i18n keys
- **Files**: `src/i18n/locales/zh.ts`, `src/i18n/locales/en.ts`
- **Action**: Add under `form:` namespace:
  - `duplicateForm: '复制表单'` / `'Duplicate Form'`
  - `duplicateField: '复制字段'` / `'Duplicate Field'`
  - `resetForm: '重置'` / `'Reset'`
  - `submitter: '提交人'` / `'Submitter'`
  - `fieldNameDuplicate: '字段名称不能重复'` / `'Field names must be unique'`
  - `removeFile: '移除'` / `'Remove'`
  - `selectFile: '选择文件'` / `'Select File'`
  - `uploadFail: '上传失败'` / `'Upload Failed'`
  - `copySuccess: '复制成功'` / `'Copied'`
- **Validate**: `npm run test` passes including i18n locale tests

## Validation

```bash
cd everything-admin-ui && npm run test
cd everything-admin-ui && npm run build
```

## Risks

| Risk | Likelihood | Mitigation |
|---|---|---|
| Status toggle API call fails | Low | try-catch + ElMessage.error, rollback UI state on failure |
| Copy form formKey conflict | Medium | Auto-suffix `_copy_N`, let user confirm in FormModal |
| submitterId shows raw user ID not name | Medium | Show user ID for now; optimize when user list API is available |

## Acceptance

- [ ] `filteredTableData` keyword filtering works correctly
- [ ] Detail dialog shows submitter ID and submit time
- [ ] Click status tag toggles form status directly
- [ ] Can duplicate a form (pre-filled modal)
- [ ] Can duplicate a field in designer (auto-renamed fieldName)
- [ ] fieldName duplicate check prevents save
- [ ] Edit dialog has reset button
- [ ] DynamicForm has no hardcoded Chinese strings
- [ ] DynamicForm has no useless upload progress bar
- [ ] All tests pass (`npm run test` + `npm run build`)
