<template>
  <div>
    <h3>奖惩规则</h3>
    <el-button type="primary" @click="showAddRule = true">新增</el-button>

    <el-table :data="ruleList">
      <el-table-column prop="ruleName" label="规则名称" />
      <el-table-column prop="ruleType" label="规则类型" :formatter="formatRuleType" />
      <el-table-column prop="triggerValue" label="触发值" />
      <el-table-column prop="money" label="金额" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editRule(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteRule(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="editRuleForm.id ? '编辑' : '新增'" v-model="showAddRule" width="500px">
      <el-form :model="editRuleForm" label-width="80px">
        <el-form-item label="规则名称">
          <el-input v-model="editRuleForm.ruleName" />
        </el-form-item>
        <el-form-item label="规则类型">
          <el-select v-model="editRuleForm.ruleType" placeholder="请选择类型">
            <el-option label="迟到" :value="1" />
            <el-option label="早退" :value="2" />
            <el-option label="缺卡" :value="3" />
            <el-option label="旷工" :value="4" />
            <el-option label="全勤" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="触发值（分钟）">
          <el-input v-model.number="editRuleForm.triggerValue" type="number" />
        </el-form-item>
        <el-form-item label="金额">
          <el-input v-model.number="editRuleForm.money" type="number" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddRule = false">取消</el-button>
        <el-button type="primary" @click="saveRule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const ruleList = ref([])
const showAddRule = ref(false)
const editRuleForm = ref({})

const fetchRuleList = async () => {
  try {
    const res = await api.get('/rule/list')
    ruleList.value = res.data || []
  } catch (err) {}
}

const editRule = (row) => {
  editRuleForm.value = { ...row }
  showAddRule.value = true
}

const saveRule = async () => {
  try {
    let res
    if (editRuleForm.value.id) {
      res = await api.put('/rule/update', editRuleForm.value)
    } else {
      res = await api.post('/rule/add', editRuleForm.value)
    }
    if (res.code === 200) {
      ElMessage.success('保存成功')
      showAddRule.value = false
      editRuleForm.value = {}
      fetchRuleList()
    }
  } catch (err) {}
}

const deleteRule = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除？', '提示')
    const res = await api.delete('/rule/delete/' + id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchRuleList()
    }
  } catch (err) {}
}

const formatRuleType = (row) => ({ 1: '迟到', 2: '早退', 3: '缺卡', 4: '旷工', 5: '全勤' }[row.ruleType] || '')

onMounted(() => {
  fetchRuleList()
})
</script>