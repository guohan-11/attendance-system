<template>
  <el-form label-width="80px" style="max-width:400px;margin:100px auto;">
    <h2 style="text-align:center;">业务员考勤系统 - 登录</h2>
    <el-form-item label="用户名">
      <el-input v-model="loginForm.username" />
    </el-form-item>
    <el-form-item label="密码">
      <el-input v-model="loginForm.password" type="password" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="doLogin">登录</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loginForm = reactive({ username: '', password: '' })

const doLogin = async () => {
  try {
    const res = await api.post('/auth/login', loginForm)
    if (res.code === 200) {
      localStorage.setItem('user', JSON.stringify(res.data))
      ElMessage.success('登录成功')
      router.push('/clock')
    } else {
      ElMessage.error(res.msg)
    }
  } catch (err) {
    ElMessage.error('登录失败')
  }
}
</script>
