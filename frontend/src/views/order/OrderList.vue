<template>
  <div class="search-card">
    <el-form :inline="true" :model="f" @submit.prevent="load">
      <el-form-item label="类型">
        <el-select v-model="f.type" placeholder="全部" style="width:160px">
          <el-option label="全部" value="" />
          <el-option label="航班" value="FLIGHT" />
          <el-option label="酒店" value="HOTEL" />
          <el-option label="景区" value="SCENIC" />
          <el-option label="用车" value="CAR" />
          <el-option label="餐厅" value="RESTAURANT" />
        </el-select>
      </el-form-item>

      <el-form-item label="状态">
        <el-select v-model="f.status" placeholder="全部" style="width:160px">
          <el-option label="全部" value="" />
          <el-option label="未支付" value="UNPAID" />
          <el-option label="已支付" value="PAID" />
          <el-option label="已取消" value="CANCELLED" />
          <el-option label="已完成" value="FINISHED" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form-item>
    </el-form>
  </div>

  <el-table :data="orders" style="width:100%;margin-top:16px" stripe @selection-change="onSelectionChange">
    <el-table-column type="selection" width="55" />
    <el-table-column prop="id" label="订单号" />
    <el-table-column prop="type" label="类型" />

    <el-table-column label="状态">
      <template #default="s">
        <OrderStatusTag :status="s.row.status" />
      </template>
    </el-table-column>

    <el-table-column prop="totalPrice" label="金额" />

    <el-table-column label="操作" width="160">
      <template #default="scope">
        <el-button v-if="scope.row.status === 'UNPAID'" type="success" @click="pay(scope.row.id)">
          支付
        </el-button>
      </template>
    </el-table-column>
  </el-table>

  <div style="margin-top:12px">
    <el-button type="primary" @click="openMergePay">合并支付</el-button>
  </div>

  <!-- ✅ 合并支付弹窗（已移动到 template 内） -->
  <el-dialog
      v-model="mergeDialog.visible"
      title="合并支付"
      width="420px"
      :close-on-click-modal="false"
  >
    <el-form label-width="90px">
      <el-form-item label="支付方式">
        <el-select v-model="mergeDialog.method" style="width:200px">
          <el-option label="支付宝" value="ALIPAY" />
          <el-option label="微信支付" value="WECHAT" />
          <el-option label="银行卡" value="CARD" />
          <el-option label="余额" value="BALANCE" />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="mergeDialog.visible = false">取消</el-button>
      <el-button type="primary" @click="submitMerge">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { listOrders, payOrder } from '../../api/order'
import OrderStatusTag from '../../components/OrderStatusTag.vue'
import { createPayment } from '../../api/payment'
import { useRouter } from 'vue-router'

const orders = ref<any[]>([])
const selected = ref<any[]>([])
const router = useRouter()
const f = reactive({ type: '', status: '' })

async function load() {
  const params: any = {}
  if (f.type) params.type = f.type
  if (f.status) params.status = f.status

  const res = await listOrders(params)
  orders.value = res.data.data
}

async function pay(id: number) {
  await payOrder(id)
  await load()
}

function openMergePay() {
  const ids = selectedIds()
  if (!ids.length) return
  mergeDialog.visible = true
}

function selectedIds() {
  return selected.value.filter(o => o.status === 'UNPAID').map(o => o.id)
}

const mergeDialog = reactive({
  visible: false,
  method: 'ALIPAY' as 'ALIPAY' | 'WECHAT' | 'CARD' | 'BALANCE'
})

async function submitMerge() {
  const ids = selectedIds()
  if (!ids.length) {
    mergeDialog.visible = false
    return
  }
  const res = await createPayment(ids, mergeDialog.method)
  const pid = res.data.data.id

  mergeDialog.visible = false
  router.push(`/payment/${pid}`)
}

function onSelectionChange(rows: any[]) {
  selected.value = rows
}

onMounted(load)
</script>
