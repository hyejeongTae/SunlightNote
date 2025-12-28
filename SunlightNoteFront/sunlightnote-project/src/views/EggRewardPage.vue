<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'

import eggEarth from '@/assets/egg/Egg_earth.png'
import eggWind from '@/assets/egg/Egg_wind.png'
import eggWater from '@/assets/egg/Egg_water.png'
import eggGrass from '@/assets/egg/Egg_grass.png'

const router = useRouter()
const store = useAppStore()

const loading = ref(true)

// 지급된 "알 타입"은 mainCharacterType이 아니라 store.egg.type 기준
const eggImage = computed(() => {
  const type = store.egg?.type || store.mainCharacterType || 'earth'

  switch (type) {
    case 'earth': return eggEarth
    case 'wind': return eggWind
    case 'water': return eggWater
    case 'grass': return eggGrass
    default: return eggEarth
  }
})

const handleConfirm = () => {
  router.push('/')
}

onMounted(async () => {
  loading.value = true
  try {
    // 이 페이지는 result=2(알 지급) 이후 진입하는 전제
    // 화면에 "지급된 알"을 정확히 띄우기 위해 최신 알을 서버에서 다시 가져옴
    await store.fetchMyEgg()
  } catch (e) {
    // 알이 없거나 서버 에러 시에도 페이지는 깨지지 않게만 처리
    console.error('알 조회 실패:', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page-container">
    <div class="content-wrapper">
      <div class="reward-card">
        <h2 class="title">축하합니다!</h2>

        <div class="egg-container">
          <img
            v-if="!loading"
            :src="eggImage"
            alt="Egg Reward"
            class="egg-image"
          />
          <div v-else class="egg-skeleton" />
          <div class="glow-effect"></div>
        </div>

        <div class="message-box">
          <p class="main-message">새로운 알을 획득했습니다!</p>
          <p class="sub-message">
            어떤 친구가 태어날까요?<br />
            꾸준한 기록으로 알을 부화시켜보세요.
          </p>
        </div>

        <button @click="handleConfirm" class="confirm-button">
          확인
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-container {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--background) 0%, var(--muted) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
}

.content-wrapper {
  width: 100%;
  max-width: 24rem;
}

.reward-card {
  background-color: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 1.5rem;
  padding: 2.5rem 2rem;
  text-align: center;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.title {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--primary);
  margin-bottom: 2rem;
}

.egg-container {
  position: relative;
  width: 200px;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 2rem;
}

.egg-image {
  width: 100%;
  height: auto;
  z-index: 2;
  animation: float 3s ease-in-out infinite;
}

.egg-skeleton {
  width: 200px;
  height: 200px;
  border-radius: 1rem;
  background: rgba(0, 0, 0, 0.06);
  z-index: 2;
  animation: skeleton 1.2s ease-in-out infinite;
}

.glow-effect {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 160px;
  height: 160px;
  background: radial-gradient(circle, rgba(255, 215, 0, 0.4) 0%, rgba(255, 215, 0, 0) 70%);
  border-radius: 50%;
  z-index: 1;
  animation: pulse 2s ease-in-out infinite;
}

.message-box {
  margin-bottom: 2rem;
}

.main-message {
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--foreground);
  margin-bottom: 0.5rem;
}

.sub-message {
  font-size: 0.9rem;
  color: var(--muted-foreground);
  line-height: 1.5;
}

.confirm-button {
  background-color: var(--primary);
  color: var(--primary-foreground);
  border: none;
  border-radius: 1rem;
  padding: 1rem 3rem;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.confirm-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 8px rgba(0, 0, 0, 0.15);
}

.confirm-button:active {
  transform: translateY(0);
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.2); opacity: 0.8; }
}

@keyframes skeleton {
  0% { opacity: 0.55; }
  50% { opacity: 0.9; }
  100% { opacity: 0.55; }
}
</style>
