<template>
  <div class="login-page" :style="{ backgroundImage: `url(${lbg})` }">
    <div class="login-container">
      <button class="back-button" @click="handleBackToHome">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        返回首页
      </button>
      <div class="login-form">
        <div class="form-header">
          <h2 class="welcome-title">欢迎回来 👋</h2>
          <p class="welcome-subtitle">登录 Mindora，继续你的智能之旅</p>
        </div>

        <!-- 登录方式切换 -->
        <div class="login-tabs">
          <button :class="['tab-button', { active: currentTab === 'login' }]" @click="currentTab = 'login'">
            <svg class="tab-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M18 8H16V6C16 3.79 14.21 2 12 2C9.79 2 8 3.79 8 6V8H6C4.9 8 4 8.9 4 10V20C4 21.1 4.9 22 6 22H18C19.1 22 20 21.1 20 20V10C20 8.9 19.1 8 18 8ZM10 6C10 4.9 10.9 4 12 4C13.1 4 14 4.9 14 6V8H10V6Z" fill="currentColor" />
            </svg>
            密码登录
          </button>
          <button :class="['tab-button', { active: currentTab === 'register' }]" @click="currentTab = 'register'">
            <svg class="tab-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M20 2H4C2.9 2 2 2.9 2 4V20C2 21.1 2.9 22 4 22H20C21.1 22 22 21.1 22 20V4C22 2.9 21.1 2 20 2ZM20 20H4V4H20V20ZM18 16H6V8H18V16ZM12 13C13.1 13 14 12.1 14 11S13.1 9 12 9 10 9.9 10 11 10.9 13 12 13Z" fill="currentColor" />
            </svg>
            立即注册
          </button>
        </div>

        <!-- 登录表单 -->
        <div v-if="currentTab === 'login'">
          <!-- 手机号输入框 -->
          <div class="input-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 12C14.21 12 16 10.21 16 8S14.21 4 12 4 8 5.79 8 8 9.79 12 12 12ZM12 14C9.33 14 4 15.34 4 18V20H20V18C20 15.34 14.67 14 12 14Z" fill="currentColor" />
              </svg>
              <input 
                type="text" 
                class="form-input" 
                placeholder="手机号" 
                v-model="loginForm.userPhone"
              />
            </div>
          </div>

          <!-- 密码输入框 -->
          <div class="input-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M18 8H16V6C16 3.79 14.21 2 12 2C9.79 2 8 3.79 8 6V8H6C4.9 8 4 8.9 4 10V20C4 21.1 4.9 22 6 22H18C19.1 22 20 21.1 20 20V10C20 8.9 19.1 8 18 8ZM10 6C10 4.9 10.9 4 12 4C13.1 4 14 4.9 14 6V8H10V6Z" fill="currentColor" />
              </svg>
              <input 
                :type="showPassword ? 'text' : 'password'" 
                class="form-input" 
                placeholder="密码" 
                v-model="loginForm.password"
              />
              <button class="password-toggle" @click="togglePassword">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 7C14.76 7 17 9.24 17 12S14.76 17 12 17 7 14.76 7 12 9.24 7 12 7ZM12 9C10.34 9 9 10.34 9 12S10.34 15 12 15 15 13.66 15 12 13.66 9 12 9ZM12 4.5C16.97 4.5 21.17 7.84 22.67 12.5C21.17 17.16 16.97 20.5 12 20.5S2.83 17.16 1.33 12.5C2.83 7.84 7.03 4.5 12 4.5ZM12 19C15.87 19 19.35 16.65 20.65 13.5C19.35 10.35 15.87 8 12 8S4.65 10.35 3.35 13.5C4.65 16.65 8.13 19 12 19Z" fill="currentColor" />
                </svg>
              </button>
            </div>
          </div>

          <!-- 记住我 & 忘记密码 -->
          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" class="checkbox-input" v-model="rememberMe" />
              <span class="checkbox-custom"></span>
              <span class="checkbox-label">记住我</span>
            </label>
            <a href="#" class="forgot-password">忘记密码？</a>
          </div>

          <!-- 登录按钮 -->
          <button class="login-button" @click="handleLogin" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </div>

        <!-- 注册表单 -->
        <div v-else-if="currentTab === 'register'">
          <!-- 手机号输入框 (注册) -->
          <div class="input-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 12C14.21 12 16 10.21 16 8S14.21 4 12 4 8 5.79 8 8 9.79 12 12 12ZM12 14C9.33 14 4 15.34 4 18V20H20V18C20 15.34 14.67 14 12 14Z" fill="currentColor" />
              </svg>
              <input 
                type="text" 
                class="form-input" 
                placeholder="手机号" 
                v-model="registerForm.userPhone"
              />
            </div>
          </div>

          <!-- 密码输入框 (注册) -->
          <div class="input-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M18 8H16V6C16 3.79 14.21 2 12 2C9.79 2 8 3.79 8 6V8H6C4.9 8 4 8.9 4 10V20C4 21.1 4.9 22 6 22H18C19.1 22 20 21.1 20 20V10C20 8.9 19.1 8 18 8ZM10 6C10 4.9 10.9 4 12 4C13.1 4 14 4.9 14 6V8H10V6Z" fill="currentColor" />
              </svg>
              <input 
                :type="showPassword ? 'text' : 'password'" 
                class="form-input" 
                placeholder="密码" 
                v-model="registerForm.password"
              />
              <button class="password-toggle" @click="togglePassword">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 7C14.76 7 17 9.24 17 12S14.76 17 12 17 7 14.76 7 12 9.24 7 12 7ZM12 9C10.34 9 9 10.34 9 12S10.34 15 12 15 15 13.66 15 12 13.66 9 12 9ZM12 4.5C16.97 4.5 21.17 7.84 22.67 12.5C21.17 17.16 16.97 20.5 12 20.5S2.83 17.16 1.33 12.5C2.83 7.84 7.03 4.5 12 4.5ZM12 19C15.87 19 19.35 16.65 20.65 13.5C19.35 10.35 15.87 8 12 8S4.65 10.35 3.35 13.5C4.65 16.65 8.13 19 12 19Z" fill="currentColor" />
                </svg>
              </button>
            </div>
          </div>

          <!-- 确认密码输入框 -->
          <div class="input-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M18 8H16V6C16 3.79 14.21 2 12 2C9.79 2 8 3.79 8 6V8H6C4.9 8 4 8.9 4 10V20C4 21.1 4.9 22 6 22H18C19.1 22 20 21.1 20 20V10C20 8.9 19.1 8 18 8ZM10 6C10 4.9 10.9 4 12 4C13.1 4 14 4.9 14 6V8H10V6Z" fill="currentColor" />
              </svg>
              <input 
                :type="showPassword ? 'text' : 'password'" 
                class="form-input" 
                placeholder="确认密码" 
                v-model="registerForm.confirmPassword"
              />
              <button class="password-toggle" @click="togglePassword">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 7C14.76 7 17 9.24 17 12S14.76 17 12 17 7 14.76 7 12 9.24 7 12 7ZM12 9C10.34 9 9 10.34 9 12S10.34 15 12 15 15 13.66 15 12 13.66 9 12 9ZM12 4.5C16.97 4.5 21.17 7.84 22.67 12.5C21.17 17.16 16.97 20.5 12 20.5S2.83 17.16 1.33 12.5C2.83 7.84 7.03 4.5 12 4.5ZM12 19C15.87 19 19.35 16.65 20.65 13.5C19.35 10.35 15.87 8 12 8S4.65 10.35 3.35 13.5C4.65 16.65 8.13 19 12 19Z" fill="currentColor" />
                </svg>
              </button>
            </div>
          </div>

          <!-- 注册按钮 -->
          <button class="login-button" @click="handleRegister" :disabled="loading">
            {{ loading ? '注册中...' : '注册' }}
          </button>
        </div>

        <!-- 分隔线 -->
        <div class="divider" v-if="currentTab === 'login'">
          <span class="divider-text">其他登录方式</span>
        </div>

        <!-- 社交登录 -->
        <div class="social-login" v-if="currentTab === 'login'">
          <button class="social-button">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2C6.48 2 2 6.48 2 12C2 17.52 6.48 22 12 22C17.52 22 22 17.52 22 12C22 6.48 17.52 2 12 2ZM11 17H9V12H7V9H9V7.5C9 5.57 10.14 4 13 4H15V7H13C12.45 7 12 7.45 12 8V9H15V12H12V17Z" fill="currentColor" />
            </svg>
          </button>
          <button class="social-button">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 5C13.66 5 15 6.34 15 8C15 9.66 13.66 11 12 11C10.34 11 9 9.66 9 8C9 6.34 10.34 5 12 5ZM18 17.41C16.44 15.95 14.32 15 12 15C9.68 15 7.56 15.95 6 17.41V16H18V17.41Z" fill="currentColor" />
            </svg>
          </button>
          <button class="social-button">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M8.5 11C9.33 11 10 10.33 10 9.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11ZM15.5 11C16.33 11 17 10.33 17 9.5S16.33 8 15.5 8 14 8.67 14 9.5 14.67 11 15.5 11ZM12 3C7.03 3 3 7.03 3 12C3 16.97 7.03 21 12 21C16.97 21 21 16.97 21 12C21 7.03 16.97 3 12 3ZM12 19C8.69 19 5.85 17.18 4.48 14.56C5.43 13.94 6.71 13.5 8 13.5C8.5 13.5 8.98 13.56 9.43 13.67C10.21 14.44 11.21 14.9 12.28 14.97L12 15C12 15 12 15 12 15C12 15 12 15 12 15C13.21 15 14.34 14.68 15.34 14.13C16.67 14.5 18.13 14.5 19.5 14.13C19.16 15.85 18.05 17.35 16.58 18.41C15.17 19.42 13.63 20 12 20V19Z" fill="currentColor" />
            </svg>
          </button>
        </div>

        <!-- 注册链接 -->
        <!-- <div class="register-link">
          <span>还没有账号？</span>
          <a href="#">立即注册</a>
        </div> -->
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import lbg from '../assets/lbg.png'
import { login, register } from '../api/login' // Add register API
import { saveUserSession } from '../utils/auth'

const router = useRouter()
const route = useRoute()

const currentTab = ref('login') // New: controls login/register tab

const loginForm = reactive({
  userPhone: '',
  password: ''
})

const registerForm = reactive({
  userPhone: '',
  password: '',
  confirmPassword: ''
})

const showPassword = ref(false)
const loading = ref(false)
const rememberMe = ref(false)

const handleBackToHome = () => {
  router.push('/')
}

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const handleLogin = async () => {
  if (currentTab.value !== 'login') return; // Only execute if on login tab

  if (!loginForm.userPhone || !loginForm.password) {
    alert('请输入手机号和密码')
    return
  }

  loading.value = true
  try {
    const res = await login(loginForm)
    if (res.code === '0000') {
      saveUserSession(res.data, rememberMe.value)
      alert('登录成功！')
      const redirectPath = typeof route.query.redirect === 'string' ? route.query.redirect : '/chat'
      router.replace(redirectPath)
    } else {
      alert(res.info || '登录失败')
    }
  } catch (error) {
    console.error('登录错误:', error)
    alert('登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (currentTab.value !== 'register') return; // Only execute if on register tab

  if (!registerForm.userPhone || !registerForm.password || !registerForm.confirmPassword) {
    alert('请输入所有注册信息');
    return;
  }

  if (registerForm.password !== registerForm.confirmPassword) {
    alert('两次输入的密码不一致');
    return;
  }

  loading.value = true;
  try {
    const res = await register({
      userPhone: registerForm.userPhone,
      password: registerForm.password
    });
    if (res.code === '0000') {
      alert('注册成功！请使用您的账号密码登录');
      currentTab.value = 'login'; // Switch to login tab after successful registration
      // Optionally pre-fill login form with registered phone number
      loginForm.userPhone = registerForm.userPhone;
      loginForm.password = ''; // Clear password
    } else {
      alert(res.info || '注册失败');
    }
  } catch (error) {
    console.error('注册错误:', error);
    alert('注册失败，请稍后重试');
  } finally {
    loading.value = false;
  }
}

</script>

<style scoped>
.login-page {
  height: 100vh;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 40px 80px;
  position: relative;
  overflow: hidden;
}

.login-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.15) 0%, rgba(99, 102, 241, 0.15) 100%);
}

.login-container {
  width: 100%;
  max-width: 560px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  position: relative;
  z-index: 1;
  padding: 50px 60px;
}

.back-button {
  display: flex;
  align-items: center;
  gap: 8px;
  background: none;
  border: none;
  color: #6b7280;
  font-size: 14px;
  cursor: pointer;
  padding: 0;
  margin-bottom: 20px;
  transition: color 0.3s;
}

.back-button:hover {
  color: #6366f1;
}

.back-button svg {
  width: 20px;
  height: 20px;
}

.login-form {
  width: 100%;
}

.form-header {
  text-align: center;
  margin-bottom: 30px;
}

.welcome-title {
  font-size: 30px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 8px;
}

.welcome-subtitle {
  font-size: 16px;
  color: #6b7280;
  margin: 0;
}

/* 登录标签 */
.login-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.tab-button {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 24px;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  background: #fff;
  color: #6b7280;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.tab-button.active {
  background: #f0f4ff;
  border-color: #6366f1;
  color: #6366f1;
}

.tab-icon {
  width: 18px;
  height: 18px;
}

/* 输入框 */
.input-group {
  margin-bottom: 18px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 18px;
  width: 20px;
  height: 20px;
  color: #9ca3af;
}

.form-input {
  width: 100%;
  padding: 16px 52px 16px 52px;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  font-size: 15px;
  color: #1f2937;
  background: #fff;
  transition: all 0.3s;
}

.form-input:focus {
  outline: none;
  border-color: #6366f1;
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1);
}

.form-input::placeholder {
  color: #9ca3af;
}

.password-toggle {
  position: absolute;
  right: 18px;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  color: #9ca3af;
  display: flex;
  align-items: center;
  justify-content: center;
}

.password-toggle svg {
  width: 20px;
  height: 20px;
}

/* 表单选项 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.checkbox-input {
  display: none;
}

.checkbox-custom {
  width: 18px;
  height: 18px;
  border: 2px solid #d1d5db;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  flex-shrink: 0;
}

.checkbox-input:checked + .checkbox-custom {
  background: #6366f1;
  border-color: #6366f1;
}

.checkbox-input:checked + .checkbox-custom::after {
  content: '✓';
  color: #fff;
  font-size: 12px;
  font-weight: bold;
}

.checkbox-label {
  font-size: 14px;
  color: #6b7280;
}

.forgot-password {
  font-size: 14px;
  color: #6366f1;
  text-decoration: none;
  font-weight: 500;
}

.forgot-password:hover {
  text-decoration: underline;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(99, 102, 241, 0.3);
}

.login-button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* 分隔线 */
.divider {
  display: flex;
  align-items: center;
  margin: 24px 0;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e5e7eb;
}

.divider-text {
  padding: 0 16px;
  font-size: 13px;
  color: #9ca3af;
}

/* 社交登录 */
.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;
}

.social-button {
  width: 52px;
  height: 52px;
  border: 1px solid #e5e7eb;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  color: #374151;
}

.social-button:hover {
  border-color: #6366f1;
  color: #6366f1;
  transform: translateY(-2px);
}

.social-button svg {
  width: 26px;
  height: 26px;
}

/* 注册链接 */
.register-link {
  text-align: center;
  font-size: 15px;
  color: #6b7280;
}

.register-link a {
  color: #6366f1;
  text-decoration: none;
  font-weight: 600;
}

.register-link a:hover {
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 640px) {
  .login-page {
    padding: 20px;
  }

  .login-container {
    padding: 50px 30px;
  }

  .welcome-title {
    font-size: 26px;
  }

  .login-tabs {
    gap: 8px;
  }

  .tab-button {
    padding: 12px 16px;
    font-size: 14px;
  }
}
</style>
