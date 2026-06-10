<template>
  <div v-if="visible" class="modal-overlay" @click.self="handleClose">
    <div class="logout-modal">
      <div class="logout-modal-header">
        <h2>退出登录</h2>
        <button class="close-button" type="button" @click="handleClose">×</button>
      </div>
      <div class="logout-modal-body">
        <div class="logout-icon">👋</div>
        <p class="logout-title">确定要退出当前账号吗？</p>
        <p class="logout-desc">退出后需要重新登录才能继续使用</p>
      </div>
      <div class="logout-modal-footer">
        <button type="button" class="cancel-btn" @click="handleClose">取消</button>
        <button type="button" class="confirm-btn" :disabled="loading" @click="handleConfirm">
          {{ loading ? '退出中...' : '确认退出' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { logoutUser } from '../utils/auth'

defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close'])

const loading = ref(false)

const handleClose = () => {
  if (loading.value) return
  emit('close')
}

const handleConfirm = async () => {
  loading.value = true
  try {
    await logoutUser()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.logout-modal {
  background: white;
  padding: 32px;
  border-radius: 20px;
  width: 90%;
  max-width: 420px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.logout-modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.logout-modal-header h2 {
  font-size: 22px;
  font-weight: 800;
  color: #1f2937;
}

.close-button {
  background: none;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #9ca3af;
  line-height: 1;
}

.close-button:hover {
  color: #6b7280;
}

.logout-modal-body {
  text-align: center;
  margin-bottom: 28px;
}

.logout-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.logout-title {
  font-size: 16px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 8px;
}

.logout-desc {
  font-size: 14px;
  color: #6b7280;
}

.logout-modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn,
.confirm-btn {
  padding: 10px 24px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn {
  background: white;
  border: 1px solid #e5e7eb;
  color: #374151;
}

.cancel-btn:hover {
  background: #f9fafb;
}

.confirm-btn {
  background: #aa8eff;
  border: none;
  color: white;
}

.confirm-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(170, 142, 255, 0.4);
}

.confirm-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
</style>
