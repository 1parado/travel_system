<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <div class="title">登录</div>
      <el-form :model="form" @submit.prevent="onSubmit">
        <el-form-item label="用户名"><el-input v-model="form.username" placeholder="请输入用户名" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" placeholder="请输入密码" /></el-form-item>
        <el-form-item><el-button type="primary" style="width:100%" @click="onSubmit">登录</el-button></el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../store/auth'

const form = reactive({ username: '', password: '' })
const router = useRouter()
const auth = useAuthStore()

async function onSubmit() {
  await auth.login(form.username, form.password)
  router.push('/flight')
}
</script>
<style scoped>
.login-wrap{ display:flex; align-items:center; justify-content:center; min-height:60vh }
.login-card{ width:420px; border-radius:12px }
.title{ font-size:18px; font-weight:600; margin-bottom:12px }
</style>
