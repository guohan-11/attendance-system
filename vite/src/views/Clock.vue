<template>
  <div>
    <h3>打卡</h3>
    <el-radio-group v-model="clockType">
      <el-radio label="1">上班</el-radio>
      <el-radio label="2">下班</el-radio>
      <el-radio label="3">外勤</el-radio>
    </el-radio-group>
    <el-button type="primary" @click="doClock" :loading="isRecognizing">打卡</el-button>

    <!-- 人脸识别摄像头区域 -->
    <div v-if="showClockCamera" style="margin-top:20px;border:1px solid #ddd;border-radius:8px;padding:10px;background:#f9f9f9;">
      <video id="clockVideo" width="100%" autoplay muted style="border-radius:4px;max-height:300px;"></video>
      <p style="margin-top:8px;color:#666;font-size:14px;">
        <span v-if="isRecognizing">🔄 正在识别...</span>
        <span v-else>请将面部对准摄像头</span>
      </p>
    </div>

    <el-alert v-if="clockResult" :title="clockResult" :type="clockResultType" show-icon />

    <!-- 地图对话框 -->
    <el-dialog title="打卡位置" v-model="mapVisible" width="70%" @opened="initMap" @closed="destroyMap">
      <div id="mapContainer" style="width:100%;height:400px;"></div>
      <p style="margin-top:10px;color:#666;">📍 {{ mapAddress }}</p>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import api from '../api'
import { ElMessage } from 'element-plus'

const clockType = ref('1')
const clockResult = ref('')
const clockResultType = ref('success')
const showClockCamera = ref(false)
const isRecognizing = ref(false)

const mapVisible = ref(false)
const mapLng = ref(0)
const mapLat = ref(0)
const mapAddress = ref('')
const mapInstance = ref(null)

const user = JSON.parse(localStorage.getItem('user')) || {}

// ========== 打卡主入口：人脸识别 + 定位打卡 ==========
const doClock = async () => {
  if (isRecognizing.value) return

  // 打开摄像头
  showClockCamera.value = true
  isRecognizing.value = true
  clockResult.value = '请面对摄像头，3秒后自动拍照...'
  clockResultType.value = 'info'

  await nextTick()
  const video = document.getElementById('clockVideo')
  if (!video) {
    ElMessage.error('视频元素未找到')
    showClockCamera.value = false
    isRecognizing.value = false
    return
  }

  try {
    const stream = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: 'user' }
    })
    video.srcObject = stream
    await video.play()

    // 3秒后截图
    setTimeout(async () => {
      const canvas = document.createElement('canvas')
      canvas.width = video.videoWidth
      canvas.height = video.videoHeight
      const ctx = canvas.getContext('2d')
      ctx.drawImage(video, 0, 0)

      // 关闭摄像头
      stream.getTracks().forEach(t => t.stop())
      showClockCamera.value = false
      isRecognizing.value = false

      // ✅ 上传到后端进行人脸识别
      canvas.toBlob(async (blob) => {
        const formData = new FormData()
        formData.append('file', blob, 'clock.jpg')
        formData.append('clockType', clockType.value)

        try {
          const res = await api.post('/face/clock', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          })
          if (res.code === 200) {
            clockResult.value = '✅ ' + res.msg
            clockResultType.value = 'success'
            ElMessage.success('人脸识别成功，正在获取位置...')
            // ✅ 人脸识别成功，继续定位打卡
            doLocationClock()
          } else {
            clockResult.value = '❌ ' + res.msg
            clockResultType.value = 'error'
            ElMessage.error(res.msg)
          }
        } catch (err) {
          ElMessage.error('人脸识别请求失败')
          clockResult.value = '❌ 识别失败，请重试'
          clockResultType.value = 'error'
        }
      }, 'image/jpeg')
    }, 3000)
  } catch (err) {
    ElMessage.error('摄像头打开失败: ' + err.message)
    showClockCamera.value = false
    isRecognizing.value = false
    // 降级：直接定位打卡
    ElMessage.warning('已跳过人脸识别，直接定位打卡')
    doLocationClock()
  }
}

// ========== 定位打卡 ==========
const doLocationClock = () => {
  if (typeof AMap === 'undefined') {
    ElMessage.warning('高德地图未加载，使用模拟位置')
    submitClock(117.085217, 39.094213, '模拟地址')
    return
  }
  AMap.plugin('AMap.Geolocation', () => {
    const geolocation = new AMap.Geolocation({
      enableHighAccuracy: true,
      timeout: 10000
    })
    geolocation.getCurrentPosition((status, result) => {
      if (status === 'complete') {
        const lng = result.position.getLng()
        const lat = result.position.getLat()
        reverseGeocode(lng, lat)
      } else {
        ElMessage.error('定位失败: ' + result.message)
        submitClock(116.397, 39.908, '默认地址')
      }
    })
  })
}

const reverseGeocode = (lng, lat) => {
  AMap.plugin('AMap.Geocoder', () => {
    const geocoder = new AMap.Geocoder({ city: '全国' })
    geocoder.getAddress([lng, lat], (status, result) => {
      let address = ''
      if (status === 'complete' && result.info === 'OK') {
        address = result.regeocode.formattedAddress
      } else {
        address = '经度' + lng + ',纬度' + lat
      }
      submitClock(lng, lat, address)
    })
  })
}

const submitClock = async (lng, lat, address) => {
  const record = {
    jobNo: user.jobNo || 'S001',
    clockType: parseInt(clockType.value),
    longitude: lng,
    latitude: lat,
    address: address,
    faceUrl: 'http://example.com/face.jpg'
  }
  try {
    const res = await api.post('/record/clock', record)
    if (res.code === 200) {
      clockResult.value = '✅ 打卡成功！位置：' + address + ' 时间：' + new Date().toLocaleString()
      clockResultType.value = 'success'
      ElMessage.success('打卡成功')
      mapLng.value = lng
      mapLat.value = lat
      mapAddress.value = address
      mapVisible.value = true
    } else {
      ElMessage.error('打卡失败: ' + res.msg)
      clockResult.value = '❌ ' + res.msg
      clockResultType.value = 'error'
    }
  } catch (err) {
    ElMessage.error('请求失败')
  }
}

// ========== 地图 ==========
const initMap = () => {
  if (typeof AMap === 'undefined') {
    ElMessage.error('高德地图未加载')
    return
  }
  if (mapInstance.value) {
    mapInstance.value.destroy()
    mapInstance.value = null
  }
  const map = new AMap.Map('mapContainer', {
    center: [mapLng.value, mapLat.value],
    zoom: 16,
    mapStyle: 'amap://styles/whitesmoke'
  })
  const marker = new AMap.Marker({
    position: [mapLng.value, mapLat.value],
    title: '打卡位置',
    animation: 'AMAP_ANIMATION_DROP'
  })
  marker.setMap(map)
  const info = new AMap.InfoWindow({
    content: '<div style="padding:5px;"><strong>打卡位置</strong><br>' + mapAddress.value + '</div>',
    offset: new AMap.Pixel(0, -30)
  })
  info.open(map, [mapLng.value, mapLat.value])
  mapInstance.value = map
  setTimeout(() => map.resize(), 300)
}

const destroyMap = () => {
  if (mapInstance.value) {
    mapInstance.value.destroy()
    mapInstance.value = null
  }
}
</script>