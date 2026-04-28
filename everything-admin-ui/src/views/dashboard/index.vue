<template>
  <div class="dashboard">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">仪表盘</h1>
        <p class="page-subtitle">欢迎使用 Everything Admin 系统</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadStats">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <StatCard
          icon="User"
          :value="stats.userCount"
          label="用户总数"
          color="#409eff"
          :trend="8"
        />
      </el-col>
      <el-col :span="6">
        <StatCard
          icon="OfficeBuilding"
          :value="stats.deptCount"
          label="部门数量"
          color="#67c23a"
          :trend="3"
        />
      </el-col>
      <el-col :span="6">
        <StatCard
          icon="Key"
          :value="stats.roleCount"
          label="角色数量"
          color="#e6a23c"
          :trend="-1"
        />
      </el-col>
      <el-col :span="6">
        <StatCard
          icon="Menu"
          :value="stats.menuCount"
          label="菜单数量"
          color="#909399"
          :trend="5"
        />
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="16">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">快捷操作</span>
          </div>
          <div class="quick-actions">
            <div class="action-item" @click="router.push('/system/user')">
              <div class="action-icon" style="background: rgba(64, 158, 255, 0.1);">
                <el-icon :size="24" color="#409eff"><User /></el-icon>
              </div>
              <span>用户管理</span>
            </div>
            <div class="action-item" @click="router.push('/system/role')">
              <div class="action-icon" style="background: rgba(103, 194, 58, 0.1);">
                <el-icon :size="24" color="#67c23a"><Key /></el-icon>
              </div>
              <span>角色管理</span>
            </div>
            <div class="action-item" @click="router.push('/system/menu')">
              <div class="action-icon" style="background: rgba(230, 162, 60, 0.1);">
                <el-icon :size="24" color="#e6a23c"><Menu /></el-icon>
              </div>
              <span>菜单管理</span>
            </div>
            <div class="action-item" @click="router.push('/system/dept')">
              <div class="action-icon" style="background: rgba(144, 147, 153, 0.1);">
                <el-icon :size="24" color="#909399"><OfficeBuilding /></el-icon>
              </div>
              <span>部门管理</span>
            </div>
            <div class="action-item" @click="router.push('/system/user')">
              <div class="action-icon" style="background: rgba(245, 108, 108, 0.1);">
                <el-icon :size="24" color="#f56c6c"><Plus /></el-icon>
              </div>
              <span>新增用户</span>
            </div>
            <div class="action-item" @click="router.push('/system/role')">
              <div class="action-icon" style="background: rgba(64, 158, 255, 0.1);">
                <el-icon :size="24" color="#409eff"><Plus /></el-icon>
              </div>
              <span>新增角色</span>
            </div>
            <div class="action-item" @click="router.push('/system/menu')">
              <div class="action-icon" style="background: rgba(230, 162, 60, 0.1);">
                <el-icon :size="24" color="#e6a23c"><Plus /></el-icon>
              </div>
              <span>新增菜单</span>
            </div>
            <div class="action-item" @click="router.push('/system/dept')">
              <div class="action-icon" style="background: rgba(103, 194, 58, 0.1);">
                <el-icon :size="24" color="#67c23a"><Plus /></el-icon>
              </div>
              <span>新增部门</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">系统状态</span>
          </div>
          <div class="system-info">
            <div class="info-item">
              <span class="info-label">当前版本</span>
              <span class="info-value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">系统时间</span>
              <span class="info-value">{{ currentTime }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">在线用户</span>
              <span class="info-value">1 人</span>
            </div>
            <div class="info-item">
              <span class="info-label">数据库状态</span>
              <span class="info-value status-success">正常</span>
            </div>
            <div class="info-item">
              <span class="info-label">Redis 状态</span>
              <span class="info-value status-success">正常</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 数据概览 -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">用户增长趋势</span>
            <el-radio-group v-model="trendType" size="small" @change="handleTrendTypeChange">
              <el-radio-button label="week">近7天</el-radio-button>
              <el-radio-button label="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div class="trend-bars">
            <div v-for="(item, index) in trendData" :key="index" class="trend-bar-item">
              <div class="trend-label">{{ item.label }}</div>
              <div class="trend-bar">
                <div class="trend-bar-fill" :style="{ width: item.value + '%', backgroundColor: item.color }"></div>
              </div>
              <div class="trend-value">{{ item.count }}</div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="card-base">
          <div class="card-header">
            <span class="card-title">部门分布</span>
          </div>
          <div class="dept-list">
            <div v-for="(dept, index) in deptData" :key="index" class="dept-item">
              <div class="dept-color" :style="{ backgroundColor: dept.color }"></div>
              <div class="dept-name">{{ dept.name }}</div>
              <div class="dept-count">{{ dept.count }}</div>
              <div class="dept-percent">{{ dept.percent }}%</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Key, Menu, OfficeBuilding, Refresh, Plus } from '@element-plus/icons-vue'
import StatCard from '@/components/common/StatCard.vue'
import { dashboardApi } from '@/api/modules'
import type { TrendItem, DeptStatItem } from '@/api/modules/dashboard'

const router = useRouter()
const loading = ref(false)
const trendType = ref('week')
const currentTime = ref('')

const stats = reactive({
  userCount: 0,
  deptCount: 0,
  roleCount: 0,
  menuCount: 0,
  todayLoginCount: 0,
  todayVisitCount: 0
})

const trendData = ref<TrendItem[]>([])
const deptData = ref<DeptStatItem[]>([])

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

let timeInterval: number

const loadStats = async () => {
  loading.value = true
  try {
    const res = await dashboardApi.getStats()
    Object.assign(stats, res.data)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

const loadTrend = async () => {
  try {
    const days = trendType.value === 'week' ? 7 : 30
    const res = await dashboardApi.getTrend(days)
    trendData.value = res.data
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

const loadDeptStats = async () => {
  try {
    const res = await dashboardApi.getDeptStats()
    deptData.value = res.data
  } catch (error) {
    console.error('加载部门统计失败:', error)
  }
}

const handleTrendTypeChange = () => {
  loadTrend()
}

onMounted(() => {
  updateTime()
  timeInterval = window.setInterval(updateTime, 1000)
  loadStats()
  loadTrend()
  loadDeptStats()
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
.dashboard {
  animation: fadeIn 0.3s ease-out;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: #666;
  margin: 4px 0 0 0;
}

.stat-row {
  margin-bottom: 20px;
}

.content-row {
  margin-bottom: 20px;
}

.card-base {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 8px;
  border-radius: 8px;
  background: #fafafa;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-item:hover {
  background: #f0f0f0;
  transform: translateY(-2px);
}

.action-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 8px;
}

.action-item span {
  font-size: 12px;
  color: #666;
}

.system-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 14px;
  color: #666;
}

.info-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.status-success {
  color: #67c23a;
}

.status-error {
  color: #f56c6c;
}

/* 趋势条形图 */
.trend-bars {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.trend-bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.trend-label {
  width: 50px;
  font-size: 13px;
  color: #666;
}

.trend-bar {
  flex: 1;
  height: 20px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}

.trend-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.trend-value {
  width: 40px;
  font-size: 13px;
  color: #333;
  text-align: right;
}

/* 部门列表 */
.dept-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dept-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #fafafa;
  border-radius: 6px;
}

.dept-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.dept-name {
  flex: 1;
  font-size: 14px;
  color: #333;
}

.dept-count {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.dept-percent {
  width: 50px;
  font-size: 13px;
  color: #999;
  text-align: right;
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
