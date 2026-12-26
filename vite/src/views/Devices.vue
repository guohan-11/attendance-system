<template>
  <div>
    <h3>设备管理</h3>
    <el-button type="primary" @click="showAddDevice = true">新增</el-button>
    <el-table :data="deviceList">
      <el-table-column prop="deviceNo" label="设备编号"></el-table-column>
      <el-table-column prop="deviceName" label="设备名称"></el-table-column>
      <el-table-column prop="status" label="状态" :formatter="formatDeviceStatus"></el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editDevice(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteDevice(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="editDeviceForm.id ? '编辑' : '新增'" v-model="showAddDevice">
      <el-form :model="editDeviceForm">
        <el-form-item label="设备编号"><el-input v-model="editDeviceForm.deviceNo" /></el-form-item>
        <el-form-item label="设备名称"><el-input v-model="editDeviceForm.deviceName" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editDeviceForm.status">
            <el-option label="离线" :value="0" />
            <el-option label="在线" :value="1" />
            <el-option label="故障" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDevice = false">取消</el-button>
        <el-button type="primary" @click="saveDevice">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'


const deviceList = ref([])
const showAddDevice = ref(false)
const editDeviceForm = ref({})

const fetchDeviceList = async () => {
  try {
    const res = await api.get('/device/list')
    deviceList.value = res.data || []
  } catch (err) {}
}

const editDevice = (row) => {
  editDeviceForm.value = { ...row }
  showAddDevice.value = true
}

const saveDevice = async () => {
  try {
    let res
    if (editDeviceForm.value.id) {
      res = await api.put('/device/update', editDeviceForm.value)
    } else {
      res = await api.post('/device/add', editDeviceForm.value)
    }
    if (res.code === 200) {
      ElMessage.success('保存成功')
      showAddDevice.value = false
      editDeviceForm.value = {}
      fetchDeviceList()
    }
  } catch (err) {}
}

const deleteDevice = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除？', '提示')
    const res = await api.delete('/device/delete/' + id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchDeviceList()
    }
  } catch (err) {}
}

const formatDeviceStatus = (row) => ({ 0: '离线', 1: '在线', 2: '故障' }[row.status] || '')

onMounted(() => {
  fetchDeviceList()
})
</script>