<template>
  <el-card class="panel">
    <el-form :inline="true" :model="q" @submit.prevent="search">
      <el-form-item label="城市"><el-input v-model="q.city" /></el-form-item>
      <el-form-item><el-button type="primary" @click="search">搜索</el-button></el-form-item>
    </el-form>
  </el-card>
  <el-row :gutter="16" style="margin-top:16px">
    <el-col :span="8" v-for="s in scenic" :key="s.id">
      <el-card class="card" @click="go(s.id)">
        <div class="title">{{ s.name }}</div>
        <div class="sub">{{ s.city }}</div>
        <div class="desc">{{ s.openTime }}</div>
      </el-card>
    </el-col>
  </el-row>
  <div class="pager">
    <el-pagination background layout="prev, pager, next" :page-size="q.size" :total="total" @current-change="change" />
  </div>
</template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { listScenic } from '../../api/scenic'
import { useRouter } from 'vue-router'
const q = reactive({ city: '', page: 1, size: 9 })
const scenic = ref<any[]>([])
const total = ref(0)
const router = useRouter()
async function search(){ const r=await listScenic(q); scenic.value=r.data.data.items; total.value=r.data.data.total }
function change(p:number){ q.page=p; search() }
function go(id:number){ router.push(`/scenic/${id}`) }
search()
</script>
<style scoped>
.panel{ border-radius:12px }
.card{ border-radius:12px; cursor:pointer }
.title{ font-weight:600; font-size:16px }
.sub{ color:#606266; margin-top:4px }
.desc{ color:#909399; margin-top:4px }
.pager{ display:flex; justify-content:flex-end; margin-top:16px }
</style>

