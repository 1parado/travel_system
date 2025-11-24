import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './styles/theme.css'
import router from './router'
import App from './App.vue'
import { useAuthStore } from './store/auth'

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)

// Initialize auth store
const authStore = useAuthStore()
authStore.initAuth()

app.use(ElementPlus)
app.use(router)
app.mount('#app')
