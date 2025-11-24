<template>
  <header class="topnav">
    <div class="container nav-wrap">
      <div class="brand">轻旅行</div>
      <nav class="nav">
        <router-link to="/flight">航班</router-link>
        <router-link to="/hotel">酒店</router-link>
        <router-link to="/scenic">景区</router-link>
        <router-link to="/car">用车</router-link>
        <router-link to="/restaurant">餐厅</router-link>
        <router-link to="/community">社区</router-link>
        <router-link to="/membership">会员</router-link>
        <router-link to="/assistant">客服</router-link>
        <router-link to="/cart">购物车</router-link>
        <router-link to="/order">订单</router-link>
        <router-link to="/map">地图</router-link>
        <router-link v-if="!isAuthenticated" to="/login">登录</router-link>
        <span v-else class="user-info">{{ currentUser?.username }}</span>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useAuthStore } from '../store/auth'
import { storeToRefs } from 'pinia'

const auth = useAuthStore()
const { isAuthenticated, currentUser } = storeToRefs(auth)
</script>

<style scoped>
.topnav{ position:sticky; top:0; z-index:10; background:#fff; border-bottom:1px solid #ebeef5 }
.nav-wrap{ display:flex; align-items:center; justify-content:space-between; height:64px }
.brand{ font-weight:700; font-size:18px }
.nav a{ margin-left:16px; color:#606266; text-decoration:none }
.nav a.router-link-active{ color:#409eff }
.user-info{ margin-left:16px; color:#606266; line-height: 1 }
</style>
