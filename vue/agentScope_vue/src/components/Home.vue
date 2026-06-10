<template>
  <div class="home" :style="{ backgroundImage: `url(${bg})` }">
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo">
          <img :src="icon1" alt="Logo" class="logo-icon" />
          <span class="logo-text">Mindora</span>
        </div>
        <div class="nav-links">
          <a href="#" class="nav-link">产品</a>
          <a href="#" class="nav-link">功能</a>
          <a href="#" class="nav-link">定价</a>
          <a href="#" class="nav-link">帮助中心</a>
          <a href="#" class="nav-link">关于我们</a>
        </div>
        <div class="nav-actions">
          <button class="btn btn-secondary" @click="handleLogin">登录</button>
          <button class="btn btn-primary" @click="handleExperience">立即体验</button>
        </div>
      </div>
    </nav>

    <main class="hero-section">
      <div class="hero-content">
        <div class="hero-text">
          <div class="badge">
            <span class="badge-icon">✨</span>
            <span class="badge-text">新一代 AI 智能体平台</span>
          </div>
          <h1 class="hero-title">
            <span class="title-gradient">Mindora</span>
            <br />
            你的智能伙伴，<br />
            让想法变为现实
          </h1>
          <p class="hero-description">
            Mindora 是一个强大的 AI 智能体平台，<br />
            帮助你创建、定制专属智能体，探索无限可能。
          </p>
          <div class="hero-actions">
            <button class="btn btn-large btn-primary">
              开始探索
              <span class="btn-icon">→</span>
            </button>
            <button class="btn btn-large btn-outline">
              <span class="btn-icon">▶</span>
              观看视频
            </button>
          </div>
          <div class="scroll-hint">
            <span>了解更多</span>
            <span class="scroll-arrow">↓</span>
          </div>
        </div>
        <div class="hero-visual">
          <div class="robot-container">
            <div class="robot-glow"></div>
          </div>
        </div>
      </div>
    </main>

    <section class="features-section">
      <div class="features-container">
        <div class="feature-card">
          <div class="feature-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2C6.48 2 2 6.48 2 12C2 17.52 6.48 22 12 22C17.52 22 22 17.52 22 12C22 6.48 17.52 2 12 2ZM12 20C7.59 20 4 16.41 4 12C4 7.59 7.59 4 12 4C16.41 4 20 7.59 20 12C20 16.41 16.41 20 12 20ZM8 13C8.55228 13 9 12.5523 9 12C9 11.4477 8.55228 11 8 11C7.44772 11 7 11.4477 7 12C7 12.5523 7.44772 13 8 13Z" fill="currentColor" />
              <path d="M16 13C16.5523 13 17 12.5523 17 12C17 11.4477 16.5523 11 16 11C15.4477 11 15 11.4477 15 12C15 12.5523 15.4477 13 16 13Z" fill="currentColor" />
              <path d="M12 18C13.6569 18 15 16.6569 15 15H9C9 16.6569 10.3431 18 12 18Z" fill="currentColor" />
            </svg>
          </div>
          <div class="feature-content">
            <h3>智能对话</h3>
            <p>自然流畅的对话体验</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2C6.48 2 2 6.48 2 12C2 17.52 6.48 22 12 22C17.52 22 22 17.52 22 12C22 6.48 17.52 2 12 2ZM18 12C18 13.66 17.59 15.18 16.88 16.45L15.5 15.07C15.82 14.14 16 13.1 16 12C16 10.9 15.82 9.86 15.5 8.93L16.88 7.55C17.59 8.82 18 10.34 18 12ZM12 8C13.1 8 14.14 8.18 15.07 8.5L16.45 7.12C15.18 6.41 13.66 6 12 6C10.34 6 8.82 6.41 7.55 7.12L8.93 8.5C9.86 8.18 10.9 8 12 8ZM7.12 16.88C6.41 15.61 6 14.09 6 12.5C6 10.91 6.41 9.39 7.12 8.12L8.5 9.5C8.18 10.43 8 11.47 8 12.5C8 13.53 8.18 14.57 8.5 15.5L7.12 16.88Z" fill="currentColor" />
            </svg>
          </div>
          <div class="feature-content">
            <h3>个性化定制</h3>
            <p>打造专属智能体</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 1L3 5V11C3 16.55 6.84 21.74 12 23C17.16 21.74 21 16.55 21 11V5L12 1ZM12 21C8.25 19.94 6 16.1 6 11.22V6.3L12 3.18L18 6.3V11.22C18 16.1 15.75 19.94 12 21ZM12 7C9.79 7 8 8.79 8 11C8 13.21 9.79 15 12 15C14.21 15 16 13.21 16 11C16 8.79 14.21 7 12 7Z" fill="currentColor" />
            </svg>
          </div>
          <div class="feature-content">
            <h3>多场景应用</h3>
            <p>满足各种需求场景</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 1L3 5V11C3 16.55 6.84 21.74 12 23C17.16 21.74 21 16.55 21 11V5L12 1ZM12 21C8.25 19.94 6 16.1 6 11.22V6.3L12 3.18L18 6.3V11.22C18 16.1 15.75 19.94 12 21Z" fill="currentColor" />
              <path d="M12 7C9.79 7 8 8.79 8 11C8 13.21 9.79 15 12 15C14.21 15 16 13.21 16 11C16 8.79 14.21 7 12 7Z" fill="currentColor" />
            </svg>
          </div>
          <div class="feature-content">
            <h3>安全可靠</h3>
            <p>隐私保护与数据安全</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import icon1 from '../assets/icon1.png'
import bg from '../assets/bg.png'

const router = useRouter()

const handleLogin = () => {
  router.push('/login')
}

const handleExperience = () => {
  router.push('/chat')
}
</script>

<style scoped>
.home {
  min-height: 100vh;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed;
  color: #fff;
  position: relative;
  overflow-x: hidden;
}

.home::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(10, 6, 21, 0.1) 0%, rgba(10, 6, 21, 0.4) 50%, rgba(10, 6, 21, 0.6) 100%);
  z-index: 0;
}

.stars {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.star {
  position: absolute;
  width: 3px;
  height: 3px;
  background: #fff;
  border-radius: 50%;
  animation: twinkle 3s infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  padding: 20px 0;
  background: rgba(10, 6, 21, 0.2);
  backdrop-filter: blur(8px);
}

.nav-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 700;
}

.logo-icon {
  width: 80px;
  height: 80px;
  object-fit: contain;
}

.nav-links {
  display: flex;
  gap: 40px;
  margin-left: 60px;
}

.nav-link {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 15px;
  transition: color 0.3s;
}

.nav-link:hover {
  color: #fff;
}

.nav-actions {
  display: flex;
  gap: 12px;
}

.btn {
  padding: 10px 24px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.2);
}

.btn-primary {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(139, 92, 246, 0.4);
}

.btn-large {
  padding: 16px 32px;
  font-size: 16px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-outline {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.2);
}

.hero-section {
  padding-top: 120px;
  min-height: 100vh;
}

.hero-content {
  max-width: 1280px;
  margin: 0 auto;
  padding: 60px 40px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 60px;
  align-items: center;
}

.hero-text {
  z-index: 10;
}

.badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 100px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 24px;
}

.badge-icon {
  font-size: 16px;
}

.hero-title {
  font-size: 64px;
  font-weight: 700;
  line-height: 1.1;
  margin: 0 0 24px;
}

.title-gradient {
  background: linear-gradient(135deg, #a78bfa 0%, #6366f1 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-description {
  font-size: 18px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 32px;
}

.hero-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 48px;
}

.scroll-hint {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.scroll-arrow {
  font-size: 20px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(5px); }
}

.hero-visual {
  position: relative;
  height: 500px;
}

.robot-container {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 400px;
  height: 400px;
}

.robot-glow {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.4) 0%, transparent 70%);
  animation: pulse 3s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.1); opacity: 0.8; }
}

.features-section {
  padding: 0 40px 80px;
  position: relative;
  z-index: 10;
}

.features-container {
  max-width: 1280px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  padding: 32px;
}

.feature-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.feature-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2) 0%, rgba(139, 92, 246, 0.2) 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #a78bfa;
  border: 1px solid rgba(139, 92, 246, 0.3);
}

.feature-icon svg {
  width: 28px;
  height: 28px;
}

.feature-content h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 4px;
}

.feature-content p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

@media (max-width: 1024px) {
  .hero-content {
    grid-template-columns: 1fr;
    text-align: center;
  }

  .hero-title {
    font-size: 42px;
  }

  .nav-links {
    display: none;
  }

  .features-container {
    grid-template-columns: repeat(2, 1fr);
  }

  .hero-actions {
    justify-content: center;
  }

  .scroll-hint {
    align-items: center;
  }
}

@media (max-width: 640px) {
  .nav-container {
    padding: 0 20px;
  }

  .hero-content {
    padding: 40px 20px;
  }

  .hero-title {
    font-size: 32px;
  }

  .features-container {
    grid-template-columns: 1fr;
  }

  .hero-actions {
    flex-direction: column;
  }

  .hero-visual {
    height: 300px;
  }

  .robot-container {
    width: 250px;
    height: 250px;
  }
}
</style>
