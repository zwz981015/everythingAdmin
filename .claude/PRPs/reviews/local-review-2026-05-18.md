# Local Code Review: 2026-05-18

**Reviewed**: 2026-05-18
**Branch**: main (uncommitted changes)
**Decision**: **BLOCK** — CRITICAL and HIGH issues found

## Summary

Large changeset spanning dark mode, responsive design, dashboard real data, data scope permissions, and security hardening. Good direction overall but contains a SQL injection vector, a deleted dashboard page, and leaked credentials that need rotation.

## Findings

### CRITICAL

1. **SQL Injection via `${ew.sqlSegment}` in UserMapper.xml:17**
   - File: `everything-admin/everything-system/src/main/resources/mapper/UserMapper.xml`
   - Uses `${ew.sqlSegment}` (MyBatis string substitution) instead of `#{}` (parameterized).
   - While `DataScopeAspect` currently generates safe SQL, `${}` bypasses all MyBatis escaping. Any future change to `DataScopeAspect` could introduce injection.
   - Fix: Use MyBatis-Plus's `<where>` + `<if>` dynamic SQL or parameterized approach.

### HIGH

2. **Dashboard page deleted — renders blank**
   - File: `everything-admin-ui/src/views/dashboard/index.vue` — now 0 bytes.
   - The entire 322-line dashboard component (stats, charts, quick actions) was wiped.
   - Navigating to `/dashboard` will show a blank page.
   - Fix: Restore or rewrite the dashboard component before commit.

3. **RustFS credentials in git history — rotate immediately**
   - `application.yml` removed hardcoded `access-key` and `secret-key` for RustFS.
   - Good that they're removed, but they're still in git history.
   - Fix: Rotate these credentials NOW. Consider `git filter-branch` or BFG to scrub history if the repo is shared.

### MEDIUM

4. **`getRecentActivities` limit parameter lacks upper-bound validation**
   - File: `DashboardController.java:50` — `@RequestParam(defaultValue = "10") int limit`
   - No `@Max` or service-level cap. A caller could pass `limit=999999` to dump the entire log table.
   - Fix: Add `@Max(100)` or validate in service layer.

5. **Silent error swallowing in profile/index.vue**
   - Multiple catch blocks changed from `catch (error) { console.error(...) }` to `catch { /* silent */ }`.
   - Upload failures, profile update failures, and password change failures now produce no logging.
   - Fix: At minimum, keep `console.error` for debugging or use a proper logger.

6. **Missing test coverage for new features**
   - `DashboardServiceTest.getRecentActivities` only tests the empty-list case.
   - No tests for `LogLoginService.pageByUserId()`.
   - No tests for data scope integration in `DeptServiceImpl` and `UserServiceImpl`.
   - Fix: Add tests covering: non-empty activities, data scope filtering, edge cases.

7. **`UserMapper.xml` `selectPageWithDept` may have type mapping issue**
   - SQL aliases `d.name AS dept_name` but `User` entity uses `deptName`. MyBatis-Plus auto-maps underscore to camelCase, so this likely works, but verify with a real query.
   - Fix: Run the query manually to confirm `deptName` populates correctly.

### LOW

8. **`useTheme` adds event listener without cleanup**
   - File: `composables/useTheme.ts:28` — `addEventListener('change', ...)` in `initTheme()` but no corresponding `removeEventListener`.
   - Low risk since it runs once for app lifetime, but not clean.
   - Fix: Return a cleanup function from `initTheme()`.

9. **Hardcoded Chinese error messages in `DashboardServiceImpl`**
   - `"登录成功"`, `"登录失败: "` are not i18n-ized. Will show Chinese regardless of locale.
   - Fix: Move to i18n keys or accept Chinese-only for admin dashboard.

10. **Dark mode CSS uses hardcoded hex values inconsistently**
    - `element-plus.css` dark overrides use `#1d1e1f`, `#313132` instead of CSS variables defined in `variables.css`.
    - Fix: Use CSS variables in Element Plus overrides for consistency.

11. **Responsive CSS uses `!important`**
    - `.hide-on-mobile { display: none !important; }` — fragile if specificity conflicts arise.
    - Acceptable for utility classes but document the rationale.

12. **`EmptyState.vue` and `permission.ts` deleted without verifying no dependents**
    - Grep confirms no remaining references. Safe to remove.

## Validation

| Check | Result |
|-------|--------|
| Type check | Skipped (requires running environment) |
| Lint | Skipped |
| Tests | Skipped (requires running environment) |
| Build | Skipped |

> Recommend running `mvn test` and `npm run build` after fixing CRITICAL/HIGH issues.

## Files Reviewed

| File | Change Type |
|------|-------------|
| `.gitignore` | Modified |
| `CLAUDE.md` | Modified |
| `everything-admin-ui/index.html` | Modified |
| `everything-admin-ui/src/App.vue` | Modified |
| `everything-admin-ui/src/api/modules/dashboard.ts` | Modified |
| `everything-admin-ui/src/api/types/index.ts` | Modified |
| `everything-admin-ui/src/assets/styles/common.css` | Modified |
| `everything-admin-ui/src/assets/styles/element-plus.css` | Modified |
| `everything-admin-ui/src/assets/styles/globals.css` | Modified |
| `everything-admin-ui/src/assets/styles/variables.css` | Modified |
| `everything-admin-ui/src/components/common/EmptyState.vue` | Deleted |
| `everything-admin-ui/src/components/common/StatCard.vue` | Modified |
| `everything-admin-ui/src/components/layout/index.vue` | Modified |
| `everything-admin-ui/src/utils/permission.ts` | Deleted |
| `everything-admin-ui/src/views/dashboard/index.vue` | **Deleted (0 bytes)** |
| `everything-admin-ui/src/views/profile/index.vue` | Modified |
| `everything-admin-ui/src/views/system/role/index.vue` | Modified |
| `everything-admin-ui/vite.config.ts` | Modified |
| `everything-admin/.env.example` | Modified |
| `everything-admin/.../LoginUser.java` | Modified |
| `everything-admin/.../DashboardController.java` | Modified |
| `everything-admin/.../UserMapper.java` | Modified |
| `everything-admin/.../DashboardService.java` | Modified |
| `everything-admin/.../LogLoginService.java` | Modified |
| `everything-admin/.../RoleService.java` | Modified |
| `everything-admin/.../DashboardServiceImpl.java` | Modified |
| `everything-admin/.../DeptServiceImpl.java` | Modified |
| `everything-admin/.../MonitorServiceImpl.java` | Modified |
| `everything-admin/.../RoleServiceImpl.java` | Modified |
| `everything-admin/.../UserServiceImpl.java` | Modified |
| `everything-admin/.../application.yml` | Modified |
| `everything-admin/.../UserMapper.xml` | Modified |
| `everything-admin/.../AuthServiceTest.java` | Modified |
| `everything-admin/.../DashboardServiceTest.java` | Modified |

## Next Steps

1. **Fix CRITICAL**: Rewrite `UserMapper.xml` to avoid `${}` interpolation.
2. **Fix HIGH**: Restore `dashboard/index.vue` or create a replacement.
3. **Fix HIGH**: Rotate RustFS credentials that were in git history.
4. Run `mvn test` and `npm run build` to validate.
5. Address MEDIUM items before commit.
