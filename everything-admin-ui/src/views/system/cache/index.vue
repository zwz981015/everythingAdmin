<template>
  <div class="cache-container">
    <!-- Redis Info Stats -->
    <el-card class="info-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">{{ $t('cache.cacheInfo') }}</span>
          <el-button :icon="Refresh" circle @click="loadCacheInfo" :loading="infoLoading" />
        </div>
      </template>
      <el-row :gutter="16">
        <el-col :xs="12" :sm="8" :md="4" v-for="stat in infoStats" :key="stat.label">
          <div class="stat-item">
            <el-statistic :title="stat.label" :value="stat.value">
              <template #suffix>
                <span v-if="stat.suffix" class="stat-suffix">{{ stat.suffix }}</span>
              </template>
            </el-statistic>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- Search + Actions -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item :label="$t('cache.pattern')">
          <el-input
            v-model="pattern"
            :placeholder="$t('cache.patternPlaceholder')"
            clearable
            style="width: 280px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> {{ $t('cache.search') }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> {{ $t('cache.reset') }}
          </el-button>
          <el-button type="danger" @click="handleClearAll" :disabled="!cacheKeys.length">
            <el-icon><Delete /></el-icon> {{ $t('cache.clear') }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Cache Keys Table -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">{{ $t('cache.cacheList') }}</span>
          <el-tag type="info" size="small">{{ cacheKeys.length }} keys</el-tag>
        </div>
      </template>
      <el-table
        :data="paginatedKeys"
        v-loading="keysLoading"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="key" :label="$t('cache.keyName')" min-width="300" show-overflow-tooltip />
        <el-table-column :label="$t('common.action')" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewValue(row.key)">
              <el-icon><View /></el-icon> {{ $t('cache.viewValue') }}
            </el-button>
            <el-button type="danger" link @click="handleDeleteKey(row.key)">
              <el-icon><Delete /></el-icon> {{ $t('cache.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <el-button
          type="danger"
          size="small"
          :disabled="!selectedKeys.length"
          @click="handleBatchDelete"
        >
          {{ $t('common.delete') }} ({{ selectedKeys.length }})
        </el-button>
        <el-pagination
          class="pagination"
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="cacheKeys.length"
          :page-sizes="[20, 50, 100, 200]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- Value Viewer Dialog -->
    <el-dialog
      v-model="valueDialogVisible"
      :title="$t('cache.keyValue')"
      width="640px"
      destroy-on-close
    >
      <div class="value-viewer">
        <div class="value-key">
          <el-tag type="info" size="large">{{ viewingKey }}</el-tag>
        </div>
        <div class="value-content" v-loading="valueLoading">
          <pre v-if="formattedValue" class="value-pre">{{ formattedValue }}</pre>
          <el-empty v-else :description="$t('cache.noValue')" :image-size="80" />
        </div>
      </div>
      <template #footer>
        <el-button @click="valueDialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="copyValue">{{ $t('common.export') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Delete, View } from '@element-plus/icons-vue'
import { cacheApi, type CacheInfo } from '@/api/modules/cache'

const { t } = useI18n()

// --- State ---
const infoLoading = ref(false)
const keysLoading = ref(false)
const valueLoading = ref(false)
const pattern = ref('*')
const cacheKeys = ref<string[]>([])
const selectedKeys = ref<string[]>([])
const valueDialogVisible = ref(false)
const viewingKey = ref('')
const viewingValue = ref<any>(null)
const cacheInfo = ref<CacheInfo | null>(null)

const pagination = reactive({
  pageNum: 1,
  pageSize: 20
})

// --- Computed ---
const infoStats = computed(() => {
  if (!cacheInfo.value) return []
  const info = cacheInfo.value
  return [
    { label: t('cache.usedMemory'), value: info.usedMemory, suffix: '' },
    { label: t('cache.connectedClients'), value: info.connectedClients, suffix: '' },
    { label: t('cache.uptime'), value: info.uptimeInDays, suffix: t('cache.uptime').includes('day') ? '' : '天' },
    { label: t('cache.redisVersion'), value: info.redisVersion, suffix: '' },
    { label: t('cache.dbSize'), value: info.dbSize, suffix: '' },
    { label: t('cache.hitRate'), value: info.hitRate, suffix: '' }
  ]
})

const paginatedKeys = computed(() => {
  const start = (pagination.pageNum - 1) * pagination.pageSize
  const end = start + pagination.pageSize
  return cacheKeys.value.slice(start, end).map(key => ({ key }))
})

const formattedValue = computed(() => {
  if (viewingValue.value === null || viewingValue.value === undefined) return ''
  const val = viewingValue.value
  if (typeof val === 'string') {
    try {
      return JSON.stringify(JSON.parse(val), null, 2)
    } catch {
      return val
    }
  }
  return JSON.stringify(val, null, 2)
})

// --- Methods ---
const loadCacheInfo = async () => {
  infoLoading.value = true
  try {
    const res = await cacheApi.getCacheInfo()
    cacheInfo.value = res.data
  } catch {
    ElMessage.error(t('cache.loadDataFail'))
  } finally {
    infoLoading.value = false
  }
}

const loadCacheKeys = async () => {
  keysLoading.value = true
  try {
    const res = await cacheApi.getCacheKeys(pattern.value)
    cacheKeys.value = res.data || []
    pagination.pageNum = 1
  } catch {
    ElMessage.error(t('cache.loadDataFail'))
  } finally {
    keysLoading.value = false
  }
}

const handleSearch = () => {
  loadCacheKeys()
}

const handleReset = () => {
  pattern.value = '*'
  handleSearch()
}

const handleSelectionChange = (rows: { key: string }[]) => {
  selectedKeys.value = rows.map(r => r.key)
}

const handleViewValue = async (key: string) => {
  viewingKey.value = key
  viewingValue.value = null
  valueDialogVisible.value = true
  valueLoading.value = true
  try {
    const res = await cacheApi.getCacheValue(key)
    viewingValue.value = res.data
  } catch {
    viewingValue.value = null
  } finally {
    valueLoading.value = false
  }
}

const handleDeleteKey = async (key: string) => {
  try {
    await ElMessageBox.confirm(
      t('cache.confirmDelete').replace('{key}', key),
      t('common.confirm'),
      { type: 'warning' }
    )
    await cacheApi.deleteCacheKey(key)
    ElMessage.success(t('cache.deleteSuccess'))
    loadCacheKeys()
    loadCacheInfo()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFail'))
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      t('cache.confirmDelete').replace('{key}', selectedKeys.value.join(', ')),
      t('common.confirm'),
      { type: 'warning' }
    )
    await Promise.all(selectedKeys.value.map(key => cacheApi.deleteCacheKey(key)))
    ElMessage.success(t('cache.deleteSuccess'))
    selectedKeys.value = []
    loadCacheKeys()
    loadCacheInfo()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFail'))
    }
  }
}

const handleClearAll = async () => {
  try {
    await ElMessageBox.confirm(
      t('cache.confirmClear').replace('{pattern}', pattern.value),
      t('common.confirm'),
      { type: 'warning' }
    )
    await cacheApi.clearCacheByPattern(pattern.value)
    ElMessage.success(t('cache.clearSuccess'))
    loadCacheKeys()
    loadCacheInfo()
  } catch (error: unknown) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.operationFail'))
    }
  }
}

const copyValue = async () => {
  try {
    await navigator.clipboard.writeText(formattedValue.value)
    ElMessage.success(t('common.saveSuccess'))
  } catch {
    ElMessage.error(t('common.operationFail'))
  }
}

// --- Init ---
onMounted(() => {
  loadCacheInfo()
  loadCacheKeys()
})
</script>

<style scoped>
.cache-container {
  animation: fadeIn 0.3s ease-out;
}

.info-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.stat-item {
  text-align: center;
  padding: 12px 0;
  border-radius: 8px;
  background: linear-gradient(135deg, #f5f7fa 0%, #fff 100%);
  transition: transform 0.2s ease;
}

.stat-item:hover {
  transform: translateY(-2px);
}

.stat-suffix {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.table-card {
  border-radius: 12px;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
}

.value-viewer {
  min-height: 200px;
}

.value-key {
  margin-bottom: 16px;
}

.value-content {
  min-height: 160px;
}

.value-pre {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  font-size: 13px;
  line-height: 1.6;
  overflow-x: auto;
  max-height: 400px;
  overflow-y: auto;
  font-family: 'SF Mono', 'Monaco', 'Menlo', 'Consolas', monospace;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-all;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
