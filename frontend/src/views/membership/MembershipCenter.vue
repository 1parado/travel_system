<template>
  <div class="center">
    <el-card class="panel">
      <div class="title">我的会员</div>
      <div v-if="me" class="info">
        <div>当前积分：{{ me.points }}</div>
        <div>当前等级：{{ levelName(me.levelId) }}</div>
      </div>
    </el-card>
    <el-card class="panel">
      <div class="title">会员等级</div>
      <el-table :data="levels" stripe>
        <el-table-column prop="name" label="等级" />
        <el-table-column prop="minPoints" label="积分门槛" />
        <el-table-column label="折扣">
          <template #default="s">{{ (Number(s.row.discountRate)*100).toFixed(0) }}%</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getMyMembership, listLevels } from '../../api/membership'

const me = ref<any>(null)
const levels = ref<any[]>([])

function levelName(id:number){ const lv = levels.value.find(l=>l.id===id); return lv? lv.name : '未分配' }

onMounted(async ()=>{
  levels.value = (await listLevels()).data.data
  me.value = (await getMyMembership()).data.data
})
</script>
<style scoped>
.center{ max-width:960px; margin:0 auto }
.panel{ border-radius:12px; margin-bottom:12px }
.title{ font-weight:600; font-size:16px; margin-bottom:8px }
.info{ display:flex; gap:24px }
</style>