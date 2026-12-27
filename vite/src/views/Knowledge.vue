<template>
  <div class="knowledge-container">
    <h2>📚 文档知识库</h2>

    <!-- ====== 上传区域 ====== -->
    <el-card class="upload-card">
      <template #header>
        <span>📤 上传文档</span>
      </template>
      <el-upload
          ref="uploadRef"
          class="upload-demo"
          drag
          :action="uploadUrl"
          :headers="uploadHeaders"
          :data="uploadData"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :before-upload="beforeUpload"
          accept=".pdf,.docx,.txt,.md,.xlsx,.pptx"
          multiple
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 PDF、DOCX、TXT、MD、XLSX、PPTX 格式，单个文件不超过 10MB。<br />
            上传后文档会按约 500 字分块；提问时先用关键词检索最相关的片段，再交给大模型回答。
          </div>
        </template>
      </el-upload>
      <div v-if="uploadResult" class="upload-result">
        <el-alert :title="uploadResult" :type="uploadResultType" show-icon />
      </div>
    </el-card>

    <!-- ====== 问答区域 ====== -->
    <el-card class="qa-card">
      <template #header>
        <span>💬 文档问答</span>
      </template>
      <div class="qa-input">
        <el-input
            v-model="question"
            placeholder="输入你的问题，例如：这个文档讲了什么？"
            clearable
            @keyup.enter="askQuestion"
            :disabled="isAsking"
        />
        <el-button
            type="primary"
            @click="askQuestion"
            :loading="isAsking"
            style="margin-left: 12px;"
        >
          提问
        </el-button>
      </div>
      <div v-if="answer" class="qa-answer">
        <el-alert :title="answer" type="success" show-icon :closable="false" />
      </div>
      <div v-if="qaError" class="qa-error">
        <el-alert :title="qaError" type="error" show-icon :closable="false" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '../api'

// ========== 上传相关 ==========
const uploadRef = ref(null)
const uploadResult = ref('')
const uploadResultType = ref('success')

// 上传地址（直接使用后端接口）
const uploadUrl = computed(() => '/api/knowledge/upload')

// 上传请求头（无需额外认证）
const uploadHeaders = computed(() => ({
  // 'Authorization': 'Bearer ' + localStorage.getItem('token')
}))

// 上传附加数据
const uploadData = computed(() => ({
  userId: 1 // 可根据实际登录用户动态获取
}))

// 上传前校验
const beforeUpload = (file) => {
  const maxSize = 10 * 1024 * 1024 // 10MB
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  const allowedTypes = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'text/plain', 'text/markdown']
  if (!allowedTypes.includes(file.type)) {
    // 如果 type 不准确，根据扩展名兜底
    const ext = file.name.split('.').pop().toLowerCase()
    const validExts = ['pdf', 'docx', 'txt', 'md', 'xlsx', 'pptx']
    if (!validExts.includes(ext)) {
      ElMessage.error('不支持的文件格式')
      return false
    }
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response, file) => {
  console.log('上传成功:', response, file)
  if (response.code === 200) {
    uploadResult.value = response.data || '上传成功！'
    uploadResultType.value = 'success'
    ElMessage.success('文件上传成功')
  } else {
    uploadResult.value = response.msg || '上传失败'
    uploadResultType.value = 'error'
    ElMessage.error(uploadResult.value)
  }
  // 清空上传列表（可选）
  uploadRef.value?.clearFiles()
}

// 上传失败
const handleUploadError = (error) => {
  console.error('上传失败:', error)
  uploadResult.value = '上传请求失败，请检查网络或后端服务'
  uploadResultType.value = 'error'
  ElMessage.error(uploadResult.value)
}

// ========== 问答相关 ==========
const question = ref('')
const isAsking = ref(false)
const answer = ref('')
const qaError = ref('')

const askQuestion = async () => {
  const q = question.value.trim()
  if (!q) {
    ElMessage.warning('请输入问题')
    return
  }
  answer.value = ''
  qaError.value = ''
  isAsking.value = true

  try {
    const res = await api.get('/knowledge/ask', {
      params: { question: q }
    })
    if (res.code === 200) {
      answer.value = res.data
    } else {
      qaError.value = res.msg || '问答失败'
    }
  } catch (err) {
    console.error('问答请求失败:', err)
    qaError.value = '请求失败，请检查网络或后端服务'
  } finally {
    isAsking.value = false
  }
}
</script>

<style scoped>
.knowledge-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.upload-card,
.qa-card {
  margin-bottom: 24px;
}

.upload-demo {
  padding: 20px 0;
}

.upload-result {
  margin-top: 16px;
}

.qa-input {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.qa-input .el-input {
  flex: 1;
}

.qa-answer,
.qa-error {
  margin-top: 12px;
}
</style>