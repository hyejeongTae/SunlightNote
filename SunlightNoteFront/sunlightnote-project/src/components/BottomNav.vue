<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import home from '@/assets/icons/icon_svg/home.svg'
import walkFlower from '@/assets/icons/icon_svg/flower.svg'
import calendar from '@/assets/icons/icon_svg/calendar.svg'
import dailyLogBefore from '@/assets/icons/icon_svg/file-edit.svg'
import dailyLogAfter from '@/assets/icons/icon_svg/file-complete.svg'
import recommend from '@/assets/icons/icon_svg/lightbulb-2.svg'

const router = useRouter()
const route = useRoute()
const store = useAppStore()

const navItems = computed(() => [
  { id: 'walk', icon: walkFlower, label: '산책 출발' },
  { id: 'weekly', icon: calendar, label: '일주일 기록 보기' },
  { id: 'home', icon: home, label: '홈' },
  { id: 'daily', icon: store.hasDailyLogToday ? dailyLogAfter : dailyLogBefore, label: '오늘 데일리 로그', routeName: store.hasDailyLogToday ? 'dailyToday' : 'daily' },
  { id: 'hobby', icon: recommend, label: '취미 추천' }
])

const currentPage = computed(() => route.name)

const handleNavigate = (pageId) => {
  if (store.isWalking && pageId !== 'walk') {
    alert('산책 중에는 다른 페이지로 이동할 수 없습니다')
    return
  }
  
  const item = navItems.value.find(i => i.id === pageId)
  const targetRoute = item?.routeName || pageId
  
  router.push({ name: targetRoute })
}
</script>

<template>
  <div class="bottom-nav">
    <div class="bottom-nav-container">
      <button
        v-for="item in navItems"
        :key="item.id"
        @click="handleNavigate(item.id)"
        :class="['nav-item', { 'disabled': store.isWalking && item.id !== 'walk' }]"
        :disabled="store.isWalking && item.id !== 'walk'" :id="'nav-btn-' + item.id"
      >
        <div :class="['icon-wrapper', { 'active': item.id === currentPage }]">
          <img :src="item.icon" :alt="item.label" 
          :class="['icon', { 'icon-daily': item.id === 'daily', 'icon-hobby': item.id === 'hobby' }]" />
        </div>

        

      </button>
    </div>
  </div>
</template>

<style scoped>
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  bottom: 0;
  right: 0;
  width: min(420px, 100vw);
  background-color: #C18A74;
  z-index: 1000;
  padding-bottom: env(safe-area-inset-bottom);
}

.bottom-nav-container {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 70px;
  max-width: 28rem;
  margin: 0 auto;
  padding: 0 1rem;
  padding-bottom: 45px;
  
  transform: translateY(0px);
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
}

.nav-item.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.icon-wrapper {
  width: 3rem;
  height: 3rem;
  border-radius: 50%;

  display: flex;
  align-items: center;
  justify-content: center;

  /* glass base */
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.25),
    rgba(255, 255, 255, 0.1)
  );
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  /* border: 1px solid rgba(255, 255, 255, 0.25); */
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.12),
    inset 0 1px 1px rgba(255, 255, 255, 0.35);

  transition:
    background 150ms,
    box-shadow 150ms,
    transform 150ms;
  
  transform: translateY(22px);
}

.icon-wrapper.active {
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.4),
    rgba(255, 255, 255, 0.2)
  );
  box-shadow:
    0 6px 16px rgba(0, 0, 0, 0.18),
    inset 0 1px 1px rgba(255, 255, 255, 0.45);
}

.icon-wrapper:active {
  transform: scale(0.94);
}


.icon {
  width: 60%;
  height: 60%;
  object-fit: contain;
}

.icon-daily {
  object-fit: contain;
  transform: translate(2px, 1px);
}

/* .icon-hobby {
  width: 100px;
  height: 100px;
  object-fit: contain;
} */

</style>
