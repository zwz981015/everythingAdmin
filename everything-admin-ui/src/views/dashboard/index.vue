<template>
  <div class="dashboard">
    <h2>欢迎使用 Everything Admin</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <template #header>用户总数</template>
          <div class="stat-value">1,024</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>部门数量</template>
          <div class="stat-value">56</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>角色数量</template>
          <div class="stat-value">12</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>菜单数量</template>
          <div class="stat-value">128</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
// Dashboard component
</script>

<style scoped>
.dashboard h2 {
  margin-bottom: 20px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  padding: 20px 0;
  color: #409eff;
}
</style>
