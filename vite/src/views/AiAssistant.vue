<template>
  <div class="ai-assistant">
    <h3>🤖 考勤 AI 助手</h3>
    <div class="chat-box" ref="chatBoxRef">
      <div
          v-for="(msg, idx) in messages"
          :key="idx"
          class="message"
          :class="msg.role === 'user' ? 'user' : 'assistant'"
      >
        <span class="role">{{ msg.role === 'user' ? '👤 我' : '🤖 AI' }}</span>
        <span class="content">{{ msg.content }}</span>
      </div>
    </div>
    <div class="input-area">
      <el-input
          v-model="question"
          placeholder="输入你的问题，例如：请假流程是什么？"
          @keyup.enter="sendQuestion"
          :disabled="isLoading"
      />
      <el-button
          type="primary"
          @click="sendQuestion"
          :loading="isLoading"
      >
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { askAi } from '../api'

const question = ref('')
const isLoading = ref(false)
const messages = ref([
  { role: 'assistant', content: '你好！我是考勤 AI 助手，有什么可以帮助你的吗？' }
])
const chatBoxRef = ref(null)

// 发送问题
const sendQuestion = async () => {
  const q = question.value.trim()
  if (!q) return

  // 添加用户消息
  messages.value.push({ role: 'user', content: q })
  question.value = ''
  isLoading.value = true

  try {
    const res = await askAi(q)
    // 后端返回格式：{ code: 200, msg: "success", data: "AI回复内容" }
    const reply = res.data || '抱歉，我暂时无法回答这个问题。'
    messages.value.push({ role: 'assistant', content: reply })
  } catch (error) {
    messages.value.push({ role: 'assistant', content: '哎呀，出错了，请稍后再试。' })
  } finally {
    isLoading.value = false
    // 滚动到最新消息
    await nextTick()
    if (chatBoxRef.value) {
      chatBoxRef.value.scrollTop = chatBoxRef.value.scrollHeight
    }
  }
}

// 初始滚动到底部
onMounted(() => {
  if (chatBoxRef.value) {
    chatBoxRef.value.scrollTop = chatBoxRef.value.scrollHeight
  }
})
</script>

<style scoped>
.ai-assistant {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  height: 80vh;
  display: flex;
  flex-direction: column;
}

.chat-box {
  flex: 1;
  overflow-y: auto;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  background-color: #fafafa;
}

.message {
  margin-bottom: 12px;
  display: flex;
  flex-direction: column;
}
.message.user {
  align-items: flex-end;
}
.message.assistant {
  align-items: flex-start;
}

.role {
  font-weight: bold;
  font-size: 14px;
  color: #409eff;
  margin-bottom: 4px;
}
.message.user .role {
  color: #67c23a;
}

.content {
  background-color: white;
  padding: 8px 14px;
  border-radius: 16px;
  max-width: 75%;
  word-break: break-word;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}
.message.user .content {
  background-color: #409eff;
  color: white;
}
.message.assistant .content {
  background-color: #f0f0f0;
  color: #333;
}

.input-area {
  display: flex;
  gap: 12px;
}
.input-area .el-input {
  flex: 1;
}
</style>