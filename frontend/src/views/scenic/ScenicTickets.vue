<template>
  <el-card class="panel">
    <div class="section">门票</div>
    <el-table :data="tickets" stripe>
      <el-table-column prop="ticketName" label="名称" />
      <el-table-column prop="price" label="价格" />
      <el-table-column prop="stock" label="库存" />
      <el-table-column label="操作" width="160">
        <template #default="s">
          <el-button type="primary" plain @click="openDialog(s.row)">购买</el-button>
          <el-button style="margin-left:8px" @click="addFav(s.row)">收藏</el-button>
          <el-button style="margin-left:8px" @click="addCartItem(s.row)">加入购物车</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog.visible" title="购买门票" width="420px" :close-on-click-modal="false">
    <el-form :model="dialog.form" label-width="90px">
      <el-form-item label="门票">
        <el-input v-model="dialog.form.ticketName" disabled />
      </el-form-item>
      <el-form-item label="数量">
        <el-input-number v-model="dialog.form.quantity" :min="1" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible=false">取消</el-button>
      <el-button type="primary" @click="submit">下单</el-button>
    </template>
  </el-dialog>
  <CommentSection :type="'SCENIC'" :target-id="Number(route.params.id)" />
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listTickets } from '../../api/scenic'
import { createScenicOrder } from '../../api/order'
import CommentSection from '../../components/CommentSection.vue'
import { toggleFavorite } from '../../api/favorite'
import { addCart } from '../../api/cart'

const route = useRoute()
const router = useRouter()
const tickets = ref<any[]>([])
const dialog = reactive({ visible: false, form: { ticketId: 0, ticketName: '', quantity: 1 } })

onMounted(async () => { tickets.value = (await listTickets(Number(route.params.id))).data.data })

function openDialog(row:any){
  dialog.form.ticketId = row.id
  dialog.form.ticketName = row.ticketName
  dialog.form.quantity = 1
  dialog.visible = true
}

async function submit(){
  const token = localStorage.getItem('token')
  if (!token) { ElMessage.warning('请先登录'); router.push('/login'); return }
  await createScenicOrder(dialog.form.ticketId, dialog.form.quantity)
  ElMessage.success('下单成功')
  dialog.visible = false
  router.push('/order')
}

async function addFav(row:any){ await toggleFavorite('SCENIC', row.id) }
async function addCartItem(row:any){ await addCart('SCENIC', row.id, 1) }
</script>
