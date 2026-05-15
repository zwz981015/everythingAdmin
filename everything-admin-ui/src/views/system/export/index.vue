<template>
  <div class="export-container">
    <el-card class="export-header-card" shadow="never">
      <div class="export-header">
        <div class="header-info">
          <h2>{{ $t('export.title') }}</h2>
          <p class="header-desc">{{ $t('export.description') }}</p>
        </div>
      </div>
    </el-card>

    <div class="export-grid">
      <el-card
        v-for="item in exportOptions"
        :key="item.apiUrl"
        class="export-card"
        shadow="hover"
      >
        <div class="export-card-content">
          <div class="card-icon">
            <el-icon :size="32">
              <component :is="iconMap[item.icon]" />
            </el-icon>
          </div>
          <div class="card-info">
            <h3>{{ $t(`export.types.${item.icon.toLowerCase()}`) }}</h3>
            <p>{{ item.filename }}</p>
          </div>
          <div class="card-action">
            <ExportButton
              :api-url="item.apiUrl"
              :filename="item.filename"
              :label="$t('common.export')"
              type="primary"
            />
          </div>
        </div>
      </el-card>
    </div>

    <el-card class="export-tips-card" shadow="never">
      <template #header>
        <span class="tips-title">{{ $t('export.tips') }}</span>
      </template>
      <el-timeline>
        <el-timeline-item :timestamp="$t('export.tip1Title')" placement="top">
          {{ $t('export.tip1') }}
        </el-timeline-item>
        <el-timeline-item :timestamp="$t('export.tip2Title')" placement="top">
          {{ $t('export.tip2') }}
        </el-timeline-item>
        <el-timeline-item :timestamp="$t('export.tip3Title')" placement="top">
          {{ $t('export.tip3') }}
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { exportOptions } from '@/api/modules'
import ExportButton from '@/components/ExportButton.vue'
import { User, Key, OfficeBuilding, Setting } from '@element-plus/icons-vue'

const iconMap: Record<string, any> = {
  User,
  Key,
  OfficeBuilding,
  Setting
}
</script>

<style scoped>
.export-container {
  animation: fadeIn 0.3s ease-out;
}

.export-header-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.export-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info h2 {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.export-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.export-card {
  border-radius: 12px;
  transition: transform 0.2s ease;
}

.export-card:hover {
  transform: translateY(-2px);
}

.export-card-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.card-info {
  flex: 1;
  min-width: 0;
}

.card-info h3 {
  margin: 0 0 4px 0;
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
}

.card-info p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.card-action {
  flex-shrink: 0;
}

.export-tips-card {
  border-radius: 12px;
}

.tips-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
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
