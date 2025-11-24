<template>
  <el-card class="panel">
    <div class="section">用车服务</div>
    <el-row :gutter="16" style="margin-top:8px">
      <el-col :span="8" v-for="c in items" :key="c.id">
        <el-card class="card">
          <div class="title">{{ c.carType }} · {{ c.seats }}座</div>
          <div class="sub">¥{{ c.pricePerDay }}/天</div>
          <div class="desc">{{ c.description }}</div>
          <div style="margin-top:8px">
            <el-button type="primary" plain @click="openDialog(c)">预约</el-button>
            <el-button style="margin-left:8px" @click="goDetail(c.id)">详情</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </el-card>

  <el-dialog v-model="dialog.visible" title="预约用车" width="420px" :close-on-click-modal="false">
    <el-form :model="dialog.form" label-width="90px">
      <el-form-item label="车型">
        <el-input v-model="dialog.form.carType" disabled />
      </el-form-item>
      <el-form-item label="天数">
        <el-input-number v-model="dialog.form.days" :min="1" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible=false">取消</el-button>
      <el-button type="primary" @click="submit">下单</el-button>
    </template>
  </el-dialog>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listCars } from '../../api/car'
import { createCarOrder } from '../../api/order'

const items = ref<any[]>([])
const router = useRouter()
const dialog = reactive({ visible: false, form: { carId: 0, carType: '', days: 1 } })

onMounted(async ()=>{ items.value = (await listCars({ page:1, size:12 })).data.data.items })

function openDialog(c:any){
  dialog.form.carId = c.id
  dialog.form.carType = c.carType
  dialog.form.days = 1
  dialog.visible = true
}

async function submit(){
  const token = localStorage.getItem('token')
  if (!token) { ElMessage.warning('请先登录'); router.push('/login'); return }
  await createCarOrder(dialog.form.carId, dialog.form.days)
  ElMessage.success('下单成功')
  dialog.visible = false
  router.push('/order')
}

function goDetail(id:number){ router.push(`/car/${id}`) }
</script>
<style scoped>
.panel{ border-radius:12px }
.card{ border-radius:12px }
.title{ font-weight:600; font-size:16px }
.sub{ color:#606266; margin-top:4px }
.desc{ color:#909399; margin-top:4px }
</style>
