<template>
  <div class="chat-container">
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <img src="../assets/icon1.png" alt="Logo" class="logo-img" />
          <span class="logo-text">Mindora</span>
        </div>
      </div>
      <button class="new-chat-btn">
        <span class="plus-icon">+</span>
        <span>新建对话</span>
      </button>
      <nav class="nav-menu">
        <router-link to="/chat" class="nav-item">
          <span>对话</span>
        </router-link>
        <router-link to="/agent" class="nav-item active">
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
          <div v-for="(chat, index) in chatList" :key="index" 
               class="chat-item" 
               :class="{ active: currentSessionId === getSessionId(chat) }"
               @click="loadSession(chat)">
            <span class="chat-dot"></span>
            <span class="chat-title">{{ getSessionTitle(chat) }}</span>
            <span class="chat-time">{{ getSessionTime(chat) }}</span>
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
      <div class="agent-header">
        <div class="agent-header-title">
          智能体
          <p class="agent-header-subtitle">创建并管理你的专属智能体</p>
        </div>
        <button class="create-agent-btn" @click="openCreateModal">
          <span class="plus-icon">+</span>
          创建智能体
        </button>
      </div>
      <div class="agent-list-grid">
        <div class="agent-card create-new-agent-card" @click="openCreateModal">
          <div class="create-icon">+</div>
          <p>创建智能体</p>
          <span>从空白开始创建属于你的智能体</span>
        </div>
        <div v-for="agent in agentList" :key="agent.agentId" 
             :class="['agent-card', { 'active-agent': selectedAgentId === agent.agentId }]"
             @click="selectAgent(agent)">
          <div class="agent-icon" :style="{ backgroundColor: getAgentColor(agent.agentId) }">{{ getAgentAvatar(agent) }}</div>
          <h3>{{ agent.agentName }}</h3>
          <p>{{ agent.agentDesc }}</p>
          <div class="agent-card-actions">
            <button class="ellipsis-btn" @click.stop="showDetail(agent)">...</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Create Agent Modal -->
    <div v-if="showCreateAgentModal" class="modal-overlay" @click.self="closeCreateModal">
      <div class="create-modal-content">
        <div class="create-modal-header">
          <div>
            <h2>创建智能体</h2>
            <p class="create-modal-subtitle">填写智能体信息，创建你的专属智能体</p>
          </div>
          <button class="close-button" @click="closeCreateModal">×</button>
        </div>
        <div class="create-modal-body">
          <div v-if="createSuccess" class="create-success-tip">
            <span class="success-icon">✓</span>
            智能体创建成功
          </div>
          <div class="form-group">
            <label>选择头像</label>
            <div class="avatar-list">
              <button
                v-for="(avatar, index) in avatarOptions"
                :key="index"
                type="button"
                :class="['avatar-item', { active: selectedAvatar === index }]"
                @click="selectedAvatar = index"
              >
                {{ avatar }}
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>名称</label>
            <div class="input-with-counter">
              <input
                v-model="agentForm.agentName"
                type="text"
                maxlength="50"
                placeholder="请输入智能体名称 (如: My Assistant)"
              />
              <span class="char-counter">{{ agentForm.agentName.length }}/50</span>
            </div>
          </div>
          <div class="form-group">
            <label>URL</label>
            <input
              v-model="agentForm.agentUrl"
              type="text"
              placeholder="请输入 API 服务地址 (如: https://api.example.com)"
            />
          </div>
          <div class="form-group">
            <label>API-Key</label>
            <div class="input-with-icon">
              <input
                v-model="agentForm.agentApiKey"
                :type="showApiKey ? 'text' : 'password'"
                placeholder="请输入 API Key"
              />
              <button type="button" class="toggle-key-btn" @click="showApiKey = !showApiKey">
                {{ showApiKey ? '🙈' : '👁' }}
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>Model</label>
            <input
              v-model="agentForm.agentModel"
              type="text"
              placeholder="请输入模型名称 (如: gpt-4o)"
            />
          </div>
          <div class="form-group">
            <label>描述</label>
            <div class="input-with-counter">
              <textarea
                v-model="agentForm.agentDesc"
                maxlength="200"
                rows="3"
                placeholder="请输入智能体的描述 (可选)"
              ></textarea>
              <span class="char-counter textarea-counter">{{ agentForm.agentDesc.length }}/200</span>
            </div>
          </div>
        </div>
        <div class="create-modal-footer">
          <button type="button" class="cancel-btn" @click="closeCreateModal">取消</button>
          <button type="button" class="submit-btn" :disabled="creating" @click="submitCreateAgent">
            {{ creating ? '创建中...' : '创建' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Agent Detail Modal -->
    <div v-if="showAgentDetailModal" class="modal-overlay" @click.self="hideDetail">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ selectedAgent.agentName }}</h2>
          <button class="close-button" @click="hideDetail">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-avatar">{{ getAgentAvatar(selectedAgent) }}</div>
          <p><strong>描述:</strong> {{ selectedAgent.agentDesc || '暂无描述' }}</p>
          <p><strong>URL:</strong> <code>{{ selectedAgent.agentUrl }}</code></p>
          <p><strong>API Key:</strong> <code>{{ selectedAgent.agentApiKey }}</code></p>
          <p><strong>模型:</strong> <code>{{ selectedAgent.agentModel }}</code></p>
        </div>
        <div class="modal-footer">
          <button type="button" class="delete-btn" :disabled="deleting" @click="handleDeleteAgent">
            {{ deleting ? '删除中...' : '删除智能体' }}
          </button>
          <button type="button" class="close-detail-btn" @click="hideDetail">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { getGuestUserId, getToken, getUserInfo } from '../utils/auth'
import { decodeSessionTitle, decodeSessionTitleSync, formatSessionTitle, getStoredSessionTitle } from '../utils/sessionId'
import { addAgent, deleteAgent, listAgents, listSessionKey, listDetail } from '../api/session'
import sousuoIcon from '../assets/sousuo.png' // Added sousuoIcon import
import { useRouter } from 'vue-router' // Import useRouter
import LogoutModal from './LogoutModal.vue'

const router = useRouter() // Initialize router
const showLogoutModal = ref(false)

const agentList = ref([])
const chatList = ref([])
const currentSessionId = ref(null)
const showAgentDetailModal = ref(false)
const showCreateAgentModal = ref(false)
const showApiKey = ref(false)
const creating = ref(false)
const deleting = ref(false)
const createSuccess = ref(false)
const selectedAvatar = ref(0)
const selectedAgent = ref({})
const selectedAgentId = ref(null)
const currentUserName = computed(() => getUserInfo()?.userName || '游客用户')

const avatarOptions = ['🤖', '🦾', '🦉', '🦊', '👨‍🚀', '💎']
const AVATAR_STORAGE_KEY = 'agent_avatar_map'

const getAvatarMap = () => {
  try {
    return JSON.parse(localStorage.getItem(AVATAR_STORAGE_KEY) || '{}')
  } catch {
    return {}
  }
}

const saveAgentAvatar = (agentId, avatarIndex) => {
  if (agentId == null) return
  const map = getAvatarMap()
  map[agentId] = avatarIndex
  localStorage.setItem(AVATAR_STORAGE_KEY, JSON.stringify(map))
}

const removeAgentAvatar = (agentId) => {
  if (agentId == null) return
  const map = getAvatarMap()
  delete map[agentId]
  localStorage.setItem(AVATAR_STORAGE_KEY, JSON.stringify(map))
}

const getAgentAvatar = (agent) => {
  const index = getAvatarMap()[agent.agentId]
  if (index !== undefined && avatarOptions[index]) {
    return avatarOptions[index]
  }
  return agent.agentName?.charAt(0)?.toUpperCase() || '?'
}

const createEmptyAgentForm = () => ({
  agentName: '',
  agentUrl: '',
  agentApiKey: '',
  agentModel: '',
  agentDesc: ''
})

const agentForm = ref(createEmptyAgentForm())

const getCurrentUserId = () => {
  const userInfo = getUserInfo()
  return userInfo?.userPhone || getGuestUserId()
}

const closeCreateModal = () => {
  showCreateAgentModal.value = false
  agentForm.value = createEmptyAgentForm()
  selectedAvatar.value = 0
  showApiKey.value = false
  createSuccess.value = false
}

const openCreateModal = () => {
  createSuccess.value = false
  showCreateAgentModal.value = true
}

const submitCreateAgent = async () => {
  if (!agentForm.value.agentName.trim()) {
    alert('请输入智能体名称')
    return
  }
  if (!agentForm.value.agentUrl.trim()) {
    alert('请输入 API 服务地址')
    return
  }
  if (!agentForm.value.agentApiKey.trim()) {
    alert('请输入 API Key')
    return
  }
  if (!agentForm.value.agentModel.trim()) {
    alert('请输入模型名称')
    return
  }

  creating.value = true
  try {
    const res = await addAgent({
      userId: getCurrentUserId(),
      agentName: agentForm.value.agentName.trim(),
      agentUrl: agentForm.value.agentUrl.trim(),
      agentApiKey: agentForm.value.agentApiKey.trim(),
      agentModel: agentForm.value.agentModel.trim(),
      agentDesc: agentForm.value.agentDesc.trim()
    })
    if (res && res.code === '0000') {
      createSuccess.value = true
      const createdName = agentForm.value.agentName.trim()
      await fetchAgentList()
      const newAgent = agentList.value.find((a) => a.agentName === createdName)
      if (newAgent?.agentId != null) {
        saveAgentAvatar(newAgent.agentId, selectedAvatar.value)
      }
      setTimeout(() => {
        closeCreateModal()
      }, 1500)
    } else {
      alert(res?.info || '创建智能体失败')
    }
  } catch (error) {
    console.error('创建智能体失败:', error)
    alert('创建智能体失败，请稍后重试')
  } finally {
    creating.value = false
  }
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
    const storedTitle = getStoredSessionTitle(sid)
    if (storedTitle) {
      return formatSessionTitle(storedTitle)
    }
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

const getCurrentTime = () => {
  const now = new Date()
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
}

const fetchAgentList = async () => {
  try {
    const userInfo = getUserInfo();
    const userId = userInfo?.userPhone || getGuestUserId(); // 使用 userPhone 作为 userId
    const res = await listAgents(userId);
    if (res && res.code === '0000' && res.data) {
      agentList.value = res.data
    }
  } catch (error) {
    console.error('获取智能体列表失败:', error)
  }
}

const fetchChatList = async () => {
  try {
    const res = await listSessionKey()
    if (res && res.code === '0000' && res.data) {
      chatList.value = await Promise.all(Array.from(res.data).map(async (item) => {
        const sessionId = typeof item === 'object' && item !== null ? item.sessionId : String(item);
        // 如果后端返回了时间，就使用后端的 time，否则在前端生成一个初始时间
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
      // In AgentList, we don't need to load a session automatically
      // if (chatList.value.length > 0) {
      //   loadSession(chatList.value[0])
      // }
    }
  } catch (error) {
    console.error('获取对话列表失败:', error)
  }
}

// loadSession is not directly used in AgentList, but fetchChatList might implicitly rely on its presence for consistency or future use.
// For now, it's included but not actively called from fetchChatList in this component.
const loadSession = async (chat) => {
  const sessionId = getSessionId(chat);
  console.log('Loading session:', sessionId); 
  // You might want to implement router.push('/chat?sessionId=' + sessionId) here
}

const showDetail = (agent) => {
  selectedAgent.value = agent;
  showAgentDetailModal.value = true;
}

const hideDetail = () => {
  showAgentDetailModal.value = false;
  selectedAgent.value = {}; // Clear selected agent data
}

const handleDeleteAgent = async () => {
  const agentId = selectedAgent.value?.agentId
  if (agentId == null) return

  const confirmed = window.confirm(`确定要删除智能体「${selectedAgent.value.agentName}」吗？此操作不可恢复。`)
  if (!confirmed) return

  deleting.value = true
  try {
    const res = await deleteAgent(agentId)
    if (res && res.code === '0000') {
      removeAgentAvatar(agentId)
      if (selectedAgentId.value === agentId) {
        selectedAgentId.value = null
      }
      hideDetail()
      await fetchAgentList()
    } else {
      alert(res?.info || '删除智能体失败')
    }
  } catch (error) {
    console.error('删除智能体失败:', error)
    alert('删除智能体失败，请稍后重试')
  } finally {
    deleting.value = false
  }
}

const selectAgent = (agent) => {
  selectedAgentId.value = agent.agentId; // Set active state
  // Navigate to chat page with agentId as a query parameter
  router.push({ path: '/chat', query: { agentId: agent.agentId } });
}

const colors = ['#eef2ff', '#ffeef2', '#f2ffee', '#ffeeee', '#eefbff', '#fbeeff']; // 定义颜色数组

const getAgentColor = (agentId) => {
  if (typeof agentId === 'number' && !isNaN(agentId)) {
    return colors[agentId % colors.length];
  }
  return colors[0]; // 默认颜色
}

onMounted(() => {
  fetchAgentList()
  fetchChatList() // Fetch chat list on mount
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
  
  .chat-time {
    font-size: 12px;
    color: #9ca3af;
    flex-shrink: 0;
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
  padding: 24px;
}

.agent-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.agent-header-title {
  font-size: 24px;
  font-weight: 800;
  color: #1f2937;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.agent-header-subtitle {
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
}

.create-agent-btn {
  padding: 10px 18px;
  background: #aa8eff;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
}

.create-agent-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(99, 102, 241, 0.4);
}

.agent-list-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

/* Agent Card Styles */
  .agent-card {
    background: #f9fafb;
    border: 1px solid #e5e7eb;
    border-radius: 16px;
    padding: 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 12px;
    cursor: pointer;
    transition: all 0.2s;
    position: relative; /* Add this line */
  }

  .agent-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    transform: translateY(-2px);
  }

  .agent-card.active-agent {
    border-color: #aa8eff; /* Highlight color */
    box-shadow: 0 0 0 3px rgba(170, 142, 255, 0.5); /* Highlight effect */
  }

  .agent-icon {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    background: #eef2ff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32px;
    color: #4f46e5;
  }

.agent-card h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
}

.agent-card p {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}

.create-new-agent-card {
  background: white;
  border: 2px dashed #d1d5db;
  color: #6b7280;
}

.create-new-agent-card .create-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: #eef2ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: #4f46e5;
  margin-bottom: 10px;
}

.create-new-agent-card p {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.create-new-agent-card span {
    font-size: 13px;
    color: #9ca3af;
  }

  /* Agent Card Actions */
  .agent-card-actions {
    position: absolute;
    bottom: 15px;
    right: 15px;
  }

  .ellipsis-btn {
    background: none;
    border: none;
    font-size: 20px;
    color: #6b7280;
    cursor: pointer;
    padding: 5px;
    border-radius: 50%;
  }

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

  .modal-content {
    background-color: white;
    padding: 30px;
    border-radius: 16px;
    width: 90%;
    max-width: 500px;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
    position: relative;
  }

  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }

  .modal-header h2 {
    font-size: 24px;
    font-weight: 700;
    color: #1f2937;
  }

  .close-button {
    background: none;
    border: none;
    font-size: 28px;
    cursor: pointer;
    color: #9ca3af;
  }

  .close-button:hover {
    color: #6b7280;
  }

  .modal-body p {
    margin-bottom: 10px;
    font-size: 15px;
    color: #374151;
    word-break: break-all;
  }

  .modal-body strong {
    color: #1f2937;
  }

  .modal-body code {
    background-color: #f3f4f6;
    padding: 2px 6px;
    border-radius: 4px;
    font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, Courier, monospace;
    font-size: 14px;
    color: #e83e8c;
  }

  .detail-avatar {
    width: 64px;
    height: 64px;
    border-radius: 50%;
    background: #eef2ff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32px;
    margin: 0 auto 20px;
  }

  .modal-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 24px;
    padding-top: 20px;
    border-top: 1px solid #f3f4f6;
  }

  .delete-btn {
    padding: 10px 20px;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    background: #fef2f2;
    border: 1px solid #fecaca;
    color: #dc2626;
    transition: all 0.2s;
  }

  .delete-btn:hover:not(:disabled) {
    background: #fee2e2;
  }

  .delete-btn:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }

  .close-detail-btn {
    padding: 10px 24px;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    background: white;
    border: 1px solid #e5e7eb;
    color: #374151;
    transition: all 0.2s;
  }

  .close-detail-btn:hover {
    background: #f9fafb;
  }

  .create-modal-content {
    background-color: white;
    padding: 32px;
    border-radius: 20px;
    width: 92%;
    max-width: 620px;
    max-height: 90vh;
    overflow-y: auto;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  }

  .create-modal-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24px;
  }

  .create-modal-header h2 {
    font-size: 28px;
    font-weight: 800;
    color: #1f2937;
    margin-bottom: 6px;
  }

  .create-modal-subtitle {
    font-size: 14px;
    font-weight: 500;
    color: #6b7280;
  }

  .create-modal-body {
    display: flex;
    flex-direction: column;
    gap: 18px;
  }

  .create-success-tip {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 16px;
    border-radius: 10px;
    background: #ecfdf5;
    border: 1px solid #a7f3d0;
    color: #047857;
    font-size: 14px;
    font-weight: 600;
  }

  .success-icon {
    width: 22px;
    height: 22px;
    border-radius: 50%;
    background: #10b981;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 13px;
    flex-shrink: 0;
  }

  .form-group {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .form-group label {
    font-size: 14px;
    font-weight: 700;
    color: #374151;
  }

  .form-group input,
  .form-group select,
  .form-group textarea {
    width: 100%;
    padding: 12px 14px;
    border: 1px solid #e5e7eb;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 500;
    color: #1f2937;
    background: #fff;
    outline: none;
    transition: border-color 0.2s, box-shadow 0.2s;
  }

  .form-group input:focus,
  .form-group select:focus,
  .form-group textarea:focus {
    border-color: #aa8eff;
    box-shadow: 0 0 0 3px rgba(170, 142, 255, 0.15);
  }

  .form-group textarea {
    resize: vertical;
    min-height: 90px;
  }

  .input-with-counter {
    position: relative;
  }

  .input-with-counter input,
  .input-with-counter textarea {
    padding-right: 56px;
  }

  .char-counter {
    position: absolute;
    right: 12px;
    bottom: 12px;
    font-size: 12px;
    color: #9ca3af;
    font-weight: 500;
  }

  .textarea-counter {
    bottom: 10px;
  }

  .input-with-icon {
    position: relative;
  }

  .input-with-icon input {
    padding-right: 44px;
  }

  .toggle-key-btn {
    position: absolute;
    right: 10px;
    top: 50%;
    transform: translateY(-50%);
    background: none;
    border: none;
    cursor: pointer;
    font-size: 16px;
    padding: 4px;
  }

  .avatar-list {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }

  .avatar-item {
    width: 52px;
    height: 52px;
    border-radius: 50%;
    border: 2px solid #e5e7eb;
    background: #f9fafb;
    font-size: 24px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s;
  }

  .avatar-item.active {
    border-color: #aa8eff;
    background: #f5f0ff;
    box-shadow: 0 0 0 3px rgba(170, 142, 255, 0.2);
  }

  .create-modal-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 28px;
    padding-top: 20px;
    border-top: 1px solid #f3f4f6;
  }

  .cancel-btn,
  .submit-btn {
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

  .submit-btn {
    background: #aa8eff;
    border: none;
    color: white;
  }

  .submit-btn:hover:not(:disabled) {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(170, 142, 255, 0.4);
  }

  .submit-btn:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }
</style>
