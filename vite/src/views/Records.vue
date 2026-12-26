<template>
  <div>
    <h3>我的打卡记录</h3>
    <el-table :data="records" style="width:100%">
      <el-table-column prop="clockTime" label="时间"></el-table-column>
      <el-table-column prop="clockType" label="类型" :formatter="formatType"></el-table-column>
      <el-table-column prop="attStatus" label="状态" :formatter="formatStatus"></el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const records = ref([])
const user = JSON.parse(localStorage.getItem('user')) || {}

const fetchRecords = async () => {
  const jobNo = user.jobNo || 'S001'
  try {
    const res = await api.get('/record/my?jobNo=' + jobNo)
    records.value = res.data || []
  } catch (err) {
    console.error(err)
  }
}

const formatType = (row) => ({ 1: '上班', 2: '下班', 3: '外勤' }[row.clockType] || '')
const formatStatus = (row) => ({ 1: '正常', 2: '迟到', 3: '旷工', 4: '早退' }[row.attStatus] || '')

onMounted(() => {
  fetchRecords()
})
</script>