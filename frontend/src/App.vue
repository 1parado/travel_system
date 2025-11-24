<template>
  <el-container class="layout">
    <AppTopNav />
    <el-main class="main">
      <div class="container">
        <router-view />
      </div>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import AppTopNav from './components/AppTopNav.vue'
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f7f8fa;
  display: flex;
  flex-direction: column;
}

/* Header */
.header {}

.main {
  padding: 24px;
}
</style>

import '@/assets/css/global.css'
