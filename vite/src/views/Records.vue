<template>
  <div>
    <h3>{{ isAdmin ? '打卡记录（全部员工）' : '我的打卡记录' }}</h3>
    <el-form v-if="isAdmin" inline>
      <el-form-item label="工号">
        <el-input v-model="filterJobNo" placeholder="不填则显示全部" clearable />
      </el-form-item>
      <el-button type="primary" @click="fetchRecords">查询</el-button>
    </el-form>
    <el-table :data="records" style="width:100%">
      <el-table-column v-if="isAdmin" prop="jobNo" label="工号" width="100"></el-table-column>
      <el-table-column prop="clockTime" label="时间" min-width="170"></el-table-column>
      <el-table-column prop="clockType" label="类型" width="80" :formatter="formatType"></el-table-column>
      <el-table-column prop="attStatus" label="状态" width="80" :formatter="formatStatus"></el-table-column>
      <el-table-column prop="address" label="打卡地点" min-width="200"></el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage } from 'element-plus'

const records = ref([])
const filterJobNo = ref('')
const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = user.role === 'admin'

const fetchRecords = async () => {
  try {
    if (isAdmin) {
      const res = await api.get('/record/all')
      const all = res.data || []
      const q = filterJobNo.value.trim().toLowerCase()
      records.value = q ? all.filter(r => (r.jobNo || '').toLowerCase().includes(q)) : all
    } else {
      const jobNo = user.jobNo || user.username
      if (!jobNo) {
        records.value = []
        ElMessage.warning('当前账号未关联员工工号')
        return
      }
      const res = await api.get('/record/my', { params: { jobNo } })
      records.value = res.data || []
    }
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
