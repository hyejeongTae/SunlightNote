import './assets/index.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'

import App from './App.vue'
import router from './router'

const app = createApp(App)

// localStorage 오류에 대한 graceful handling (DevTools 충돌 방지)
if (typeof window !== 'undefined') {
  const originalLocalStorage = window.localStorage
  
  // localStorage 접근을 안전하게 래핑
  const safeStorage = {
    getItem(key) {
      try {
        return originalLocalStorage.getItem(key)
      } catch (e) {
        console.warn(`localStorage.getItem(${key}) failed:`, e.message)
        return null
      }
    },
    setItem(key, value) {
      try {
        return originalLocalStorage.setItem(key, value)
      } catch (e) {
        console.warn(`localStorage.setItem(${key}) failed:`, e.message)
      }
    },
    removeItem(key) {
      try {
        return originalLocalStorage.removeItem(key)
      } catch (e) {
        console.warn(`localStorage.removeItem(${key}) failed:`, e.message)
      }
    },
    clear() {
      try {
        return originalLocalStorage.clear()
      } catch (e) {
        console.warn(`localStorage.clear() failed:`, e.message)
      }
    },
    get length() {
      try {
        return originalLocalStorage.length
      } catch (e) {
        console.warn(`localStorage.length failed:`, e.message)
        return 0
      }
    },
    key(index) {
      try {
        return originalLocalStorage.key(index)
      } catch (e) {
        console.warn(`localStorage.key(${index}) failed:`, e.message)
        return null
      }
    }
  }

  // 안전한 localStorage로 교체
  Object.defineProperty(window, 'localStorage', {
    value: safeStorage,
    writable: false
  })
}

// Vue 앱 전역 에러 핸들러 (필수 오류만 표시)
app.config.errorHandler = (err, instance, info) => {
  // localStorage 오류는 이미 위에서 처리됨
  if (err.message && err.message.includes('Access to storage is not allowed')) {
    return // 조용히 무시
  }
  
  // 다른 실제 Vue 오류는 표시
  console.error('Vue Error:', err, info)
}

const pinia = createPinia()

// Pinia persistence 플러그인도 안전하게 사용
try {
  pinia.use(piniaPluginPersistedstate)
} catch (e) {
  console.warn('Pinia persistedstate plugin failed:', e.message)
}

app.use(pinia)
app.use(router)

app.mount('#app')
