<template>
  <el-tag :type="type" effect="light">{{ text }}</el-tag>
</template>
<script setup lang="ts">
const props = defineProps<{ status: string }>()
const map: Record<string,{t:string;v:string}> = {
  UNPAID:{t:'warning',v:'未支付'},
  PAID:{t:'success',v:'已支付'},
  CANCELLED:{t:'info',v:'已取消'},
  FINISHED:{t:'success',v:'已完成'}
}
const type = map[props.status]?.t || 'info'
const text = map[props.status]?.v || props.status
</script>

