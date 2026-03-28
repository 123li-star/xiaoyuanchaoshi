<template>
  <div class="chatbot-container">
    <el-card class="chat-card">
      <template #header>
        <div class="card-header">
          <el-icon class="robot-icon"><ChatDotRound /></el-icon>
          <span>智能助手</span>
        </div>
      </template>
      
      <div class="chat-messages" ref="messagesRef">
        <div 
          v-for="(msg, index) in messages" 
          :key="index" 
          :class="['message', msg.role]"
        >
          <div v-if="msg.role === 'user'" class="message-content user-message">
            <div class="avatar user-avatar">
              <el-icon><User /></el-icon>
            </div>
            <div class="text">{{ msg.content }}</div>
          </div>
          <div v-else class="message-content ai-message">
            <div class="avatar ai-avatar">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="text" v-html="msg.content"></div>
          </div>
        </div>
        <div v-if="loading" class="message-content ai-message">
          <div class="avatar ai-avatar">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="text typing">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
      
      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="输入您的问题..."
          @keydown.enter.prevent="handleSend"
        />
        <el-button 
          type="primary" 
          @click="handleSend"
          :loading="loading"
          class="send-btn"
        >
          发送
        </el-button>
      </div>
      
      <div class="quick-questions">
        <span class="label">快捷问题：</span>
        <el-tag 
          v-for="(q, i) in quickQuestions" 
          :key="i"
          class="question-tag"
          @click="handleQuickQuestion(q)"
        >
          {{ q }}
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { ChatDotRound, User } from '@element-plus/icons-vue'

const messagesRef = ref(null)
const messages = ref([
  {
    role: 'ai',
    content: '您好！我是校园超市的智能助手，有什么可以帮助您的吗？'
  }
])
const inputMessage = ref('')
const loading = ref(false)

const quickQuestions = [
  '今天销售额多少？',
  '哪些商品销量最好？',
  '如何管理库存？',
  '会员有什么优惠？'
]

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

const handleSend = async () => {
  const content = inputMessage.value.trim()
  if (!content) {
    ElMessage.warning('请输入您的问题')
    return
  }
  
  messages.value.push({
    role: 'user',
    content: content
  })
  inputMessage.value = ''
  scrollToBottom()
  
  loading.value = true
  
  try {
    const res = await request.post('/ai/chat', { 
      prompt: content 
    })
    
    if (res.data) {
      messages.value.push({
        role: 'ai',
        content: res.data.replace(/\n/g, '<br>')
      })
    } else {
      messages.value.push({
        role: 'ai',
        content: '抱歉，我遇到了一些问题，请稍后再试。'
      })
    }
  } catch (error) {
    console.error('Error:', error)
    messages.value.push({
      role: 'ai',
      content: '抱歉，网络连接出现问题，请稍后再试。'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const handleQuickQuestion = (question) => {
  inputMessage.value = question
  handleSend()
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped>
.chatbot-container {
  height: 100%;
}

.chat-card {
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  font-size: 16px;
}

.robot-icon {
  color: #409eff;
  font-size: 20px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
}

.message {
  margin-bottom: 20px;
}

.message-content {
  display: flex;
  gap: 12px;
}

.user-message {
  flex-direction: row-reverse;
}

.ai-message {
  flex-direction: row;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-avatar {
  background-color: #409eff;
  color: white;
}

.ai-avatar {
  background-color: #67c23a;
  color: white;
}

.text {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  word-wrap: break-word;
}

.user-message .text {
  background-color: #409eff;
  color: white;
  border-top-right-radius: 4px;
}

.ai-message .text {
  background-color: white;
  color: #303133;
  border-top-left-radius: 4px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.typing {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}

.typing span {
  width: 8px;
  height: 8px;
  background-color: #909399;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.chat-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.send-btn {
  height: 74px;
  min-width: 80px;
}

.quick-questions {
  margin-top: 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.label {
  color: #909399;
  font-size: 14px;
}

.question-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.question-tag:hover {
  background-color: #409eff;
  color: white;
}
</style>
