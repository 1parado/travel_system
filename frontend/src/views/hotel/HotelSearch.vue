<template>
  <el-card class="panel">
    <el-form :inline="true" :model="q" @submit.prevent="search">
      <el-form-item label="城市">
        <el-input v-model="q.city" placeholder="如 Shanghai" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">搜索</el-button>
      </el-form-item>
    </el-form>
  </el-card>
  <el-row :gutter="16" style="margin-top:16px">
    <el-col :span="8" v-for="h in hotels" :key="h.id">
      <el-card class="card" @click="go(h.id)">
        <div class="title">{{ h.name }}</div>
        <div class="sub">{{ h.city }} · ⭐{{ h.star }}</div>
        <div class="desc">{{ h.address }}</div>
      </el-card>
    </el-col>
  </el-row>
  <div class="pager">
    <el-pagination background layout="prev, pager, next" :page-size="q.size" :total="total" @current-change="change" />
  </div>
  </template>
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { listHotels } from '../../api/hotel'
import { useRouter } from 'vue-router'
const q = reactive({ city: 'Shanghai', page: 1, size: 9 })
const hotels = ref<any[]>([])
const total = ref(0)
const router = useRouter()
async function search() {
  const res = await listHotels(q)
  hotels.value = res.data.data.items
  total.value = res.data.data.total
}
function change(p:number){ q.page=p; search() }
function go(id:number){ router.push(`/hotel/${id}`) }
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

