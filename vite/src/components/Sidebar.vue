<template>
  <el-aside width="200px">
    <el-menu default-active="1" @select="handleSelect">
      <el-menu-item index="1">🏠 打卡</el-menu-item>
      <el-menu-item index="2">📋 我的记录</el-menu-item>
      <!-- ✅ 添加 v-if="user && user.role" 安全判断 -->
      <el-menu-item index="3" v-if="user && user.role === 'admin'">👥 人员管理</el-menu-item>
      <el-menu-item index="4" v-if="user && user.role === 'admin'">📟 设备管理</el-menu-item>
      <el-menu-item index="5" v-if="user && user.role === 'admin'">⚙️ 奖惩规则</el-menu-item>
      <el-menu-item index="6" v-if="user && user.role === 'admin'">📊 报表</el-menu-item>
      <el-menu-item index="7">🤖 AI 助手</el-menu-item>
      <el-menu-item index="8">📚 知识库</el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup>
import { inject } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = inject('user')

const handleSelect = (index) => {
  const routeMap = {
    '1': '/clock',
    '2': '/records',
    '3': '/employees',
    '4': '/devices',
    '5': '/rules',
    '6': '/report',
    '7': '/ai',
    '8': '/knowledge'
  }
  router.push(routeMap[index])
}
</script>