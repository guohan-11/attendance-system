<template>
  <el-container direction="vertical">
    <Header v-if="isLoggedIn" />
    <el-container>
      <Sidebar v-if="isLoggedIn" />
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 登录对话框（全局） -->
  <el-dialog
      v-model="loginVisible"
      title="登录"
      :close-on-click-modal="false"
      width="400px"
  >
    <el-form :model="loginForm">
      <el-form-item label="用户名">
        <el-input v-model="loginForm.username" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="loginForm.password" type="password" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="doLogin">登录</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, provide, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Header from './components/Header.vue'
import Sidebar from './components/Sidebar.vue'
import api from './api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loginVisible = ref(true)
const loginForm = ref({ username: '', password: '' })
const user = ref(null)

const isLoggedIn = computed(() => !!user.value)

// ✅ 使用 provide 代替 defineExpose
provide('user', user)
provide('logout', () => {
  user.value = null
  localStorage.removeItem('user')
  loginVisible.value = true
  router.push('/')
})

// 检查本地存储的登录状态
onMounted(() => {
  const stored = localStorage.getItem('user')
  if (stored) {
    try {
      user.value = JSON.parse(stored)
      loginVisible.value = false
      router.push('/clock')
    } catch (e) {
      localStorage.removeItem('user')
    }
  }
})

const doLogin = async () => {
  try {
    const res = await api.post('/auth/login', loginForm.value)
    if (res.code === 200) {
      user.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
      loginVisible.value = false
      ElMessage.success('登录成功')
      router.push('/clock')
    } else {
      ElMessage.error(res.msg)
    }
  } catch (err) {
    ElMessage.error('登录请求失败')
  }
}
</script>

<style>
body { margin: 0; }
.el-header { background-color: #409EFF; color: white; display: flex; align-items: center; }
.el-aside { background-color: #f5f7fa; }
</style>
