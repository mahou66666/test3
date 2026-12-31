<script setup>
import {ref, onMounted, onUnmounted} from 'vue'
import UserDirectory from './UserDirectory.vue'
import {api, errorText} from './api'
const username=ref(''), password=ref(''), profile=ref(null), display=ref(''), question=ref(''), preview=ref(null), message=ref(''), busy=ref(false)
function logout() {
  delete api.defaults.headers.common.Authorization
  profile.value=null; display.value=''; question.value=''; preview.value=null; password.value=''; message.value=''
}
const interceptor=api.interceptors.response.use(response=>response, error=>{
  if(error.response?.status===401 && profile.value) { logout(); message.value='登录已过期，请重新登录' }
  return Promise.reject(error)
})
onUnmounted(()=>api.interceptors.response.eject(interceptor))
async function act(fn) {
  if(busy.value) return
  busy.value=true; message.value=''
  try { await fn() } catch(error) { message.value=errorText(error) } finally { busy.value=false }
}
function login() { act(async()=>{
  const session=(await api.post('/auth/login',{username:username.value,password:password.value})).data.data
  password.value=''
  api.defaults.headers.common.Authorization='Bearer '+session.accessToken
  profile.value=(await api.get('/auth/me')).data.data
  display.value=profile.value.displayName
}) }
function update() { act(async()=>{
  profile.value=(await api.put('/auth/me',{displayName:display.value})).data.data
  message.value='个人资料已保存'
}) }
function prepare() { preview.value=null; act(async()=>{ preview.value=(await api.post('/ai/preview',{text:question.value})).data.data }) }
</script>
<template><main><header><h1>学习助手 · 账号与权限</h1><button v-if="profile" class="light" @click="logout">退出登录</button></header>
<article v-if="!profile" class="login"><h2>账号登录</h2><form @submit.prevent="login">
<label>用户名<input v-model.trim="username" autocomplete="username" required></label>
<label>密码<input v-model="password" type="password" autocomplete="current-password" required></label>
<button :disabled="busy">登录</button></form></article>
<template v-else><div class="layout"><article><h2>我的资料</h2><p>{{profile.username}} · {{profile.role==='ADMIN'?'管理员':'普通用户'}}</p>
<form @submit.prevent="update"><label>显示名<input v-model.trim="display" required maxlength="60"></label><button :disabled="busy">保存资料</button></form></article>
<article><h2>课程问题预览</h2><form @submit.prevent="prepare"><label>问题<input v-model.trim="question" maxlength="500" required></label><button :disabled="busy">预览模型输入</button></form>
<pre v-if="preview">{{JSON.stringify(preview,null,2)}}</pre></article></div>
<UserDirectory v-if="profile.role==='ADMIN'"/></template><p role="status">{{message}}</p></main></template>
