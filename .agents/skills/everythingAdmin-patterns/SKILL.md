---
name: everythingAdmin-patterns
description: Coding patterns extracted from everythingAdmin - Vue 3 + Spring Boot admin system
version: 1.0.0
source: local-git-analysis
analyzed_commits: 2
---

# everythingAdmin Patterns

## Commit Conventions

This project uses **conventional commits** (Chinese descriptions):
- `feat:` - New features (e.g., `feat: Phase 1 - 项目框架搭建完成`)
- `fix:` - Bug fixes (e.g., `fix: 修复 JwtUtils 无限循环和操作日志问题`)

## Code Architecture

### Backend (Spring Boot 3.2 + Maven Multi-Module)

```
everything-admin/
├── everything-common/          # Shared module (exceptions, result types, utils)
│   └── src/main/java/com/everything/common/
│       ├── result/             # Result<T>, ExcelResultVO
│       ├── security/           # JwtUtils
│       └── exception/          # GlobalExceptionHandler
└── everything-system/          # Main application module
    └── src/main/java/com/everything/system/
        ├── controller/         # REST controllers
        ├── service/            # Service interfaces
        │   └── impl/           # Service implementations
        ├── mapper/             # MyBatis-Plus mappers
        ├── entity/             # Database entities
        ├── model/              # DTOs, Excel models
        ├── config/             # Spring configurations
        └── aspect/             # AOP aspects (@OperLog)
```

### Frontend (Vue 3 + TypeScript + Element Plus + UnoCSS)

```
everything-admin-ui/src/
├── api/
│   ├── modules/                # API modules (auth, user, role, menu, dept, etc.)
│   ├── request.ts              # Axios wrapper with interceptors
│   └── types/index.ts          # TypeScript type definitions
├── views/
│   ├── login/                  # Login page
│   ├── dashboard/              # Dashboard
│   └── system/                 # System management pages
│       ├── user/               # User management
│       ├── role/               # Role management
│       ├── menu/               # Menu management
│       └── dept/               # Department management
├── components/
│   ├── layout/                 # Layout components (sidebar, header, breadcrumb)
│   └── common/                 # Shared components (StatCard, EmptyState)
├── stores/                     # Pinia stores (user.ts)
├── router/                     # Vue Router configuration
├── i18n/                       # Internationalization (zh.ts, en.ts)
├── directives/                 # Custom directives (permission.ts)
└── utils/                      # Utility functions
```

## Workflows

### Adding a New Backend Feature

1. Create entity in `entity/` package
2. Create mapper interface in `mapper/` package (extends BaseMapper)
3. Create service interface in `service/` package
4. Create service implementation in `service/impl/` package
5. Create controller in `controller/` package with `@RestController` and `@RequestMapping`
6. Add `@OperLog` annotation for audit logging on write operations

### Adding a New Frontend Feature

1. Define TypeScript types in `api/types/index.ts`
2. Create API module in `api/modules/feature.ts`
3. Export API module from `api/modules/index.ts`
4. Create view in `views/system/feature/index.vue`
5. Add route in `router/index.ts`
6. Add i18n translations in `i18n/locales/zh.ts` and `en.ts`

## Code Patterns

### Backend Controller Pattern

```java
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/{resource}")
public class {Resource}Controller {

    private final {Resource}Service {resource}Service;

    @GetMapping("/page")
    public Result<Page<{Resource}>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<{Resource}> page = {resource}Service.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    @OperLog("创建{资源}")
    @PostMapping
    public Result<Void> create(@RequestBody {Resource} {resource}) {
        {resource}Service.create({resource});
        return Result.success();
    }

    @OperLog("更新{资源}")
    @PutMapping
    public Result<Void> update(@RequestBody {Resource} {resource}) {
        {resource}Service.update({resource});
        return Result.success();
    }

    @OperLog("删除{资源}")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        {resource}Service.delete(id);
        return Result.success();
    }
}
```

### Backend Service Pattern

```java
// Interface
public interface {Resource}Service {
    Page<{Resource}> pageList(Map<String, Object> query, int pageNum, int pageSize);
    {Resource} getById(Long id);
    void create({Resource} {resource});
    void update({Resource} {resource});
    void delete(Long id);
}

// Implementation
@RequiredArgsConstructor
@Service
public class {Resource}ServiceImpl implements {Resource}Service {

    private final {Resource}Mapper {resource}Mapper;

    @Override
    public Page<{Resource}> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<{Resource}> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<{Resource}> wrapper = new LambdaQueryWrapper<>();
        // Add query conditions
        return {resource}Mapper.selectPage(page, wrapper);
    }
}
```

### Frontend API Module Pattern

```typescript
import request from '../request'
import type { {Resource}, {Resource}Query, PageResult, Result } from '../types'

export const {resource}Api = {
  page(query: {Resource}Query & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<{Resource}>>>('/system/{resource}/page', { params: query })
  },

  getById(id: number) {
    return request.get<any, Result<{Resource}>>(`/system/{resource}/${id}`)
  },

  create(data: {Resource}) {
    return request.post('/system/{resource}', data)
  },

  update(data: {Resource}) {
    return request.put('/system/{resource}', data)
  },

  delete(id: number) {
    return request.delete(`/system/{resource}/${id}`)
  }
}
```

### Frontend View Pattern

```vue
<template>
  <div class="{resource}-container">
    <!-- Search Form -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <!-- Search fields -->
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> {{ $t('common.search') }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> {{ $t('common.reset') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Data Table -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="table-header">
          <span class="table-title">{{ $t('{resource}.title') }}</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> {{ $t('common.add') }}
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" stripe>
        <!-- Table columns -->
        <el-table-column :label="$t('common.action')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> {{ $t('common.edit') }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> {{ $t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="pagination"
        :current-page="pagination.pageNum"
        :page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- Modal Component -->
    <{Resource}Modal ref="modalRef" @refresh="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { {resource}Api } from '@/api/modules'
import type { {Resource} } from '@/api/types'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref<{Resource}[]>([])
const queryForm = reactive({ /* query fields */ })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const modalRef = ref()

const loadData = async () => {
  loading.value = true
  try {
    const res = await {resource}Api.page({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  // Reset query form
  handleQuery()
}

const handleAdd = () => modalRef.value.open()
const handleEdit = (row: {Resource}) => modalRef.value.open(row.id)

const handleDelete = async (row: {Resource}) => {
  try {
    await ElMessageBox.confirm('确认删除吗？', '提示', { type: 'warning' })
    await {resource}Api.delete(row.id!)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadData()
}

const handlePageChange = (page: number) => {
  pagination.pageNum = page
  loadData()
}

onMounted(() => loadData())
</script>
```

## API Response Format

```typescript
// Success response
{
  code: 200,
  message: "操作成功",
  data: { ... },
  timestamp: 1713273600000
}

// Paginated response
{
  code: 200,
  message: "操作成功",
  data: {
    records: [...],
    total: 100,
    size: 10,
    current: 1,
    pages: 10
  }
}
```

## Testing Patterns

### Backend Unit Tests

```java
@ExtendWith(MockitoExtension.class)
class {Resource}ServiceTest {

    @Mock
    private {Resource}Mapper {resource}Mapper;

    @InjectMocks
    private {Resource}ServiceImpl {resource}Service;

    @Test
    @DisplayName("分页查询返回正确结果")
    void pageList_returnsCorrectPage() {
        // Given
        Page<{Resource}> page = new Page<>(1, 10);
        when({resource}Mapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<{Resource}> result = {resource}Service.pageList(Map.of(), 1, 10);

        // Then
        assertThat(result).isNotNull();
        verify({resource}Mapper).selectPage(any(), any());
    }
}
```

### Frontend Test Files

Test files location: `everything-admin/everything-system/src/test/java/com/everything/system/service/`

Existing tests:
- AuthServiceTest.java
- PermissionServiceTest.java
- DashboardServiceTest.java
- ConfigServiceTest.java
- DictServiceTest.java
- FileServiceTest.java
- LogOperationServiceTest.java
- OnlineUserServiceTest.java
- CaptchaServiceTest.java

## Key Technologies

| Layer | Technology | Version |
|-------|-----------|---------|
| Backend Framework | Spring Boot | 3.2 |
| ORM | MyBatis-Plus | Latest |
| Database | MySQL | 8.0 |
| Cache | Redis | 7 |
| Authentication | JWT | - |
| Frontend Framework | Vue | 3.x |
| UI Components | Element Plus | Latest |
| CSS Framework | UnoCSS | Latest |
| State Management | Pinia | Latest |
| Build Tool | Vite | Latest |
| Type Checking | TypeScript | 5.x |

## Development Ports

- Backend: **8080**
- Frontend dev server: **5173** (proxies `/api` to 8080)

## Default Credentials (Dev)

- Frontend login: `admin` / `admin123`
- MySQL: `root` / `root` (database: `everything_admin`)
