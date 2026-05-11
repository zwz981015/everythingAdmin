<template>
  <div class="dashboard">
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ $t('dashboard.title') }}</h1>
        <p class="page-subtitle">{{ $t('dashboard.welcome') }}</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadStats">
        <el-icon><Refresh /></el-icon>
        {{ $t('common.refresh') }}
      </el-button>
    </div>

    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <StatCard icon="User" :value="stats.userCount" :label="$t('dashboard.userCount')" color="#409eff" :trend="8" />
      </el-col>
      <el-col :span="6">
        <StatCard icon="OfficeBuilding" :value="stats.deptCount" :label="$t('dashboard.deptCount')" color="#67c23a" :trend="3" />
      </el-col>
      <el-col :span="6">
        <StatCard icon="Key" :value="stats.roleCount" :label="$t('dashboard.roleCount')" color="#e6a23c" :trend="-1" />
      </el-col>
      <el-col :span="6">
        <StatCard icon="Menu" :value="stats.menuCount" :label="$t('dashboard.menuCount')" color="#909399" :trend="5" />
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="16">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">{{ $t('dashboard.quickAction') }}</span>
          </div>
          <div class="quick-actions">
            <div class="action-item" @click="router.push('/system/user')">
              <div class="action-icon" style="background: rgba(64, 158, 255, 0.1);">
                <el-icon :size="24" color="#409eff"><User /></el-icon>
              </div>
              <span>{{ $t('dashboard.addUser').replace('新增', '') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/role')">
              <div class="action-icon" style="background: rgba(103, 194, 58, 0.1);">
                <el-icon :size="24" color="#67c23a"><Key /></el-icon>
              </div>
              <span>{{ $t('role.title') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/menu')">
              <div class="action-icon" style="background: rgba(230, 162, 60, 0.1);">
                <el-icon :size="24" color="#e6a23c"><Menu /></el-icon>
              </div>
              <span>{{ $t('menu.title') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/dept')">
              <div class="action-icon" style="background: rgba(144, 147, 153, 0.1);">
                <el-icon :size="24" color="#909399"><OfficeBuilding /></el-icon>
              </div>
              <span>{{ $t('dept.title') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/user')">
              <div class="action-icon" style="background: rgba(245, 108, 108, 0.1);">
                <el-icon :size="24" color="#f56c6c"><Plus /></el-icon>
              </div>
              <span>{{ $t('dashboard.addUser') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/role')">
              <div class="action-icon" style="background: rgba(64, 158, 255, 0.1);">
                <el-icon :size="24" color="#409eff"><Plus /></el-icon>
              </div>
              <span>{{ $t('dashboard.addRole') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/menu')">
              <div class="action-icon" style="background: rgba(230, 162, 60, 0.1);">
                <el-icon :size="24" color="#e6a23c"><Plus /></el-icon>
              </div>
              <span>{{ $t('dashboard.addMenu') }}</span>
            </div>
            <div class="action-item" @click="router.push('/system/dept')">
              <div class="action-icon" style="background: rgba(103, 194, 58, 0.1);">
                <el-icon :size="24" color="#67c23a"><Plus /></el-icon>
              </div>
              <span>{{ $t('dashboard.addDept') }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">{{ $t('dashboard.systemStatus') }}</span>
          </div>
          <div class="system-info">
            <div class="info-item">
              <span class="info-label">{{ $t('dashboard.currentVersion') }}</span>
              <span class="info-value">{{ stats.version || 'v1.0.0' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">{{ $t('dashboard.systemTime') }}</span>
              <span class="info-value">{{ currentTime }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">{{ $t('dashboard.onlineUsers') }}</span>
              <span class="info-value">{{ stats.todayLoginCount || 0 }} 人</span>
            </div>
            <div class="info-item">
              <span class="info-label">{{ $t('dashboard.dbStatus') }}</span>
              <span class="info-value status-success">{{ stats.dbStatus || '正常' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">{{ $t('dashboard.redisStatus') }}</span>
              <span class="info-value status-success">{{ stats.redisStatus || '正常' }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">{{ $t('dashboard.userGrowth') }}</span>
            <el-radio-group v-model="trendType" size="small" @change="handleTrendTypeChange">
              <el-radio-button label="week">{{ $t('dashboard.last7Days') }}</el-radio-button>
              <el-radio-button label="month">{{ $t('dashboard.last30Days') }}</el-radio-button>
            </el-radio-group>
          </div>
          <div class="chart-container" ref="trendChartRef"></div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">{{ $t('dashboard.deptDistribution') }}</span>
          </div>
          <div class="chart-container" ref="deptChartRef"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { User, Key, Menu, OfficeBuilding, Refresh, Plus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import StatCard from '@/components/common/StatCard.vue'
import { dashboardApi } from '@/api/modules'
import type { TrendItem, DeptStatItem } from '@/api/modules/dashboard'

const { t } = useI18n()
const router = useRouter()
const loading = ref(false)
const trendType = ref('week')
const currentTime = ref('')
const trendChartRef = ref<HTMLElement>()
const deptChartRef = ref<HTMLElement>()

const stats = reactive({
  userCount: 0,
  deptCount: 0,
  roleCount: 0,
  menuCount: 0,
  todayLoginCount: 0,
  todayVisitCount: 0,
  version: '',
  dbStatus: '',
  redisStatus: ''
})

const trendData = ref<TrendItem[]>([])
const deptData = ref<DeptStatItem[]>([])
let timeInterval: number
let trendChart: echarts.ECharts | null = null
let deptChart: echarts.ECharts | null = null

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const loadStats = async () => {
  loading.value = true
  try {
    const res = await dashboardApi.getStats()
    Object.assign(stats, res.data)
  } catch (error) {
    console.error(t('common.loadDataFail'), error)
  } finally {
    loading.value = false
  }
}

const loadTrend = async () => {
  try {
    const days = trendType.value === 'week' ? 7 : 30
    const res = await dashboardApi.getTrend(days)
    trendData.value = res.data
    updateTrendChart()
  } catch (error) {
    console.error(t('common.loadDataFail'), error)
  }
}

const loadDeptStats = async () => {
  try {
    const res = await dashboardApi.getDeptStats()
    deptData.value = res.data
    updateDeptChart()
  } catch (error) {
    console.error(t('common.loadDataFail'), error)
  }
}

const handleTrendTypeChange = () => {
  loadTrend()
}

const initCharts = () => {
  if (trendChartRef.value) trendChart = echarts.init(trendChartRef.value)
  if (deptChartRef.value) deptChart = echarts.init(deptChartRef.value)
}

const updateTrendChart = () => {
  if (!trendChart) return
  const dates = trendData.value.map(item => item.label)
  const counts = trendData.value.map(item => item.count)
  const maxCount = Math.max(...counts, 1)

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value', min: 0, max: maxCount + 5 },
    series: [{
      name: '新增用户',
      type: 'line',
      smooth: true,
      itemStyle: { color: '#409eff' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
        { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
      ]) },
      data: counts
    }]
  })
}

const updateDeptChart = () => {
  if (!deptChart) return
  const data = deptData.value.map(item => ({
    name: item.name,
    value: item.count,
    itemStyle: { color: item.color }
  }))

  deptChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: '5%', top: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data
    }]
  })
}

onMounted(() => {
  updateTime()
  timeInterval = window.setInterval(updateTime, 1000)
  loadStats()
  loadTrend()
  loadDeptStats()
  initCharts()
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  if (trendChart) trendChart.dispose()
  if (deptChart) deptChart.dispose()
})
</script>

<style scoped>
.dashboard { animation: fadeIn 0.3s ease-out; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 600; color: #1a1a1a; margin: 0; }
.page-subtitle { font-size: 14px; color: #666; margin: 4px 0 0 0; }
.stat-row, .content-row { margin-bottom: 20px; }
.card-base { background: #fff; border-radius: 12px; padding: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); }
.card-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid #f0f0f0; }
.card-title { font-size: 16px; font-weight: 600; color: #1a1a1a; }
.quick-actions { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.action-item { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 16px 8px; border-radius: 8px; background: #fafafa; cursor: pointer; transition: all 0.2s; }
.action-item:hover { background: #f0f0f0; transform: translateY(-2px); }
.action-icon { display: flex; align-items: center; justify-content: center; width: 42px; height: 42px; border-radius: 8px; }
.action-item span { font-size: 12px; color: #666; }
.system-info { display: flex; flex-direction: column; gap: 12px; }
.info-item { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px dashed #f0f0f0; }
.info-item:last-child { border-bottom: none; }
.info-label { font-size: 14px; color: #666; }
.info-value { font-size: 14px; color: #333; font-weight: 500; }
.status-success { color: #67c23a; }
.status-error { color: #f56c6c; }
.chart-container { width: 100%; height: 300px; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>