<template>
  <div class="login-container">
    <!-- 背景效果 -->
    <BackgroundEffect />

    <!-- 登录卡片 -->
    <div class="login-wrapper">
      <div class="login-left">
        <div class="brand-content">
          <h1 class="brand-title">Everything Admin</h1>
          <p class="brand-subtitle">{{ $t('login.brandSubtitle') }}</p>
          <div class="brand-features">
            <div class="feature-item">
              <el-icon><User /></el-icon>
              <span>{{ $t('login.feature1') }}</span>
            </div>
            <div class="feature-item">
              <el-icon><Setting /></el-icon>
              <span>{{ $t('login.feature2') }}</span>
            </div>
            <div class="feature-item">
              <el-icon><Document /></el-icon>
              <span>{{ $t('login.feature3') }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="login-right">
        <div class="login-card">
          <div class="login-header">
            <h2>{{ $t('login.welcomeBack') }}</h2>
            <p>{{ $t('login.pleaseLogin') }}</p>
          </div>

          <el-form
            ref="formRef"
            :model="loginForm"
            :rules="rules"
            class="login-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                :placeholder="$t('login.usernamePlaceholder')"
                :aria-label="$t('login.usernamePlaceholder')"
                size="large"
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                :placeholder="$t('login.passwordPlaceholder')"
                size="large"
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <!-- 验证码 -->
            <el-form-item v-if="captchaEnabled && captchaImage">
              <div class="captcha-wrapper">
                <el-input
                  v-model="loginForm.captchaCode"
                  :placeholder="$t('login.captchaPlaceholder')"
                  size="large"
                  style="flex: 1"
                  @keyup.enter="handleLogin"
                />
                <img :src="captchaImage" class="captcha-image" @click="refreshCaptcha" :alt="$t('login.captchaRefresh')" :title="$t('login.captchaRefresh')" />
              </div>
            </el-form-item>

            <div class="form-options">
              <el-checkbox v-model="rememberMe">{{ $t('login.rememberMe') }}</el-checkbox>
              <a href="#" class="forgot-link">{{ $t('login.forgotPassword') }}</a>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                :loading="loading"
                class="login-button"
                size="large"
                @click="handleLogin"
              >
                {{ $t('login.loginButton') }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="login-footer">
            <span>{{ $t('login.noAccount') }}</span>
            <a href="#">{{ $t('login.registerNow') }}</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { User, Lock, Setting, Document } from '@element-plus/icons-vue'
import BackgroundEffect from './components/BackgroundEffect.vue'

const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()
const formRef = ref<FormInstance>()
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: import.meta.env.DEV ? 'admin' : '',
  password: import.meta.env.DEV ? 'admin123' : '',
  captchaKey: '',
  captchaCode: ''
})

const captchaEnabled = ref(false)
const captchaImage = ref('')

const rules = computed(() => ({
  username: [
    { required: true, message: t('login.usernameRequired'), trigger: 'blur' },
    { min: 3, max: 20, message: t('login.usernameLength'), trigger: 'blur' }
  ],
  password: [
    { required: true, message: t('login.passwordRequired'), trigger: 'blur' },
    { min: 6, max: 30, message: t('login.passwordLength'), trigger: 'blur' }
  ]
}))

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.login(loginForm.username, loginForm.password, loginForm.captchaKey, loginForm.captchaCode)
        ElMessage.success(t('login.loginSuccess'))
        router.push('/')
      } catch (error) {
        console.error(t('login.loginFailed'), error)
        if (captchaEnabled.value) {
          refreshCaptcha()
        }
      } finally {
        loading.value = false
      }
    }
  })
}

const refreshCaptcha = async () => {
  try {
    const res = await fetch('/api/system/captcha/generate')
    const data = await res.json()
    if (data.data) {
      captchaEnabled.value = true
      captchaImage.value = data.data.image
      loginForm.captchaKey = data.data.captchaKey
    }
  } catch (error) {
    console.error(t('login.captchaFailed'), error)
  }
}

// 初始化验证码
refreshCaptcha()
</script>

<style scoped>
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  position: relative;
  overflow: hidden;
}

.login-wrapper {
  display: flex;
  width: 900px;
  height: 540px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  position: relative;
  z-index: 1;
}

/* 左侧品牌区 */
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 40px;
  display: flex;
  align-items: center;
}

.brand-content {
  color: #fff;
}

.brand-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.brand-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin: 0 0 40px 0;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  opacity: 0.9;
}

.feature-item .el-icon {
  font-size: 20px;
  width: 24px;
  height: 24px;
}

/* 右侧登录表单 */
.login-right {
  flex: 1;
  background: #fff;
  padding: 60px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-header {
  margin-bottom: 40px;
  text-align: center;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 8px 0;
}

.login-header p {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.login-form {
  width: 100%;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.forgot-link {
  font-size: 14px;
  color: #409eff;
  text-decoration: none;
}

.forgot-link:hover {
  text-decoration: underline;
}

.login-button {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
}

.login-footer {
  margin-top: 24px;
  text-align: center;
  font-size: 14px;
  color: #666;
}

.login-footer a {
  color: #409eff;
  text-decoration: none;
  margin-left: 4px;
}

.login-footer a:hover {
  text-decoration: underline;
}

/* 响应式 */
@media (max-width: 767px) {
  .login-wrapper {
    width: 100%;
    height: 100%;
    flex-direction: column;
  }

  .login-left {
    display: none;
  }

  .login-right {
    padding: 40px 30px;
  }
}

.captcha-wrapper {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-image {
  height: 40px;
  cursor: pointer;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}
</style>
