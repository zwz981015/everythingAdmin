<template>
  <div class="swagger-container">
    <iframe
      :src="swaggerUrl"
      frameborder="0"
      class="swagger-iframe"
      allowfullscreen
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const swaggerUrl = ref('')

onMounted(() => {
  // 使用后端提供的 swagger 地址
  swaggerUrl.value = '/api/swagger-ui.html'
})
</script>

<style scoped>
.swagger-container {
  width: 100%;
  height: calc(100vh - 140px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.swagger-iframe {
  width: 100%;
  height: 100%;
  border: none;
}
</style>
