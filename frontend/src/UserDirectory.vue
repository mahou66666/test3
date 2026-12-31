<script setup>
import {ref, reactive, computed, onMounted} from 'vue'
import {api, errorText} from './api'
const rows = ref([]), search = ref(''), message = ref(''), busy = ref(false), editing = ref(null)
const empty = () => ({username:'', nickname:'', email:''})
const form = reactive(empty())
const visible = computed(() => rows.value.filter(row =>
  [row.username,row.nickname,row.email].some(value => value.toLowerCase().includes(search.value.trim().toLowerCase()))))
function clearForm() { editing.value = null; Object.assign(form, empty()) }
async function refresh() { rows.value = (await api.get('/users')).data.data }
async function run(action) {
  if (busy.value) return
  busy.value = true; message.value = ''
  try { await action() } catch (error) { message.value = errorText(error) } finally { busy.value = false }
}
function edit(id) {
  run(async () => {
    const {data} = await api.get('/users/'+id)
    Object.assign(form,{username:data.data.username,nickname:data.data.nickname,email:data.data.email})
    editing.value = id
  })
}
function save() {
  run(async () => {
    if (editing.value === null) await api.post('/users', {...form})
    else await api.put('/users/'+editing.value, {...form})
    clearForm(); await refresh(); message.value = '用户信息已保存'
  })
}
function remove(row) {
  if (!window.confirm('删除用户 '+row.username+'？')) return
  run(async () => {
    await api.delete('/users/'+row.id)
    if(editing.value === row.id) clearForm()
    await refresh(); message.value = '用户已删除'
  })
}
onMounted(() => run(refresh))
</script>
<template>
<section class="layout">
  <article><h2>用户列表</h2><div class="tools"><input v-model="search" aria-label="搜索用户" placeholder="搜索用户名、昵称或邮箱"><button class="light" :disabled="busy" @click="run(refresh)">刷新</button></div>
    <div class="scroll"><table><thead><tr><th>ID</th><th>用户名 / 昵称</th><th>邮箱</th><th>操作</th></tr></thead><tbody>
      <tr v-for="row in visible" :key="row.id"><td>{{row.id}}</td><td><strong>{{row.username}}</strong><br>{{row.nickname}}</td><td>{{row.email}}</td><td><button class="link" :disabled="busy" @click="edit(row.id)">编辑</button><button class="link danger" :disabled="busy" @click="remove(row)">删除</button></td></tr>
      <tr v-if="!visible.length"><td colspan="4">{{busy ? '加载中…' : (search.trim() ? '没有匹配的用户' : '还没有用户')}}</td></tr></tbody></table></div>
  </article>
  <article><h2>{{editing === null ? '新增用户' : '编辑用户 #'+editing}}</h2>
    <form @submit.prevent="save"><label>用户名<input v-model.trim="form.username" required maxlength="50"></label>
    <label>昵称<input v-model.trim="form.nickname" required maxlength="60"></label>
    <label>邮箱<input v-model.trim="form.email" type="email" required maxlength="150"></label>
    <button :disabled="busy">保存用户</button><button v-if="editing !== null" type="button" class="light" @click="clearForm">取消</button></form>
  </article>
</section><p role="status">{{message}}</p></template>
