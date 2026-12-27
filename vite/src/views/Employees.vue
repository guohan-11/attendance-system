<template>
  <div>
    <h3>人员管理</h3>
    <el-button type="primary" @click="showAddEmp = true">新增</el-button>
    <el-table :data="empList" style="width:100%">
      <el-table-column prop="jobNo" label="工号"></el-table-column>
      <el-table-column prop="empName" label="姓名"></el-table-column>
      <el-table-column prop="phone" label="手机"></el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="scope">
          <el-button size="small" @click="editEmp(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteEmp(scope.row.id)">删除</el-button>
          <el-button size="small" type="success" @click="openFaceRegister(scope.row.id)">注册人脸</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="editEmpForm.id ? '编辑' : '新增'" v-model="showAddEmp" width="500px">
      <el-form :model="editEmpForm">
        <el-form-item label="工号"><el-input v-model="editEmpForm.jobNo" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="editEmpForm.empName" /></el-form-item>
        <el-form-item label="手机"><el-input v-model="editEmpForm.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddEmp = false">取消</el-button>
        <el-button type="primary" @click="saveEmp">保存</el-button>
      </template>
    </el-dialog>

    <!-- 人脸注册对话框 -->
    <el-dialog title="注册人脸" v-model="showFaceRegister" width="40%" @close="closeCamera">
      <video id="faceVideo" width="100%" autoplay muted></video>
      <canvas id="faceCanvas" style="display:none;"></canvas>
      <div style="margin-top:10px;">
        <el-button type="primary" @click="captureAndRegister" :loading="isRegistering">拍照注册</el-button>
        <el-button @click="showFaceRegister = false">取消</el-button>
      </div>
      <el-alert v-if="registerResult" :title="registerResult" type="success" show-icon />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'


const empList = ref([])
const showAddEmp = ref(false)
const editEmpForm = ref({})
const showFaceRegister = ref(false)
const registerEmpId = ref(null)
const isRegistering = ref(false)
const registerResult = ref('')

const fetchEmpList = async () => {
  try {
    const res = await api.get('/emp/list')
    empList.value = res.data || []
  } catch (err) {
    console.error(err)
  }
}

const editEmp = (row) => {
  editEmpForm.value = { ...row }
  showAddEmp.value = true
}

const saveEmp = async () => {
  try {
    let res
    if (editEmpForm.value.id) {
      res = await api.put('/emp/update', editEmpForm.value)
    } else {
      res = await api.post('/emp/add', editEmpForm.value)
    }
    if (res.code === 200) {
      ElMessage.success('保存成功')
      showAddEmp.value = false
      editEmpForm.value = {}
      fetchEmpList()
    }
  } catch (err) {
    console.error(err)
  }
}

const deleteEmp = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除？', '提示')
    const res = await api.delete('/emp/delete/' + id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchEmpList()
    }
  } catch (err) {
    // 取消则不处理
  }
}

// 人脸注册相关
const openFaceRegister = (empId) => {
  registerEmpId.value = empId
  showFaceRegister.value = true
  registerResult.value = ''
  nextTick(() => {
    startCameraForRegister()
  })
}

const startCameraForRegister = async () => {
  const video = document.getElementById('faceVideo')
  if (!video) return
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ video: true })
    video.srcObject = stream
    await video.play()
  } catch (err) {
    ElMessage.error('摄像头启动失败: ' + err.message)
  }
}

const closeCamera = () => {
  const video = document.getElementById('faceVideo')
  if (video && video.srcObject) {
    video.srcObject.getTracks().forEach(track => track.stop())
    video.srcObject = null
  }
}

const captureAndRegister = async () => {
  if (isRegistering.value) return
  isRegistering.value = true
  registerResult.value = ''
  const video = document.getElementById('faceVideo')
  if (!video || video.readyState < 2) {
    ElMessage.warning('摄像头未就绪')
    isRegistering.value = false
    return
  }
  const canvas = document.createElement('canvas')
  canvas.width = video.videoWidth
  canvas.height = video.videoHeight
  const ctx = canvas.getContext('2d')
  ctx.drawImage(video, 0, 0)
  canvas.toBlob(async (blob) => {
    const formData = new FormData()
    formData.append('file', blob, 'face.jpg')
    formData.append('empId', registerEmpId.value)
    try {
      const res = await api.post('/face/register', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      if (res.code === 200) {
        registerResult.value = '✅ 人脸注册成功！'
        ElMessage.success('人脸注册成功')
        setTimeout(() => {
          showFaceRegister.value = false
          closeCamera()
        }, 1500)
      } else {
        ElMessage.error('注册失败: ' + res.msg)
        registerResult.value = '❌ ' + res.msg
      }
    } catch (err) {
      const msg = err.message || '注册请求失败'
      ElMessage.error(msg)
      registerResult.value = '❌ ' + msg
    }
    isRegistering.value = false
  }, 'image/jpeg')
}

onMounted(() => {
  fetchEmpList()
})
</script>
