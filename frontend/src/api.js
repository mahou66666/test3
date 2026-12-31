import axios from 'axios'
export const api = axios.create({baseURL: import.meta.env.VITE_API_BASE || 'http://127.0.0.1:8084/api', timeout: 8000})
export function errorText(error) {
  return error.response?.data?.msg || (error.response ? '请求失败（HTTP ' + error.response.status + '）' : '无法连接后端，请检查端口和服务状态。')
}
