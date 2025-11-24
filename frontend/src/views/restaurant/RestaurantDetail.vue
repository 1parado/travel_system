<template>
  <el-card class="panel" v-if="r">
    <div class="title">{{ r.name }}</div>
    <div class="sub">{{ r.city }} · {{ r.cuisine }}</div>
    <div class="desc">{{ r.address }}</div>
    <div class="desc">人均 ¥{{ r.avgPrice }}</div>
    <div style="margin-top:12px">
      <el-button type="primary" @click="dialog.visible=true">预订</el-button>
      <el-button style="margin-left:8px" @click="addFav">收藏</el-button>
      <el-button style="margin-left:8px" @click="addCartItem">加入购物车</el-button>
    </div>
  </el-card>

  <el-dialog v-model="dialog.visible" title="预订餐厅" width="420px" :close-on-click-modal="false">
    <el-form :model="dialog.form" label-width="90px">
      <el-form-item label="人数">
        <el-input-number v-model="dialog.form.people" :min="1" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible=false">取消</el-button>
      <el-button type="primary" @click="submit">下单</el-button>
    </template>
  </el-dialog>

  <CommentSection v-if="r" :type="'RESTAURANT'" :target-id="r.id" />
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRestaurant } from '../../api/restaurant'
import { createRestaurantOrder } from '../../api/order'
import CommentSection from '../../components/CommentSection.vue'
import { toggleFavorite } from '../../api/favorite'
import { addCart } from '../../api/cart'

const route = useRoute()
const router = useRouter()
const r = ref<any>(null)
const dialog = reactive({ visible: false, form: { people: 2 } })

onMounted(async () => { r.value = (await getRestaurant(Number(route.params.id))).data.data })

async function submit(){
  const token = localStorage.getItem('token')
  if (!token) { ElMessage.warning('请先登录'); router.push('/login'); return }
  await createRestaurantOrder(r.value.id, dialog.form.people)
  ElMessage.success('下单成功')
  dialog.visible = false
  router.push('/order')
}

async function addFav(){ if (!r.value) return; await toggleFavorite('RESTAURANT', r.value.id) }
async function addCartItem(){ if (!r.value) return; await addCart('RESTAURANT', r.value.id, 1, { people: dialog.form.people }) }
</script>
<style scoped>
.panel{ border-radius:12px }
.title{ font-weight:600; font-size:16px }
.sub{ color:#606266; margin-top:4px }
.desc{ color:#909399; margin-top:4px }
</style>