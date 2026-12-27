<template>
  <div>
    <h3>考勤报表</h3>
    <el-form inline>
      <el-form-item label="员工工号">
        <el-input v-model="reportJobNo" placeholder="输入工号" />
      </el-form-item>
      <el-form-item label="月份">
        <el-input v-model="reportMonth" placeholder="2026-07" />
      </el-form-item>
      <el-button type="primary" @click="fetchReport">查询</el-button>
    </el-form>
    <el-table :data="reportData">
      <el-table-column prop="month" label="月份"></el-table-column>
      <el-table-column prop="normal" label="正常"></el-table-column>
      <el-table-column prop="late" label="迟到"></el-table-column>
      <el-table-column prop="absent" label="旷工"></el-table-column>
      <el-table-column prop="early" label="早退"></el-table-column>
      <el-table-column prop="external" label="外勤"></el-table-column>
      <el-table-column prop="total" label="总次数"></el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const reportData = ref([])
const reportJobNo = ref('')
const reportMonth = ref('')

const fetchReport = async () => {
  if (!reportJobNo.value || !reportMonth.value) {
    ElMessage.warning('请输入工号和月份')
    return
  }
  try {
    const res = await api.get('/report/monthly', {
      params: { jobNo: reportJobNo.value, month: reportMonth.value }
    })
    reportData.value = res.data || []
  } catch (err) {}
}
</script>
