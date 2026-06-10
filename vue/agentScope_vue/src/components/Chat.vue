<template>
  <div class="chat-container">
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <img src="../assets/icon1.png" alt="Logo" class="logo-img" />
          <span class="logo-text">Mindora</span>
        </div>
      </div>
      <button class="new-chat-btn" @click="createNewChat">
        <span class="plus-icon">+</span>
        <span>新建对话</span>
      </button>
      <nav class="nav-menu">
        <router-link to="/chat" class="nav-item active">
          <span>对话</span>
        </router-link>
        <router-link to="/agent" class="nav-item">
          <span>智能体</span>
        </router-link>
        <a href="#" class="nav-item">
          <span>探索</span>
        </a>
        <a href="#" class="nav-item">
          <span>应用中心</span>
        </a>
      </nav>
      <div class="recent-chats">
        <div class="section-header">
          <span class="section-title">最近对话</span>
          <button class="search-btn"><img :src="sousuoIcon" alt="搜索" class="search-icon" /></button>
        </div>
        <div class="chat-list">
          <div v-for="chat in chatList" :key="getSessionId(chat)" 
               class="chat-item" 
               :class="{ active: currentSessionId === getSessionId(chat) }"
               @click="loadSession(chat)">
            <span class="chat-dot"></span>
            <span class="chat-title">{{ getSessionTitle(chat) }}</span>
            <div class="chat-item-actions">
              <span class="chat-time">{{ getSessionTime(chat) }}</span>
              <button
                type="button"
                class="delete-chat-btn"
                :disabled="deletingSessionId === getSessionId(chat)"
                @click.stop="handleDeleteSession(chat)"
              >
                ×
              </button>
            </div>
          </div>
        </div>
      </div>
      <div class="sidebar-footer">
        <div class="pro-card">
          <div class="pro-avatar">
            <img src="../assets/icon1.png" alt="Pro" />
          </div>
          <div class="pro-info">
            <div class="pro-name">Mindora Pro</div>
          </div>
          <button class="upgrade-btn">升级</button>
        </div>
        <div class="user-profile">
          <div class="user-avatar">👤</div>
          <div class="user-info">
            <div class="user-name">{{ currentUserName }}</div>
          </div>
          <button class="settings-btn" @click="showLogoutModal = true">⚙️</button>
        </div>
      </div>
    </div>
    <LogoutModal :visible="showLogoutModal" @close="showLogoutModal = false" />
    <div class="main-content">
      <div class="chat-header">
        <div class="chat-title-header">
          <div class="ai-avatar">
            <img src="../assets/icon2.png" alt="AI" />
          </div>
          <span class="ai-name">Mindora 助手</span>
        </div>
        <div class="header-actions">
          <button class="action-btn">分享对话</button>
          <button class="action-btn">⋮</button>
        </div>
      </div>
      <div class="messages-area" ref="messagesArea">
        <div v-for="(msg, index) in messages" :key="index" 
             :class="['message', msg.role === 'user' ? 'user-message' : 'assistant-message']">
          <div class="message-avatar">
            <img v-if="msg.role !== 'user'" src="../assets/icon2.png" alt="AI" />
            <span v-else>👤</span>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span v-if="msg.role !== 'user'" class="sender-name">Mindora</span>
            </div>
            <div class="message-bubble">
              <div v-if="msg.role === 'assistant' && msg.message === '' && isTyping && index === messages.length - 1" class="typing-indicator">
                <span></span><span></span><span></span>
              </div>
              <div v-else class="message-text" :class="{ 'typing': isTyping && index === messages.length - 1 && msg.role === 'assistant' }">{{ msg.message }}</div>
            </div>
          </div>
        </div>
      </div>
      <div class="input-area">
        <div class="input-wrapper">
          <textarea
            v-model="inputMessage"
            placeholder="输入你的问题，或使用 @ 提及智能体，使用 / 选择能力"
            rows="1"
            @keydown.enter.prevent="sendMessage"
            @input="autoResize"
            ref="textarea"
          ></textarea>
          <div class="input-actions">
            <div class="left-actions">
              <button class="action-item">
                <img :src="ITIcon" alt="深度思考" class="action-img" />
                <span>深度思考</span>
              </button>
              <button class="action-item">
                <img :src="weixingIcon" alt="联网搜索" class="action-img" />
                <span>联网搜索</span>
              </button>
              <button class="action-item">
                <img :src="shangchuanIcon" alt="上传文件" class="action-img" />
                <span>上传文件</span>
              </button>
              <button class="action-item">
                <img :src="tuIcon" alt="图像生成" class="action-img" />
                <span>图像生成</span>
              </button>
            </div>
            <button class="send-btn" @click="sendMessage" :disabled="isTyping">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="white">
                <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z" />
              </svg>
            </button>
          </div>
        </div>
        <div class="disclaimer">
          内容由 AI 生成，请注意甄别准确性
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, nextTick, onMounted } from 'vue'
import { listSessionKey, listDetail, chat, deleteSession } from '../api/session'
import { getGuestUserId, getToken, getUserInfo } from '../utils/auth'
import { decodeSessionTitle, decodeSessionTitleSync, encodeSessionId, ensureValidSessionId, formatSessionTitle, getStoredSessionTitle, removeSessionTitle, saveSessionTitle } from '../utils/sessionId'
import ITIcon from '../assets/IT.png'
import shangchuanIcon from '../assets/shangchuan.png'
import tuIcon from '../assets/tu.png'
import weixingIcon from '../assets/weixing.png'
import codeIcon from '../assets/IT.png' // Placeholder for Code Interpretation icon
import sousuoIcon from '../assets/sousuo.png'
import { useRoute } from 'vue-router' // Import useRoute
import LogoutModal from './LogoutModal.vue'

const route = useRoute() // Initialize route
const showLogoutModal = ref(false)

const inputMessage = ref('')
const textarea = ref(null)
const messagesArea = ref(null)
const chatList = ref([])
const messages = ref([])
const currentSessionId = ref(null)
const isTyping = ref(false)
const currentAgentId = ref(null) // New ref for agent ID
const deletingSessionId = ref(null)
const currentUserName = computed(() => getUserInfo()?.userName || '游客用户')

const getCurrentUserId = () => {
  const userInfo = getUserInfo()
  return userInfo?.userPhone || getGuestUserId()
}

const getSessionId = (chat) => {
  if (typeof chat === 'object' && chat !== null) {
    return chat.sessionId || chat.id || JSON.stringify(chat)
  }
  return String(chat)
}

const getSessionTitle = (chat) => {
  let sid = '';
  if (typeof chat === 'object' && chat !== null) {
    if (chat.title && !chat.title.startsWith('会话 ')) return chat.title;
    if (chat.name) return chat.name;
    // 从 messages 中获取第一条用户消息作为标题
    if (chat.messages && chat.messages.length > 0) {
      const firstUserMsg = chat.messages.find(m => m.role === 'user');
      if (firstUserMsg && firstUserMsg.message) {
        return firstUserMsg.message.substring(0, 15) + (firstUserMsg.message.length > 15 ? '...' : '');
      }
    }
    sid = chat.sessionId || '';
  } else {
    sid = String(chat);
  }

  if (sid) {
    const decodedSync = decodeSessionTitleSync(sid)
    if (decodedSync) {
      return formatSessionTitle(decodedSync)
    }
    return `会话 ${sid.substring(0, 12)}...`;
  }
  
  return '新会话';
}

const getSessionTime = (chat) => {
  if (typeof chat === 'object' && chat !== null) {
    if (chat.time) return chat.time;
    // 如果有 sessionId，尝试从中解析时间（假设 sessionId 包含时间戳或可以作为区分）
    // 或者从 messages 中取第一条消息的时间
    if (chat.messages && chat.messages.length > 0) {
      return chat.messages[0].time || '刚刚';
    }
  }
  return '刚刚'
}

const fetchChatList = async (autoLoad = false) => {
  try {
    const res = await listSessionKey()
    if (res && res.code === '0000' && res.data) {
      const activeSessionId = currentSessionId.value
      chatList.value = await Promise.all(Array.from(res.data).map(async (item) => {
        const sessionId = typeof item === 'object' && item !== null ? item.sessionId : String(item);
        let time = getCurrentTime();
        if (typeof item === 'object' && item !== null) {
          if (item.createTime) {
            const date = new Date(item.createTime);
            time = `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
          } else if (item.time) {
            time = item.time;
          }
        }
        const decodedTitle = await decodeSessionTitle(sessionId)
        return {
          sessionId: sessionId,
          time: time,
          title: formatSessionTitle(decodedTitle) || undefined
        }
      }))

      // 若当前会话尚未出现在后端列表中，保留在侧边栏
      if (activeSessionId && !chatList.value.some((item) => getSessionId(item) === activeSessionId)) {
        const storedTitle = getStoredSessionTitle(activeSessionId)
        chatList.value.unshift({
          sessionId: activeSessionId,
          time: getCurrentTime(),
          title: formatSessionTitle(storedTitle) || undefined
        })
      }

      if (autoLoad && chatList.value.length > 0 && !currentSessionId.value && messages.value.length === 0) {
        loadSession(chatList.value[0])
      }
    }
  } catch (error) {
    console.error('获取对话列表失败:', error)
  }
}

const handleDeleteSession = async (chat) => {
  const sessionId = getSessionId(chat)
  const confirmed = window.confirm('确定要删除这条对话记录吗？此操作不可恢复。')
  if (!confirmed) return

  deletingSessionId.value = sessionId
  try {
    const res = await deleteSession(sessionId, getCurrentUserId())
    if (res && res.code === '0000') {
      removeSessionTitle(sessionId)
      chatList.value = chatList.value.filter((item) => getSessionId(item) !== sessionId)
      if (currentSessionId.value === sessionId) {
        if (chatList.value.length > 0) {
          await loadSession(chatList.value[0])
        } else {
          createNewChat()
        }
      }
    } else {
      alert(res?.info || '删除对话失败')
    }
  } catch (error) {
    console.error('删除对话失败:', error)
    alert('删除对话失败，请稍后重试')
  } finally {
    deletingSessionId.value = null
  }
}

const updateChatListSessionId = (oldSessionId, newSessionId) => {
  const index = chatList.value.findIndex((item) => getSessionId(item) === oldSessionId)
  if (index >= 0) {
    chatList.value[index].sessionId = newSessionId
  }
}

const loadSession = async (chat) => {
  try {
    const sessionId = getSessionId(chat)
    const previousSessionId = currentSessionId.value
    currentSessionId.value = sessionId
    const res = await listDetail(sessionId)
    if (res && res.code === '0000' && Array.isArray(res.data)) {
      if (res.data.length > 0) {
        messages.value = res.data.map(m => {
          let role = m.role
          if (role) {
            role = role.toLowerCase()
            if (role.includes('user')) {
              role = 'user'
            } else {
              role = 'assistant'
            }
          }
          return {...m, role: role, time: m.time || getCurrentTime()}
        })
        scrollToBottom()
      } else if (previousSessionId !== sessionId) {
        messages.value = []
      }
    }
  } catch (error) {
    console.error('加载会话详情失败:', error)
  }
}

const createNewChat = () => {
  currentSessionId.value = null
  messages.value = []
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isTyping.value) return
  
  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''
  autoResize()
  
  messages.value.push({
    role: 'user',
    message: userMessage,
    time: getCurrentTime()
  })
  
  isTyping.value = true
  messages.value.push({
    role: 'assistant',
    message: '',
    time: getCurrentTime()
  })
  
  scrollToBottom()
  
  if (currentSessionId.value && currentSessionId.value.length > 256) {
    const fallbackTitle = messages.value.find((m) => m.role === 'user')?.message || userMessage
    const validSessionId = await ensureValidSessionId(currentSessionId.value, fallbackTitle)
    if (validSessionId !== currentSessionId.value) {
      updateChatListSessionId(currentSessionId.value, validSessionId)
      saveSessionTitle(validSessionId, fallbackTitle)
      currentSessionId.value = validSessionId
    }
  }

  // 新建会话时，将会话的第一次用户输入编码作为 sessionId
  let isNewSession = false;
  if (!currentSessionId.value) {
    isNewSession = true;
    const titleText = userMessage
    currentSessionId.value = await encodeSessionId(titleText)
    saveSessionTitle(currentSessionId.value, userMessage)

    // 乐观更新左侧列表，让用户能立刻看到新的会话
    chatList.value.unshift({
      sessionId: currentSessionId.value,
      time: getCurrentTime(),
      title: formatSessionTitle(userMessage) || formatSessionTitle(titleText)
    });
  }
  
  try {
    const token = getToken()
    const response = await fetch('http://localhost:8091/api/v1/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(token
          ? { Authorization: `Bearer ${token}` }
          : { 'X-Guest-Id': getGuestUserId() }),
      },
      body: JSON.stringify({
        message: userMessage,
        sessionId: currentSessionId.value,
        agentId: currentAgentId.value // Pass agentId to the backend
      })
    })
    
    if (!response.ok) {
      throw new Error('请求失败')
    }
    
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let fullMessage = ''
    let buffer = ''
    
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''
      
      for (const line of lines) {
        const trimmed = line.trim()
        if (trimmed.startsWith('data:')) {
          const jsonStr = trimmed.substring(5).trim()
          if (!jsonStr) continue
          
          try {
            const data = JSON.parse(jsonStr)
            if (data.eventType === 1001 && data.eventData !== null) {
              fullMessage += String(data.eventData)
              messages.value[messages.value.length - 1].message = fullMessage
              scrollToBottom()
            } else if (data.eventType === 1002) {
              isTyping.value = false
              if (isNewSession) {
                // 仅刷新侧边栏列表，不重新加载会话（避免覆盖当前消息）
                fetchChatList(false)
              }
            }
          } catch (e) {
            console.error('解析SSE数据失败:', e, 'line:', trimmed)
          }
        }
      }
    }

    if (isTyping.value) {
      isTyping.value = false
      if (isNewSession) {
        fetchChatList(false)
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    isTyping.value = false
  }
}

const autoResize = () => {
  nextTick(() => {
    if (textarea.value) {
      textarea.value.style.height = 'auto'
      textarea.value.style.height = Math.min(textarea.value.scrollHeight, 120) + 'px'
    }
  })
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesArea.value) {
      messagesArea.value.scrollTop = messagesArea.value.scrollHeight
    }
  })
}

const getCurrentTime = () => {
  const now = new Date()
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
}

onMounted(() => {
  fetchChatList(true)
  // Check for agentId in route query parameters
  if (route.query.agentId) {
    currentAgentId.value = parseInt(route.query.agentId);
    console.log(`Agent ID from route: ${currentAgentId.value}`);
    // Optionally, you might want to start a new chat session automatically
    // or load agent-specific information here.
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.chat-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  background-color: #f8f9fa;
  font-family: "Microsoft YaHei", "PingFang SC", -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-weight: 700;
}

.sidebar {
  width: 280px;
  background: white;
  border-right: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
}

.sidebar-header {
  margin-bottom: 24px;
  padding: 0 8px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-img {
  width: 100px;
  height: 70px;
}

.logo-text {
  font-size: 20px;
  font-weight: 800;
  color: #000000;
  letter-spacing: -0.5px;
}

.new-chat-btn {
  width: 100%;
  padding: 14px 16px;
  background: #aa8eff;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 28px;
  transition: all 0.2s;
}

.new-chat-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(99, 102, 241, 0.4);
}

.nav-menu {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 32px;
  padding: 0 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 14px;
  border-radius: 10px;
  color: #6b7280;
  text-decoration: none;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.2s;
}

.nav-item:hover {
  background: #f9fafb;
  color: #374151;
}

.nav-item.active {
  background: #eef2ff;
  color: #4f46e5;
  font-weight: 600;
}


.recent-chats {
  flex: 1;
  overflow-y: auto;
  padding: 0 4px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding: 0 8px;
}

.section-title {
  font-size: 13px;
  font-weight: 700;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.search-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s;
}

.search-btn:hover {
  background: #f3f4f6;
}

.search-icon {
  width: 16px;
  height: 16px;
  display: block;
}

.chat-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.chat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 10px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.chat-item:hover {
  background: #f9fafb;
}

.chat-item.active {
  background: #eef2ff;
}

.chat-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #9ca3af;
  flex-shrink: 0;
}

.chat-item.active .chat-dot {
  background: #4f46e5;
}

.chat-title {
  flex: 1;
  font-size: 14px;
  color: #374151;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-weight: 400;
}

.chat-item.active .chat-title {
  color: #1f2937;
  font-weight: 500;
}

.chat-item-actions {
  position: relative;
  flex-shrink: 0;
  width: 118px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.chat-time {
  font-size: 12px;
  color: #9ca3af;
  white-space: nowrap;
}

.delete-chat-btn {
  display: none;
  width: 24px;
  height: 24px;
  border: none;
  border-radius: 6px;
  background: transparent;
  color: #9ca3af;
  font-size: 18px;
  line-height: 1;
  cursor: pointer;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.delete-chat-btn:hover:not(:disabled) {
  background: #fee2e2;
  color: #dc2626;
}

.delete-chat-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.chat-item:hover .chat-time {
  display: none;
}

.chat-item:hover .delete-chat-btn {
  display: flex;
}

.sidebar-footer {
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.pro-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: 12px;
  background: #f9fafb;
}

.pro-avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 21px;
  flex-shrink: 0;
  overflow: hidden;
}

.pro-avatar img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.pro-info {
  flex: 1;
}

.pro-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.pro-desc {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 2px;
}

.upgrade-btn {
  padding: 6px 16px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.2s;
}

.upgrade-btn:hover {
  transform: scale(1.05);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 6px;
}

.user-avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 21px;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

.settings-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: #1f2937;
  cursor: pointer;
  padding: 6px;
  border-radius: 8px;
  transition: all 0.2s;
}

.settings-btn:hover {
  background: #f3f4f6;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid #e5e7eb;
}

.chat-title-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.ai-avatar img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.ai-name {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 8px 12px;
  background: #f3f4f6;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #e5e7eb;
}

.messages-area {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.message {
  display: flex;
  gap: 16px;
  max-width: 85%;
}

/* 用户消息 - 右侧 */
.message.user-message {
  align-self: flex-end;
  flex-direction: row-reverse;
}

/* AI回复 - 左侧 */
.message.assistant-message {
  align-self: flex-start;
}

.message-avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  overflow: hidden;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message.user-message .message-avatar {
  background: #f3f4f6;
  color: #4f46e5;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-width: 100%;
}

.message.user-message .message-content {
  align-items: flex-end;
}

.message.assistant-message .message-content {
  align-items: flex-start;
}

.message-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 4px;
}

.message.user-message .message-header {
  flex-direction: row-reverse;
}

.sender-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.message-time {
  font-size: 12px;
  color: #9ca3af;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  line-height: 1.6;
  font-size: 15px;
}

/* 用户消息气泡样式 */
.message.user-message .message-bubble {
  background: #a78bfa;
  color: white;
  border-top-right-radius: 4px;
}

/* AI回复气泡样式 */
.message.assistant-message .message-bubble {
  background: white;
  color: #374151;
  border-top-left-radius: 4px;
  border: 1px solid #f3f4f6;
}

.message-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.message-text.typing::after {
  content: '▋';
  display: inline-block;
  animation: blink 1s step-end infinite;
  margin-left: 4px;
  color: #6366f1;
  vertical-align: baseline;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.typing-indicator {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 24px;
  padding: 0 4px;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #6366f1;
  animation: typing 1.4s infinite;
  opacity: 0.4;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-4px);
    opacity: 1;
  }
}

.input-area {
  padding: 16px 24px 24px;
  border-top: 1px solid #e5e7eb;
}

.input-wrapper {
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: all 0.2s;
}

.input-wrapper:focus-within {
  border-color: #6366f1;
  background: white;
}

textarea {
  width: 100%;
  border: none;
  background: transparent;
  font-size: 15px;
  color: #1f2937;
  resize: none;
  outline: none;
  font-family: inherit;
  line-height: 1.5;
  max-height: 120px;
}

textarea::placeholder {
  color: #9ca3af;
}

.input-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.left-actions {
  display: flex;
  flex-wrap: wrap; /* Allow items to wrap to the next line if needed */
  gap: 8px; /* Spacing between buttons */
}

.action-item {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4px 10px; /* Adjusted padding for pill shape */
  background: #fff; /* White background */
  border: 1px solid #e5e7eb; /* Light grey border */
  border-radius: 20px; /* More rounded for pill shape */
  cursor: pointer;
  transition: all 0.2s;
  color: #374151; /* Darker text color */
  font-size: 12px; /* Slightly smaller font size */
  font-weight: 500;
}

.action-item:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  color: #1f2937;
}

.action-img {
  width: 14px;
  height: 14px;
  margin-right: 5px;
  object-fit: contain;
}

.send-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.disclaimer {
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
  margin-top: 12px;
}
</style>
