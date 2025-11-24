<template>
  <div class="chat-page">
    <el-card class="panel">
      <div class="title">智能旅行客服</div>
      <div class="chat-box">
        <div v-for="(m,i) in msgs" :key="i" :class="['msg', m.role]">
          <div class="bubble">
            <div>{{ m.text }}</div>
            <div v-if="m.suggestions && m.suggestions.length" class="sugs">
              <el-button v-for="s in m.suggestions" :key="s.path" size="small" @click="go(s.path)">{{ s.label }}</el-button>
            </div>
          </div>
        </div>
      </div>
      <div class="composer">
        <el-input v-model="input" placeholder="例如：附近酒店、杭州景点推荐、查看订单状态" @keyup.enter="send" />
        <el-button type="primary" @click="send">发送</el-button>
      </div>
    </el-card>
  </div>
 </template>
 <script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { chat } from '../../api/assistant'

const router = useRouter()
const msgs = ref<any[]>([{ role:'assistant', text:'你好，我是智能旅行客服，试试问我：附近酒店、航班查询、餐厅预订' }])
const input = ref('')

function go(path:string){ router.push(path) }

async function send(){
  const t = input.value.trim()
  if (!t) return
  msgs.value.push({ role:'user', text:t })
  input.value = ''
  try {
    const r = await chat({ message: t })
    const data = r.data.data
    msgs.value.push({ role:'assistant', text: data.answer, suggestions: data.suggestions || [] })
  } catch (e) {
    msgs.value.push({ role:'assistant', text:'抱歉，服务暂不可用' })
  }
}
 </script>
 <style scoped>
.chat-page{ max-width:960px; margin:0 auto }
.panel{ border-radius:12px }
.title{ font-weight:600; font-size:16px; margin-bottom:8px }
.chat-box{ min-height:300px; padding:12px; background:#f7f8fa; border-radius:8px }
.msg{ display:flex; margin:8px 0 }
.msg.user{ justify-content:flex-end }
.bubble{ max-width:70%; padding:10px 12px; border-radius:12px }
.msg.user .bubble{ background:#409eff; color:#fff }
.msg.assistant .bubble{ background:#fff; border:1px solid #ebeef5 }
.sugs{ margin-top:8px; display:flex; gap:8px; flex-wrap:wrap }
.composer{ display:flex; gap:12px; margin-top:12px }
 </style>