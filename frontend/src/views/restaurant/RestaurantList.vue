<template>
  <el-card class="panel">
    <el-form :inline="true" :model="f" @submit.prevent="load">
      <el-form-item label="城市"><el-input v-model="f.city" placeholder="如 Shanghai" /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-row :gutter="16" style="margin-top:8px">
      <el-col :span="8" v-for="r in items" :key="r.id">
        <el-card class="card">
          <div class="title">{{ r.name }}</div>
          <div class="sub">{{ r.city }} · {{ r.cuisine }}</div>
          <div class="desc">人均 ¥{{ r.avgPrice }}</div>
          <div style="margin-top:8px">
            <el-button type="primary" plain @click="goDetail(r.id)">详情</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>
<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listRestaurants } from '../../api/restaurant'

const router = useRouter()
const items = ref<any[]>([])
const f = reactive({ city: '' })

async function load(){ items.value = (await listRestaurants({ city: f.city, page:1, size:12 })).data.data.items }
function goDetail(id:number){ router.push(`/restaurant/${id}`) }
onMounted(load)
</script>
<style scoped>
.panel{ border-radius:12px }
.card{ border-radius:12px }
.title{ font-weight:600; font-size:16px }
.sub{ color:#606266; margin-top:4px }
.desc{ color:#909399; margin-top:4px }
</style>