<template>
  <div class="page">
    <el-card class="panel">
      <div class="title">社区游记 / 攻略</div>
      <div class="toolbar">
        <el-input v-model="f.city" placeholder="城市，例如 Shanghai" style="width:200px" />
        <el-input v-model="f.tag" placeholder="标签，例如 美食" style="width:200px;margin-left:8px" />
        <el-button type="primary" @click="load" style="margin-left:8px">搜索</el-button>
        <el-button @click="goCreate" style="margin-left:8px">发布</el-button>
      </div>
      <el-row :gutter="16" style="margin-top:8px">
        <el-col :span="8" v-for="p in items" :key="p.id">
          <el-card class="card" @click="goDetail(p.id)">
            <div class="p-title">{{ p.title }}</div>
            <div class="p-sub">{{ p.city }} · {{ tagsText(p.tags) }}</div>
            <div class="p-content">{{ brief(p.content) }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listPosts } from '../../api/post'

const router = useRouter()
const items = ref<any[]>([])
const f = reactive({ city:'', tag:'' })

async function load(){ items.value = (await listPosts({ page:1, size:12, city:f.city, tag:f.tag })).data.data.items }
function goCreate(){ router.push('/community/create') }
function goDetail(id:number){ router.push(`/community/${id}`) }
function tagsText(t:string){ try{ const arr = JSON.parse(t||'[]'); return Array.isArray(arr)? arr.join('、'): t }catch{ return t }}
function brief(s:string){ return s.length>60? s.slice(0,60)+'...': s }
onMounted(load)
</script>
<style scoped>
.page{ max-width:960px; margin:0 auto }
.panel{ border-radius:12px }
.card{ border-radius:12px; cursor:pointer }
.title{ font-weight:600; font-size:16px; margin-bottom:8px }
.toolbar{ display:flex; align-items:center }
.p-title{ font-weight:600 }
.p-sub{ color:#606266; margin-top:4px }
.p-content{ color:#909399; margin-top:4px }
</style>