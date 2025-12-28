<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { characterIdToSlotId } from '@/constants/characterMap'

import eggEarth from '@/assets/egg/Egg_earth.png'
import eggWind from '@/assets/egg/Egg_wind.png'
import eggWater from '@/assets/egg/Egg_water.png'
import eggGrass from '@/assets/egg/Egg_grass.png'

// Earth
import earthGran from '@/assets/character/earth/earth_Gran.png'
import earthBear from '@/assets/character/earth/earth_bear.png'
import earthElephant from '@/assets/character/earth/earth_elephant.png'
import earthRabbit from '@/assets/character/earth/earth_rabbit.png'

// Grass
import grassRuru from '@/assets/character/grass/grass_Ruru.png'
import grassCat from '@/assets/character/grass/grass_cat.png'
import grassDog from '@/assets/character/grass/grass_dog.png'
import grassRacoon from '@/assets/character/grass/grass_racoon.png'

// Water
import waterMiru from '@/assets/character/water/water_Miru.png'
import waterCrab from '@/assets/character/water/water_crab.png'
import waterJellyfish from '@/assets/character/water/water_jellyfish.png'
import waterShellfish from '@/assets/character/water/water_shellfish.png'

// Wind
import windLiv from '@/assets/character/wind/wind_Liv.png'
import windChick from '@/assets/character/wind/wind_chick.png'
import windMagpie from '@/assets/character/wind/wind_magpie.png'
import windSparrow from '@/assets/character/wind/wind_sparrow.png'

const router = useRouter()
const store = useAppStore()

const isHatched = ref(false)
const loading = ref(true)

// slotId -> image 매핑
const slotIdToImage = {
  earth_gran: earthGran,
  earth_bear: earthBear,
  earth_elephant: earthElephant,
  earth_rabbit: earthRabbit,

  grass_ruru: grassRuru,
  grass_cat: grassCat,
  grass_dog: grassDog,
  grass_racoon: grassRacoon,

  water_miru: waterMiru,
  water_crab: waterCrab,
  water_jellyfish: waterJellyfish,
  water_shellfish: waterShellfish,

  wind_liv: windLiv,
  wind_chick: windChick,
  wind_magpie: windMagpie,
  wind_sparrow: windSparrow
}

// 서버 기준: egg.type로 알 이미지 결정 (mainCharacterType 아님)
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

// 서버 기준: egg.hatchedCharacterId로 부화 캐릭터 결정 (랜덤 X)
const hatchedCharacterImage = computed(() => {
  const characterId = store.egg?.hatchedCharacterId
  if (!characterId) return null

  const slotIdRaw = characterIdToSlotId?.[characterId]
  const slotId = store.normalizeCharacterId(slotIdRaw)
  if (!slotId) return null

  return slotIdToImage[slotId] || null
})

const canShowHatched = computed(() => isHatched.value && !!hatchedCharacterImage.value)

const handleConfirm = () => {
  router.push('/')
}

onMounted(async () => {
  loading.value = true
  try {
    // 이 페이지는 result=1 또는 3(부화) 이후 진입하는 전제
    // 화면 표시용으로 최신 egg를 서버에서 다시 가져옴
    await store.fetchMyEgg()
  } catch (e) {
    console.error('알 조회 실패:', e)
  } finally {
    loading.value = false
  }

  // 연출용 딜레이 (서버 데이터는 이미 준비되어 있어야 함)
  setTimeout(() => {
    isHatched.value = true
  }, 2000)
})
</script>

<template>
  <div class="page-container">
    <div class="content-wrapper">
      <div class="reward-card">
        <h2 class="title">
          {{ isHatched ? '축하합니다!' : '알이 부화하고 있어요!' }}
        </h2>

        <div class="display-container">
          <!-- 알 상태 -->
          <div v-if="!isHatched" class="egg-wrapper shaking">
            <div v-if="loading" class="egg-skeleton" />
            <img v-else :src="eggImage" alt="Egg" class="egg-image" />
            <div class="glow-effect"></div>
          </div>

          <!-- 부화 후 캐릭터 상태 -->
          <div v-else class="character-wrapper pop-in">
            <div v-if="!canShowHatched" class="character-skeleton" />
            <img
              v-else
              :src="hatchedCharacterImage"
              alt="Hatched Character"
              class="character-image"
            />
            <div class="sparkle-effect"></div>
          </div>
        </div>

        <div class="message-box">
          <template v-if="!isHatched">
            <p class="main-message">두근두근...</p>
            <p class="sub-message">어떤 친구가 태어날까요?</p>
          </template>
          <template v-else>
            <p class="main-message">앞으로를 함께할 새로운 친구가 태어났어요!</p>
            <p class="sub-message">일주일 간 함께 즐거운 추억을 만들어보세요.</p>
          </template>
        </div>

        <button v-if="isHatched" @click="handleConfirm" class="confirm-button">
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
  min-height: 400px;
}

.title {
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--primary);
  margin-bottom: 2rem;
}

.display-container {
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
}

.character-image {
  width: 100%;
  max-height: 180px;
  object-fit: contain;
  z-index: 2;
  filter: drop-shadow(0 10px 15px rgba(0,0,0,0.1));
}

.egg-skeleton,
.character-skeleton {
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
  min-height: 80px;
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
  animation: fadeIn 0.5s ease-out;
}

.confirm-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 8px rgba(0, 0, 0, 0.15);
}

.confirm-button:active {
  transform: translateY(0);
}

/* Animations */
@keyframes shake {
  0% { transform: rotate(0deg); }
  25% { transform: rotate(5deg); }
  50% { transform: rotate(0deg); }
  75% { transform: rotate(-5deg); }
  100% { transform: rotate(0deg); }
}

.shaking .egg-image {
  animation: shake 0.5s ease-in-out infinite;
}

@keyframes popIn {
  0% { transform: scale(0); opacity: 0; }
  60% { transform: scale(1.1); opacity: 1; }
  100% { transform: scale(1); opacity: 1; }
}

.pop-in {
  animation: popIn 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.2); opacity: 0.8; }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes skeleton {
  0% { opacity: 0.55; }
  50% { opacity: 0.9; }
  100% { opacity: 0.55; }
}
</style>
