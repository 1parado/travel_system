<template>
  <el-card class="panel" v-if="car">
    <div class="title">{{ car.carType }} · {{ car.seats }}座</div>
    <div class="sub">¥{{ car.pricePerDay }}/天</div>
    <div class="desc">{{ car.description }}</div>
    <div style="margin-top:12px">
      <el-button type="primary" @click="openDialog">预约</el-button>
      <el-button style="margin-left:8px" @click="addFav">收藏</el-button>
      <el-button style="margin-left:8px" @click="addCartItem">加入购物车</el-button>
    </div>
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

  <CommentSection v-if="car" :type="'CAR'" :target-id="car.id" />
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCar } from '../../api/car'
import { createCarOrder } from '../../api/order'
import CommentSection from '../../components/CommentSection.vue'
import { toggleFavorite } from '../../api/favorite'
import { addCart } from '../../api/cart'

const route = useRoute()
const router = useRouter()
const car = ref<any>(null)
const dialog = reactive({ visible: false, form: { carId: 0, carType: '', days: 1 } })

onMounted(async () => {
  const id = Number(route.params.id)
  car.value = (await getCar(id)).data.data
})

function openDialog(){
  dialog.form.carId = car.value.id
  dialog.form.carType = car.value.carType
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

async function addFav(){ if (!car.value) return; await toggleFavorite('CAR', car.value.id) }
async function addCartItem(){ if (!car.value) return; await addCart('CAR', car.value.id, 1, { days: 1 }) }
</script>
<style scoped>
.panel{ border-radius:12px }
.title{ font-weight:600; font-size:16px }
.sub{ color:#606266; margin-top:4px }
.desc{ color:#909399; margin-top:4px }
</style>