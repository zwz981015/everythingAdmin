<template>
  <div class="password-strength" v-if="password">
    <div class="strength-bars">
      <div
        v-for="i in 4"
        :key="i"
        class="strength-bar"
        :class="{ active: i <= strength.level }"
        :style="{ backgroundColor: i <= strength.level ? strength.color : '' }"
      />
    </div>
    <span class="strength-text" :style="{ color: strength.color }">
      {{ strength.label }}
    </span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  password: string
}

const props = defineProps<Props>()

interface StrengthResult {
  level: number
  label: string
  color: string
}

const strength = computed<StrengthResult>(() => {
  const pwd = props.password
  if (!pwd) return { level: 0, label: '', color: '' }

  let score = 0
  if (pwd.length >= 6) score++
  if (pwd.length >= 10) score++
  if (/[A-Z]/.test(pwd) && /[a-z]/.test(pwd)) score++
  if (/\d/.test(pwd)) score++
  if (/[!@#$%^&*()_+\-=[\]{};':"\\|,.<>/?]/.test(pwd)) score++

  const level = Math.min(4, Math.max(1, Math.ceil(score * 4 / 5)))

  const levels: Record<number, StrengthResult> = {
    1: { level: 1, label: '弱', color: '#f56c6c' },
    2: { level: 2, label: '一般', color: '#e6a23c' },
    3: { level: 3, label: '强', color: '#409eff' },
    4: { level: 4, label: '非常强', color: '#67c23a' },
  }

  return levels[level]
})
</script>

<style scoped>
.password-strength {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.strength-bars {
  display: flex;
  gap: 4px;
  flex: 1;
}

.strength-bar {
  height: 4px;
  flex: 1;
  border-radius: 2px;
  background-color: #dcdfe6;
  transition: background-color 0.3s ease;
}

.strength-text {
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}
</style>
