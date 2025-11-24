<template>
  <el-card class="panel" v-if="hotel">
    <div class="title">{{ hotel.name }}</div>
    <div class="sub">{{ hotel.city }} · ⭐{{ hotel.star }}</div>
    <div class="desc">{{ hotel.address }}</div>
  </el-card>
  <el-card class="panel">
    <div class="section">房型</div>
    <el-table :data="rooms" stripe>
      <el-table-column prop="roomType" label="房型" />
      <el-table-column prop="price" label="价格" />
      <el-table-column prop="stock" label="库存" />
      <el-table-column label="操作" width="160">
        <template #default="s">
          <el-button type="primary" plain @click="openDialog(s.row)">预订</el-button>
          <el-button style="margin-left:8px" @click="addFavRoom(s.row)">收藏</el-button>
          <el-button style="margin-left:8px" @click="addCartRoom(s.row)">加入购物车</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog.visible" title="预订房型" width="420px" :close-on-click-modal="false">
    <el-form :model="dialog.form" label-width="90px">
      <el-form-item label="房型">
        <el-input v-model="dialog.form.roomType" disabled />
      </el-form-item>
      <el-form-item label="入住天数">
        <el-input-number v-model="dialog.form.nights" :min="1" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible=false">取消</el-button>
      <el-button type="primary" @click="submit">下单</el-button>
    </template>
  </el-dialog>
  <CommentSection v-if="hotel" :type="'HOTEL'" :target-id="hotel.id" />
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getHotel, getHotelRooms } from '../../api/hotel'
import { createHotelOrder } from '../../api/order'
import CommentSection from '../../components/CommentSection.vue'
import { toggleFavorite } from '../../api/favorite'
import { addCart } from '../../api/cart'

const route = useRoute()
const router = useRouter()
const hotel = ref<any>(null)
const rooms = ref<any[]>([])
const dialog = reactive({
  visible: false,
  form: { roomId: 0, roomType: '', nights: 1 }
})

onMounted(async () => {
  const id = Number(route.params.id)
  hotel.value = (await getHotel(id)).data.data
  rooms.value = (await getHotelRooms(id)).data.data
})

function openDialog(row:any){
  dialog.form.roomId = row.id
  dialog.form.roomType = row.roomType
  dialog.form.nights = 1
  dialog.visible = true
}

async function submit(){
  const token = localStorage.getItem('token')
  if (!token) { ElMessage.warning('请先登录'); router.push('/login'); return }
  await createHotelOrder(dialog.form.roomId, dialog.form.nights)
  ElMessage.success('下单成功')
  dialog.visible = false
  router.push('/order')
}

async function addFavRoom(row:any){ await toggleFavorite('HOTEL', row.id) }
async function addCartRoom(row:any){ await addCart('HOTEL', row.id, 1, { nights: 1 }) }
</script>
