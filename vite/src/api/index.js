import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    timeout: 15000
})

service.interceptors.request.use(
    config => {
        const stored = localStorage.getItem('user')
        if (stored) {
            const user = JSON.parse(stored)
            if (user && user.token) {
                config.headers.Authorization = 'Bearer ' + user.token
            }
        }
        return config
    },
    error => Promise.reject(error)
)

service.interceptors.response.use(
    response => {
        const res = response.data
        if (res.code !== 200) {
            ElMessage.error(res.msg || '请求失败')
            return Promise.reject(new Error(res.msg || '请求失败'))
        }
        return res
    },
    error => {
        ElMessage.error(error.message || '网络错误')
        return Promise.reject(error)
    }
)

export default service

// ✅ 新增：AI 问答接口
export const askAi = (question) => {
    return service.get('/ai/ask', { params: { question } })
}
