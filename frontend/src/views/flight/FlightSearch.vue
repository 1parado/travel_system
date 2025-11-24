<template>
  <div class="flight-search-container">
    <!-- 毛玻璃搜索卡片 -->
    <div class="search-card-glass">
      <el-form :inline="true" :model="query" @submit.prevent="search" class="search-form">
        <el-form-item label="出发地">
          <el-input v-model="query.from" placeholder="如 SHA" clearable />
        </el-form-item>
        <el-form-item label="目的地">
          <el-input v-model="query.to" placeholder="如 BJS" clearable />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
              v-model="query.date"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="query.sort" placeholder="排序字段" style="width: 120px">
            <el-option label="起飞时间" value="departTime" />
            <el-option label="价格最低" value="price" />
          </el-select>
          <el-select v-model="query.order" style="width: 100px; margin-left: 8px">
            <el-option label="↑ 升序" value="asc" />
            <el-option label="↓ 降序" value="desc" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" round @click="search">
            <el-icon style="margin-right: 8px"><Search /></el-icon>
            搜索航班
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 美化后的表格 -->
    <el-table
        :data="flights"
        v-loading="loading"
        stripe
        style="margin-top: 32px; border-radius: 16px; overflow: hidden; box-shadow: 0 8px 32px rgba(0,0,0,0.08)"
    >
      <el-table-column prop="flightNo" label="航班号" width="120" />
      <el-table-column prop="airline" label="航司" width="100" />
      <el-table-column prop="departCity" label="出发地" width="100" />
      <el-table-column prop="arriveCity" label="目的地" width="100" />
      <el-table-column prop="departTime" label="起飞时间" width="140" />
      <el-table-column prop="arriveTime" label="到达时间" width="140" />
      <el-table-column prop="price" label="价格" width="120" class-name="price-cell" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="goDetail(scope.row.id)">详情</el-button>
        </template>
      </el-table-column>

      <!-- 空状态美化 -->
      <template #empty>
        <div class="empty-state">
          <img src="https://cdn.jsdelivr.net/gh/xunlu1618/img/no-flight.svg" alt="无航班" width="160">
          <p>暂无航班，换个日期试试吧～</p>
        </div>
      </template>
    </el-table>

    <!-- 分页居中 -->
    <div class="pager">
      <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="query.size"
          :current-page="query.page"
          @current-change="p => { query.page = p; search() }"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { listFlights } from '../../api/flight'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const flights = ref<any[]>([])
const total = ref(0)
const loading = ref(false)

const query = reactive({
  from: 'SHA',
  to: 'BJS',
  date: '',
  page: 1,
  size: 10,
  sort: 'departTime' as string,
  order: 'asc' as 'asc' | 'desc'
})

async function search() {
  loading.value = true
  try {
    const res = await listFlights({
      from: query.from,
      to: query.to,
      date: query.date,
      page: query.page,
      size: query.size,
      sort: query.sort,
      order: query.order
    })
    flights.value = res.data.data.items
    total.value = res.data.data.total
  } finally {
    loading.value = false
  }
}

function goDetail(id: number) {
  router.push(`/flight/${id}`)
}

onMounted(() => {
  if (!query.date) {
    const d = new Date()
    const pad = (n: number) => String(n).padStart(2, '0')
    query.date = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
  }
  search()
})
</script>

<style scoped>
.flight-search-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 20px;
}

/* 毛玻璃搜索卡片 */
.search-card-glass {
  background: rgba(255, 255, 255, 0.35);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 24px;
  padding: 32px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

/* 输入框高度统一、圆角 */
.el-input__inner,
.el-select .el-input__inner,
.el-date-editor.el-input {
  height: 48px !important;
  border-radius: 12px !important;
}

/* 主按钮渐变 + 悬停动画 */
.el-button--primary {
  border-radius: 50px !important;
  padding: 12px 40px !important;
  background: linear-gradient(90deg, #667eea, #764ba2) !important;
  border: none !important;
  font-weight: 600;
}
.el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
}

/* 表格头部渐变 */
.el-table th.el-table__cell {
  background: linear-gradient(90deg, #667eea, #764ba2) !important;
  color: white !important;
  font-weight: 600;
}

/* 价格高亮 */
.price-cell {
  color: #ff4757;
  font-weight: bold;
  font-size: 18px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #999;
}
.empty-state p {
  margin-top: 20px;
  font-size: 16px;
}

/* 分页居中 */
.pager {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
</style>