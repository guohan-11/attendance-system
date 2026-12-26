<template>
  <el-header>
    <span style="font-size:24px;">📋 业务员考勤系统</span>
    <!-- ✅ 添加 v-if 判断，防止 user 为 undefined 时报错 -->
    <span style="margin-left:20px;font-size:16px;" v-if="user && user.username">
      欢迎，{{ user.username }}
    </span>
    <span style="margin-left:20px;font-size:16px;" v-else>
      欢迎，游客
    </span>
    <el-button link style="color:white;margin-left:auto;" @click="handleLogout">退出</el-button>
  </el-header>
</template>

<script setup>
import { inject } from 'vue'

const user = inject('user')
const logout = inject('logout')

const handleLogout = () => {
  if (logout) logout()
}
</script>