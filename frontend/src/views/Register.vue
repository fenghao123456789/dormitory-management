<template>
  <div class="register-page">
    <div class="bg-svg bg-svg--left" aria-hidden="true">
      <svg viewBox="0 0 500 700" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect x="60" y="280" width="70" height="180" rx="3" stroke="#4A90E2" stroke-width="1.5" opacity="0.08"/>
        <rect x="65" y="290" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="85" y="290" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="105" y="290" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="65" y="312" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="85" y="312" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="105" y="312" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="65" y="334" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="85" y="334" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="105" y="334" width="14" height="14" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <polygon points="95,250 60,280 130,280" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="150" y="250" width="60" height="210" rx="3" stroke="#4A90E2" stroke-width="1.5" opacity="0.07"/>
        <rect x="155" y="262" width="12" height="12" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <rect x="173" y="262" width="12" height="12" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <rect x="191" y="262" width="12" height="12" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <rect x="155" y="282" width="12" height="12" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <rect x="173" y="282" width="12" height="12" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <rect x="191" y="282" width="12" height="12" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <polygon points="180,225 150,250 210,250" stroke="#4A90E2" stroke-width="1" opacity="0.05"/>
        <rect x="240" y="300" width="50" height="160" rx="3" stroke="#4A90E2" stroke-width="1.5" opacity="0.06"/>
        <polygon points="265,275 240,300 290,300" stroke="#4A90E2" stroke-width="1" opacity="0.04"/>
        <path d="M40,460 L40,420 Q48,400 56,420 Q62,400 70,420 L70,460 Z" stroke="#4A90E2" stroke-width="1" opacity="0.07"/>
        <path d="M210,460 L210,415 Q218,395 226,415 Q232,395 240,415 L240,460 Z" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="20" y="520" width="60" height="8" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.07"/>
        <rect x="16" y="510" width="68" height="8" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.07"/>
        <rect x="22" y="500" width="56" height="8" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.07"/>
        <rect x="18" y="490" width="64" height="8" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.07"/>
        <rect x="130" y="500" width="50" height="7" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="134" y="492" width="42" height="7" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <rect x="128" y="484" width="54" height="7" rx="1" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <path d="M0,700 Q80,640 160,660 Q240,620 320,650 Q400,630 500,660 L500,700 L0,700 Z" stroke="#4A90E2" stroke-width="0.8" opacity="0.04"/>
      </svg>
    </div>

    <div class="bg-svg bg-svg--right" aria-hidden="true">
      <svg viewBox="0 0 500 700" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M120,180 L180,180 L180,220 L240,220" stroke="#4A90E2" stroke-width="1.2" opacity="0.08"/>
        <path d="M300,300 L360,300 L360,260 L420,260" stroke="#4A90E2" stroke-width="1.2" opacity="0.07"/>
        <path d="M200,400 L260,400 L260,440 L320,440" stroke="#F5A623" stroke-width="1" opacity="0.06"/>
        <path d="M100,320 L160,320 L160,360 L220,360" stroke="#4A90E2" stroke-width="1" opacity="0.06"/>
        <circle cx="120" cy="180" r="3" fill="#4A90E2" opacity="0.08"/>
        <circle cx="240" cy="220" r="3" fill="#4A90E2" opacity="0.08"/>
        <circle cx="300" cy="300" r="3" fill="#4A90E2" opacity="0.08"/>
        <circle cx="420" cy="260" r="3" fill="#4A90E2" opacity="0.08"/>
        <circle cx="200" cy="400" r="2.5" fill="#F5A623" opacity="0.07"/>
        <circle cx="320" cy="440" r="2.5" fill="#F5A623" opacity="0.07"/>
        <circle cx="100" cy="320" r="2.5" fill="#4A90E2" opacity="0.07"/>
        <circle cx="220" cy="360" r="2.5" fill="#4A90E2" opacity="0.07"/>
        <path d="M380,500 L380,460 Q390,430 400,450 Q410,420 420,440 Q430,400 440,430 L440,500 Z" stroke="#4A90E2" stroke-width="1" opacity="0.08"/>
        <path d="M380,460 Q360,440 350,450" stroke="#4A90E2" stroke-width="0.8" opacity="0.06"/>
        <path d="M420,440 Q440,420 450,430" stroke="#4A90E2" stroke-width="0.8" opacity="0.06"/>
        <circle cx="350" cy="450" r="3" fill="#F5A623" opacity="0.07"/>
        <circle cx="410" cy="425" r="2.5" fill="#4A90E2" opacity="0.06"/>
        <circle cx="450" cy="430" r="2.5" fill="#F5A623" opacity="0.06"/>
        <circle cx="60" cy="120" r="4" stroke="#4A90E2" stroke-width="0.8" opacity="0.06"/>
        <circle cx="440" cy="100" r="3" stroke="#4A90E2" stroke-width="0.8" opacity="0.05"/>
        <circle cx="80" cy="220" r="2" fill="#F5A623" opacity="0.05"/>
        <circle cx="460" cy="340" r="3.5" stroke="#4A90E2" stroke-width="0.8" opacity="0.05"/>
        <path d="M60,115 Q60,108 66,108 Q72,108 72,115" stroke="#4A90E2" stroke-width="0.6" opacity="0.05"/>
        <path d="M60,108 Q60,98 66,98 Q72,98 72,108" stroke="#4A90E2" stroke-width="0.6" opacity="0.04"/>
        <path d="M440,94 Q440,86 446,86 Q452,86 452,94" stroke="#4A90E2" stroke-width="0.6" opacity="0.04"/>
      </svg>
    </div>

    <div class="card-wrapper">
      <div class="register-card">
        <div class="card-icon">
          <svg viewBox="0 0 72 72" width="72" height="72" fill="none">
            <circle cx="36" cy="50" r="18" stroke="#4A90E2" stroke-width="1" opacity="0.10"/>
            <circle cx="36" cy="24" r="11" stroke="#4A90E2" stroke-width="1.2" fill="#4A90E2" fill-opacity="0.06"/>
            <path d="M16,66 C16,54 24,44 36,44 C48,44 56,54 56,66" stroke="#F5A623" stroke-width="1.2" fill="#F5A623" fill-opacity="0.06" opacity="0.35"/>
            <circle cx="30" cy="10" r="2.5" stroke="#4A90E2" stroke-width="0.8" opacity="0.2" fill="#FFF"/>
            <circle cx="36" cy="7" r="3" stroke="#F5A623" stroke-width="0.8" opacity="0.25" fill="#FFF"/>
            <circle cx="42" cy="10" r="2.5" stroke="#4A90E2" stroke-width="0.8" opacity="0.2" fill="#FFF"/>
            <line x1="30" y1="12" x2="36" y2="9" stroke="#4A90E2" stroke-width="0.6" opacity="0.15"/>
            <line x1="36" y1="9" x2="42" y2="12" stroke="#4A90E2" stroke-width="0.6" opacity="0.15"/>
            <line x1="30" y1="12" x2="42" y2="12" stroke="#4A90E2" stroke-width="0.6" opacity="0.10"/>
            <rect x="33" y="48" width="6" height="5" rx="1" stroke="#4A90E2" stroke-width="0.8" opacity="0.2" fill="#FFF"/>
            <circle cx="31" cy="23" r="1.5" fill="#4A90E2" opacity="0.2"/>
            <circle cx="41" cy="23" r="1.5" fill="#4A90E2" opacity="0.2"/>
            <path d="M11,46 L15,44" stroke="#F5A623" stroke-width="0.6" opacity="0.12"/>
            <path d="M61,46 L57,44" stroke="#F5A623" stroke-width="0.6" opacity="0.12"/>
            <path d="M11,50 L15,52" stroke="#4A90E2" stroke-width="0.6" opacity="0.10"/>
            <path d="M61,50 L57,52" stroke="#4A90E2" stroke-width="0.6" opacity="0.10"/>
          </svg>
        </div>

        <h1 class="card-title">创建账号</h1>
        <p class="card-subtitle">注册后即可使用宿舍管理系统</p>

        <el-form
            :model="form"
            :rules="rules"
            ref="formRef"
            label-width="0"
            class="register-form"
            @keyup.enter="handleRegister"
            :show-message="false"
        >
          <el-form-item prop="studentNo">
            <label class="input-label" for="studentNo">学号</label>
            <el-input
                id="studentNo"
                v-model="form.studentNo"
                placeholder="请输入学号"
                size="large"
                class="styled-input"
            >
              <template #prefix>
                <svg class="input-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
                  <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
                  <line x1="10" y1="8" x2="16" y2="8"/>
                  <line x1="10" y1="12" x2="16" y2="12"/>
                </svg>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="name">
            <label class="input-label" for="name">姓名</label>
            <el-input
                id="name"
                v-model="form.name"
                placeholder="请输入姓名"
                size="large"
                class="styled-input"
            >
              <template #prefix>
                <svg class="input-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <label class="input-label" for="password">密码</label>
            <el-input
                id="password"
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="密码（至少6位）"
                size="large"
                class="styled-input"
            >
              <template #prefix>
                <svg class="input-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
              </template>
              <template #suffix>
                <span class="password-toggle" @click="showPassword = !showPassword" :title="showPassword ? '隐藏密码' : '显示密码'">
                  <svg v-if="showPassword" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/>
                    <line x1="1" y1="1" x2="23" y2="23"/>
                  </svg>
                </span>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <label class="input-label" for="confirmPassword">确认密码</label>
            <el-input
                id="confirmPassword"
                v-model="form.confirmPassword"
                :type="showConfirm ? 'text' : 'password'"
                placeholder="请再次输入密码"
                size="large"
                class="styled-input"
            >
              <template #prefix>
                <svg class="input-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  <circle cx="12" cy="16" r="1" fill="currentColor"/>
                </svg>
              </template>
              <template #suffix>
                <span class="password-toggle" @click="showConfirm = !showConfirm" :title="showConfirm ? '隐藏密码' : '显示密码'">
                  <svg v-if="showConfirm" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/>
                    <line x1="1" y1="1" x2="23" y2="23"/>
                  </svg>
                </span>
              </template>
            </el-input>
          </el-form-item>

          <transition name="msg-fade">
            <div v-if="errorMsg" class="error-msg">
              <svg viewBox="0 0 20 20" width="16" height="16" fill="currentColor">
                <path d="M10 0C4.48 0 0 4.48 0 10s4.48 10 10 10 10-4.48 10-10S15.52 0 10 0zm1 15H9v-2h2v2zm0-4H9V5h2v6z"/>
              </svg>
              <span>{{ errorMsg }}</span>
            </div>
          </transition>

          <el-form-item>
            <el-button
                size="large"
                class="submit-btn"
                :loading="loading"
                @click="handleRegister"
            >
              <span class="btn-text">注 册</span>
            </el-button>
          </el-form-item>
        </el-form>

        <div class="card-footer">
          <span class="footer-text">已有账号？</span>
          <router-link to="/login" class="footer-link">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authAPI } from '../api/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const showPassword = ref(false)
const showConfirm = ref(false)
const errorMsg = ref('')

const form = reactive({
  studentNo: '',
  name: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  errorMsg.value = ''
  try {
    await formRef.value.validate()
    loading.value = true

    const { confirmPassword, ...registerData } = form
    await authAPI.register(registerData)

    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    const msg = error.message || '注册失败'
    errorMsg.value = msg
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
:root {
  --primary: #4A90E2;
  --text-main: #333333;
  --text-secondary: #666666;
  --orange: #F5A623;
}

/* ===== 页面 ===== */
.register-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  /* 还原图片的色调分布：上蓝下白 */
  background: radial-gradient(circle at top, #e3f2fd 0%, #f4f9ff 40%, #ffffff 100%);
}

/* ===== 左右背景 ===== */
.bg-svg {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  opacity: .35;
  pointer-events: none;
  z-index: 0;
}

.bg-svg--left {
  left: 0;
  width: 420px;
}

.bg-svg--right {
  right: 0;
  width: 420px;
}

.bg-svg svg {
  width: 100%;
  height: auto;
}

/* ===== 卡片容器 ===== */
.card-wrapper {
  position: relative;
  z-index: 2;
}

/* ===== 毛玻璃卡片 ===== */
.register-card {
  width: 380px; /* 调整宽度使其更显精致 */
  padding: 38px 36px 28px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.98); /* 提高不透明度，贴近图片 */
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  /* 营造卡片的悬浮感 */
  box-shadow: 0 10px 40px rgba(74, 144, 226, 0.08), 0 4px 12px rgba(0, 0, 0, 0.02);
  transition: all .35s ease;
}

/* ===== logo ===== */
.card-icon {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}

/* ===== 标题 ===== */
.card-title {
  margin: 0;
  text-align: center;
  font-size: 24px; /* 缩小标题 */
  font-weight: 800;
  color: #2c3e50;
  letter-spacing: 1px;
}

.card-subtitle {
  margin-top: 8px;
  margin-bottom: 28px;
  text-align: center;
  font-size: 13px;
  color: #7f8c8d;
}

/* ===== label ===== */
.input-label {
  display: block;
  margin-bottom: 8px;
  margin-left: 2px;
  font-size: 13px;
  font-weight: 500;
  color: #34495e;
}

/* ===== form ===== */
.register-form {
  width: 100%;
}

/* ===== 输入框 ===== */
.styled-input {
  --el-input-height: 48px; /* 稍微调低输入框高度以配合整体比例 */
}

.styled-input :deep(.el-input__wrapper) {
  border-radius: 8px !important; /* 改为小圆角 */
  background: #ffffff !important;
  border: 1px solid #dcdfe6 !important;
  box-shadow: none !important;
  padding: 0 12px;
  transition: all .25s ease;
}

.styled-input :deep(.el-input__wrapper:hover) {
  border-color: #a0cfff !important;
}

.styled-input :deep(.el-input__wrapper.is-focus) {
  background: #fff !important;
  border-color: #4A90E2 !important;
  box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.15) !important;
}

.styled-input :deep(.el-input__inner) {
  font-size: 14px;
  color: #2c3e50;
}

.styled-input :deep(.el-input__inner::placeholder) {
  color: #a8abb2;
}

.input-icon {
  color: #a8abb2;
  margin-right: 4px;
}

/* ===== 密码显示 ===== */
.password-toggle {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #a8abb2;
  transition: .25s;
}

.password-toggle:hover {
  color: #4A90E2;
}

/* ===== 错误提示 ===== */
.error-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: -8px;
  margin-bottom: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  background: rgba(239, 68, 68, .08);
  color: #ef4444;
  font-size: 13px;
}

/* ===== 登录按钮 ===== */
.submit-btn {
  width: 100%;
  height: 48px;
  margin-top: 8px;
  border: none !important;
  border-radius: 8px !important;
  background: #F5A623 !important; /* 纯正的活力橙 */
  box-shadow: 0 6px 16px rgba(245, 166, 35, 0.25); /* 橙色发光阴影 */
  transition: all .25s ease;
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(245, 166, 35, 0.35);
  background: #f7b03e !important;
}

.submit-btn span {
  color: white;
}

.btn-text {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
}

/* ===== footer ===== */
.card-footer {
  margin-top: 24px;
  padding-top: 20px;
  text-align: center;
  border-top: 1px solid #f0f2f5;
}

.footer-text {
  color: #909399;
  font-size: 13px;
}

.footer-link {
  color: #4A90E2; /* 使用主题蓝，突出可点击状态 */
  text-decoration: underline; /* 添加下划线 */
  text-underline-offset: 3px; /* 让下划线稍微下沉一点，避免和文字粘连，更精致 */
  margin-left: 4px;
  font-size: 13px; /* 字体大小与前面保持一致 */
  font-weight: normal; /* 取消原本的加粗（600），与前面字体粗细保持一致 */
  transition: color 0.2s;
}

.footer-link:hover {
  color: #357ebd; /* 悬停时颜色轻微加深 */
}

/* ===== 动画 ===== */
.msg-fade-enter-active,
.msg-fade-leave-active {
  transition: .3s;
}

.msg-fade-enter-from,
.msg-fade-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .bg-svg {
    display: none;
  }

  .register-card {
    width: 85vw;
    padding: 32px 24px;
  }

  .card-title {
    font-size: 22px;
  }
}

/* ===== 强制显示背景 SVG 图案 ===== */
.bg-svg {
  opacity: 1 !important; /* 覆盖原有容器可能存在的整体透明度（如登录页原本的 0.35） */
}

/* 强制覆盖 HTML 中 opacity="0.05" 等极低的内联透明度 */
.bg-svg svg rect,
.bg-svg svg circle,
.bg-svg svg path,
.bg-svg svg polygon {
  opacity: 0.6 !important; /* 0.6 是一个比较适中的透明度，不会喧宾夺主。如果你想要更深，可以改成 0.8 或 1 */
}

/* ===== 强制显示卡片顶部的小人图标细节 ===== */
.card-icon svg circle,
.card-icon svg path,
.card-icon svg rect,
.card-icon svg line {
  opacity: 0.8 !important;
}
</style>