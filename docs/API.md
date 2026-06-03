# API Reference

<!-- AUTO-GENERATED -->
> Generated from controller source files in `everything-admin/everything-system/src/main/java/com/everything/system/controller/`

All endpoints are prefixed with `/api`. Responses follow the standard envelope format:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1713273600000
}
```

## Health

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Health check, returns service status |

## Authentication (`/auth`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | User login, returns JWT |
| POST | `/auth/logout` | User logout, invalidates token |
| GET | `/auth/userinfo` | Get current user info |
| PUT | `/auth/password` | Change current user password |
| PUT | `/auth/profile` | Update current user profile |
| GET | `/auth/login-log` | Current user's login logs (paginated) |

## Captcha (`/system/captcha`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/captcha/generate` | Generate captcha image |

## Dashboard (`/dashboard`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/dashboard/stats` | 获取仪表盘统计数据 |
| GET | `/dashboard/trend` | 获取用户趋势数据 |
| GET | `/dashboard/dept-stats` | 获取部门统计分布 |
| GET | `/dashboard/recent-activities` | 获取最近登录活动日志 |

## Monitor (`/monitor`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/monitor/server` | Get server monitor info (CPU, memory, disk) |

## User Management (`/system/user`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/user/page` | List users (paginated) |
| GET | `/system/user/{id}` | Get user by ID |
| POST | `/system/user` | Create new user |
| PUT | `/system/user` | Update user |
| DELETE | `/system/user/{id}` | Delete user |
| PUT | `/system/user/{id}/roles` | Assign roles to user |
| GET | `/system/user/{id}/roles` | Get user's roles |
| PUT | `/system/user/{id}/password` | Reset user password |
| PUT | `/system/user/{id}/status` | Update user status |
| DELETE | `/system/user/batch` | Batch delete users |
| GET | `/system/user/export` | Export users to Excel |
| POST | `/system/user/import` | Import users from Excel |

## Role Management (`/system/role`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/role/page` | List roles (paginated) |
| GET | `/system/role/{id}` | Get role by ID |
| POST | `/system/role` | Create new role |
| PUT | `/system/role` | Update role |
| DELETE | `/system/role/{id}` | Delete role |
| GET | `/system/role/{id}/menus` | Get role's menu permissions |
| PUT | `/system/role/{id}/menus` | Assign menus to role |
| PUT | `/system/role/{id}/status` | Update role status |
| DELETE | `/system/role/batch` | Batch delete roles |

## Menu Management (`/system/menu`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/menu/tree` | Get menu tree |
| GET | `/system/menu/user` | Get current user's menus |
| GET | `/system/menu/{id}` | Get menu by ID |
| POST | `/system/menu` | Create new menu |
| PUT | `/system/menu` | Update menu |
| DELETE | `/system/menu/{id}` | Delete menu |
| GET | `/system/menu/role/{roleId}` | Get menus by role ID |

## Department Management (`/system/dept`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/dept/tree` | Get department tree |
| GET | `/system/dept/page` | List departments (paginated) |
| GET | `/system/dept/{id}` | Get department by ID |
| POST | `/system/dept` | Create new department |
| PUT | `/system/dept/{id}` | Update department |
| DELETE | `/system/dept/{id}` | Delete department |
| GET | `/system/dept/export` | Export departments to Excel |
| POST | `/system/dept/import` | Import departments from Excel |

## Dictionary Management (`/system/dict`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/dict/list` | List dictionary types |
| GET | `/system/dict/{id}` | Get dictionary type by ID |
| GET | `/system/dict/type/{type}` | Get dictionary type by type code |
| GET | `/system/dict/items/{code}` | Get dictionary items by code |
| POST | `/system/dict` | Create dictionary type |
| PUT | `/system/dict` | Update dictionary type |
| DELETE | `/system/dict/{id}` | Delete dictionary type |
| POST | `/system/dict/item` | Create dictionary item |
| PUT | `/system/dict/item` | Update dictionary item |
| DELETE | `/system/dict/item/{id}` | Delete dictionary item |

## System Config (`/system/config`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/config/list` | List configs (paginated) |
| GET | `/system/config/{id}` | Get config by ID |
| GET | `/system/config/key/{configKey}` | Get config by key |
| GET | `/system/config/all` | Get all configs |
| POST | `/system/config` | Create config |
| PUT | `/system/config` | Update config |
| PUT | `/system/config/value/{configKey}` | Update config value by key |
| DELETE | `/system/config/{id}` | Delete config |
| GET | `/system/config/export` | Export configs to Excel |
| POST | `/system/config/import` | Import configs from Excel |

## Online Users (`/system/online`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/online/list` | List online users |
| GET | `/system/online/count` | Get online user count |
| DELETE | `/system/online/{token}` | Force logout user by token |

## Permission (`/system/permission`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/permission/buttons` | Get permission buttons for current user |

## Login Log (`/system/log-login`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/log-login/page` | List login logs (paginated) |

## Operation Log (`/system/log-operation`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/log-operation/page` | List operation logs (paginated) |

## File Management (`/system/file`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/system/file/upload` | Upload file |
| GET | `/system/file/list` | List files (paginated) |
| GET | `/system/file/{fileId}` | Get file by ID |
| DELETE | `/system/file/{fileId}` | Delete file |

## Code Generator (`/system/gen`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/gen/page` | List generator tables (paginated) |
| GET | `/system/gen/db/list` | List database tables |
| GET | `/system/gen/db/{tableName}` | Get database table info |
| POST | `/system/gen/import` | Import table for code generation |
| GET | `/system/gen/{tableId}` | Get generator table config |
| PUT | `/system/gen` | Update generator table config |
| DELETE | `/system/gen/{tableIds}` | Delete generator tables |
| GET | `/system/gen/preview/{tableId}` | Preview generated code |
| GET | `/system/gen/download/{tableNames}` | Download generated code (ZIP) |
| GET | `/system/gen/synchDb/{tableName}` | Sync table structure from DB |

## Notification (`/system/notification`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/notification/list` | List current user's notifications (paginated, filterable by `isRead`) |
| GET | `/system/notification/unread-count` | Get current user's unread notification count |
| POST | `/system/notification` | Create notification (admin sends system notification) |
| PUT | `/system/notification/{id}/read` | Mark single notification as read |
| PUT | `/system/notification/read-all` | Mark all notifications as read |
| DELETE | `/system/notification/{id}` | Delete notification |

## Cache Management (`/system/cache`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/cache/info` | Get Redis cache info |
| GET | `/system/cache/keys` | List cache keys (filterable by pattern) |
| GET | `/system/cache/value/{key}` | Get cache value by key |
| DELETE | `/system/cache/{key}` | Delete cache key |
| DELETE | `/system/cache/clear` | Clear cache by pattern |

## Export (`/export`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/export/users` | Export users to Excel |
| POST | `/export/roles` | Export roles to Excel |
| POST | `/export/depts` | Export departments to Excel |
| POST | `/export/configs` | Export system configs to Excel |

## WebSocket

| Protocol | Endpoint | Description |
|----------|----------|-------------|
| STOMP/SockJS | `/ws` | WebSocket endpoint for real-time notifications |
| Subscribe | `/topic/notifications` | Subscribe to broadcast notifications |
| Subscribe | `/user/queue/notifications` | Subscribe to user-specific notifications |

## Form Definition (`/system/form/definition`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/form/definition/page` | List form definitions (paginated) |
| GET | `/system/form/definition/{id}` | Get form definition by ID |
| POST | `/system/form/definition` | Create new form definition |
| PUT | `/system/form/definition` | Update form definition |
| DELETE | `/system/form/definition/{id}` | Delete form definition |
| GET | `/system/form/definition/{id}/detail` | Get form definition with fields |
| POST | `/system/form/definition/{id}/duplicate` | Duplicate form definition |
| GET | `/system/form/definition/key/{formKey}` | Get form definition by key |
| GET | `/system/form/definition/templates` | List form templates |
| GET | `/system/form/definition/{id}/menu` | Get linked menu for form |

## Form Field (`/system/form/field`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/form/field/list/{formId}` | List fields for a form |
| POST | `/system/form/field` | Create new field |
| POST | `/system/form/field/batch` | Batch create fields |
| PUT | `/system/form/field` | Update field |
| DELETE | `/system/form/field/{id}` | Delete field |
| GET | `/system/form/field/count/{formId}` | Count fields for a form |

## Form Data (`/system/form/data`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/form/data/page` | List form data entries (paginated) |
| GET | `/system/form/data/{id}` | Get form data entry by ID |
| POST | `/system/form/data` | Create new form data entry |
| PUT | `/system/form/data` | Update form data entry |
| DELETE | `/system/form/data/{id}` | Delete form data entry |
| DELETE | `/system/form/data/batch` | Batch delete form data |
| POST | `/system/form/data/public` | Submit form data (public, no auth) |
| GET | `/system/form/data/export` | Export form data to Excel |

## Scheduled Jobs (`/system/job`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/system/job/page` | List jobs (paginated) |
| GET | `/system/job/{jobId}` | Get job by ID |
| POST | `/system/job` | Create new job |
| PUT | `/system/job` | Update job |
| DELETE | `/system/job/{jobIds}` | Delete jobs |
| PUT | `/system/job/pause/{jobId}` | Pause job |
| PUT | `/system/job/resume/{jobId}` | Resume job |
| PUT | `/system/job/run/{jobId}` | Run job immediately |
| GET | `/system/job/log/page` | List job logs (paginated) |
| GET | `/system/job/log/{jobLogId}` | Get job log by ID |
| DELETE | `/system/job/log/{jobLogIds}` | Delete job logs |
| DELETE | `/system/job/log/clean` | Clean all job logs |
<!-- /AUTO-GENERATED -->
