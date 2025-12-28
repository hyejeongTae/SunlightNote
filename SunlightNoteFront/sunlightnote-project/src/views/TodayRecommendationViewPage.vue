<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'
import { typeColors, characterMessages } from '@/constants/recommendations'
import { getAllTodayRecommendations, getRecommendationsByDate } from '@/api/recommend'

import BookRecommendView from '@/views/recommend/BookRecommendView.vue'
import CafeRecommendView from '@/views/recommend/CafeRecommendView.vue'
import TrailRecommendView from '@/views/recommend/TrailRecommendView.vue'
import RecipeRecommendView from '@/views/recommend/RecipeRecommendView.vue'

// 메인 캐릭터 이미지들
import windLiv from '@/assets/character/wind/wind_Liv.png'
import windChick from '@/assets/character/wind/wind_chick.png'
import windMagpie from '@/assets/character/wind/wind_magpie.png'
import windSparrow from '@/assets/character/wind/wind_sparrow.png'

import waterMiru from '@/assets/character/water/water_Miru.png'
import waterCrab from '@/assets/character/water/water_crab.png'
import waterJellyfish from '@/assets/character/water/water_jellyfish.png'
import waterShellfish from '@/assets/character/water/water_shellfish.png'

import grassRuru from '@/assets/character/grass/grass_Ruru.png'
import grassCat from '@/assets/character/grass/grass_cat.png'
import grassDog from '@/assets/character/grass/grass_dog.png'
import grassRacoon from '@/assets/character/grass/grass_racoon.png'

import earthGran from '@/assets/character/earth/earth_Gran.png'
import earthBear from '@/assets/character/earth/earth_bear.png'
import earthElephant from '@/assets/character/earth/earth_elephant.png'
import earthRabbit from '@/assets/character/earth/earth_rabbit.png'

const router = useRouter()
const route = useRoute()
const store = useAppStore()

const recommendations = ref([])
const isLoading = ref(false)
const errorMsg = ref('')

const getCurrentLocation = () => {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('Geolocation is not supported'))
      return
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        resolve({
          lat: pos.coords.latitude,
          lng: pos.coords.longitude
        })
      },
      (err) => {
        console.warn('Geolocation failed, handling error or using default?', err)
        // reject(err) // 에러로 처리하거나, 기본값(null)으로 진행
        resolve({ lat: 37.5665, lng: 126.9780 }) // 실패 시 서울시청 좌표 기본값 사용
      }
    )
  })
}

const fetchRecommendations = async () => {
  isLoading.value = true
  errorMsg.value = ''
  try {
    console.log('[reco] fetchRecommendations start', { token: localStorage.getItem('accessToken'), userId: store.userId })
    // 인증 정보가 아직 로드되지 않았으면 서버에서 사용자 정보를 가져와 인증 상태를 확정
    // (로그인 직후 race condition 방지)
    if (!store.userId) {
      try {
        await store.fetchMe({ skipAuthRedirect: true })
        console.log('[reco] fetchMe() after pre-check, store.userId=', store.userId)
      } catch (e) {
        // silent fail — 이후 호출에서 에러 처리됨
        console.warn('fetchMe() during recommendations pre-check failed', e)
      }
    }
    const date = route.query.date
    let coords = { lat: 37.5665, lng: 126.9780 } // 기본값

    // 오늘 날짜인 경우에만 위치 정보 가져오기 (과거 내역은 이미 저장된 추천을 불러오므로 불필요할 수 있지만, API가 요구하면 보냄)
    // getAllTodayRecommendations는 위치가 필요함.
    if (!date) {
        try {
            coords = await getCurrentLocation()
        } catch (e) {
            console.warn("Using default location due to error", e)
        }
    }

    console.log('[reco] calling recommendation API', { date })
    const res = date
      ? await getRecommendationsByDate(date)
      : await getAllTodayRecommendations({ lat: coords.lat, lng: coords.lng })
    console.log('[reco] recommendation API response received', res?.status)

    recommendations.value = Array.isArray(res.data) ? res.data : []
    console.log('[reco] assigned recommendations.length=', recommendations.value?.length, 'sample=', recommendations.value?.slice(0,3))
    if (!Array.isArray(res.data) || recommendations.value.length === 0) {
      console.warn('[reco] recommendation data empty or not array', res?.data)
      errorMsg.value = '추천 데이터가 없습니다.'
    }
  } catch (e) {
    recommendations.value = []
    errorMsg.value = e?.response?.data?.message || '추천을 불러오지 못했어요.'
  } finally {
    isLoading.value = false
  }
}

onMounted(fetchRecommendations)

watch(
  () => route.query.date,
  () => {
    fetchRecommendations()
  }
)

const characterImageMap = {
  wind_liv: windLiv,
  wind_chick: windChick,
  wind_magpie: windMagpie,
  wind_sparrow: windSparrow,

  water_miru: waterMiru,
  water_crab: waterCrab,
  water_jellyfish: waterJellyfish,
  water_shellfish: waterShellfish,

  grass_ruru: grassRuru,
  grass_cat: grassCat,
  grass_dog: grassDog,
  grass_racoon: grassRacoon,

  earth_gran: earthGran,
  earth_bear: earthBear,
  earth_elephant: earthElephant,
  earth_rabbit: earthRabbit
}

const normalizeId = (v) => {
  if (!v) return ''
  return typeof store.normalizeCharacterId === 'function'
    ? store.normalizeCharacterId(v)
    : String(v).trim().toLowerCase()
}

/* 고정 랜덤 유틸 */
const hash32 = (str) => {
  let h = 2166136261
  for (let i = 0; i < str.length; i++) {
    h ^= str.charCodeAt(i)
    h = Math.imul(h, 16777619)
  }
  return h >>> 0
}

const pickBySeed = (arr, seedStr) => {
  if (!arr || arr.length === 0) return null
  const idx = hash32(seedStr) % arr.length
  return arr[idx]
}

/* 메인 타입 / 화면 타입 */
const mainType = computed(() => store.mainCharacterType)

// 화면에서만 바뀌는 타입(임시 전환)
const viewType = ref(mainType.value)

// 메인 타입이 바뀌면 화면도 메인으로 리셋
watch(mainType, (newVal) => {
  viewType.value = newVal
})

const toViewType = (ct) => {
  if (!ct) return ''
  const s = String(ct).trim()
  // "WIND", "CharacterType.WIND", "wind" 모두 wind로
  const last = s.includes('.') ? s.split('.').pop() : s
  return last.toLowerCase()
}

const availableRecoTypes = computed(() => {
  const set = new Set()
  for (const r of recommendations.value) {
    const t = toViewType(r.characterType)
    if (t) set.add(t)
  }
  return set
})

const currentData = computed(() => {
  return recommendations.value.find((item) => toViewType(item.characterType) === viewType.value) || null
})

/* 날짜 */
const pad2 = (n) => String(n).padStart(2, '0')
const toLocalDateStr = (d) => `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`

const targetDate = computed(() => {
  return route.query.date || toLocalDateStr(new Date())
})
const formattedDate = computed(() => targetDate.value.replace(/-/g, '.'))
const dateKey = computed(() => targetDate.value)

/* 화면에 보여줄 캐릭터(메인/랜덤 분기)
   - 메인추천: 메인캐릭터 고정
   - 나머지 타입: 보유 캐릭터 중 해당 타입 랜덤(날짜+타입 기준 고정)*/
const ownedIdsByType = computed(() => {
  const t = viewType.value
  return (store.ownedCharacters || [])
    .map(normalizeId)
    .filter((id) => id.startsWith(`${t}_`))
})

const displayCharacterId = computed(() => {
  // 메인 추천이면 메인 캐릭터 고정
  if (viewType.value === mainType.value) return normalizeId(store.mainCharacterId)

  // 다른 타입이면 해당 타입 보유 캐릭터 중 랜덤 1개(고정 시드)
  const seed = `${store.userId ?? 'u'}|${dateKey.value}|${viewType.value}`
  const picked = pickBySeed(ownedIdsByType.value, seed)

  // 혹시 해당 타입 보유가 없으면 메인으로
  return picked ?? normalizeId(store.mainCharacterId)
})

const displayImg = computed(() => {
  const id = displayCharacterId.value
  return id ? (characterImageMap[id] ?? null) : null
})

/* 색상(현재 화면 타입 기준) */
const currentColor = computed(() => typeColors[viewType.value] || '#DDE2E8')

const wrapperBg = computed(() => {
  const c = typeColors[viewType.value]
  return c ? `${c}40` : 'var(--card)'
})

const currentView = computed(() => {
  switch (viewType.value) {
    case 'wind': return BookRecommendView
    case 'water': return CafeRecommendView
    case 'grass': return TrailRecommendView
    case 'earth': return RecipeRecommendView
    default: return BookRecommendView
  }
})

const getTitle = () => {
  switch (viewType.value) {
    case 'wind': return '오늘의 책 추천'
    case 'water': return '오늘의 카페 추천'
    case 'grass': return '산책로 추천'
    case 'earth': return '오늘의 레시피'
    default: return '오늘의 추천'
  }
}

/* 타입 버튼 활성화(보유 타입만) */
const availableTypes = ['wind', 'water', 'grass', 'earth']

// 보유 타입 집합(메인 타입은 항상 보유 처리)
const ownedTypes = computed(() => {
  const set = new Set()
  set.add(mainType.value)

  for (const charId of (store.ownedCharacters || [])) {
    const norm = normalizeId(charId)
    const type = norm.split('_')[0]
    if (type) set.add(type)
  }
  return set
})

const isTypeAvailable = (type) => {
  return isTypeOwned(type) && availableRecoTypes.value.has(type)
}

const isTypeOwned = (type) => ownedTypes.value.has(type)

// 다른 3개 타입(버튼으로 보여줄 후보)
const otherTypes = computed(() =>
  availableTypes.filter((t) => t !== mainType.value && isTypeAvailable(t))
)

const typeName = (type) => {
  return type === 'wind' ? '바람'
    : type === 'water' ? '물'
    : type === 'grass' ? '풀'
    : '흙'
}

const currentCharacterName = computed(() => typeName(viewType.value))

const changeViewType = (type) => {
  if (!isTypeOwned(type)) return
  viewType.value = type
}

const resetToMain = () => {
  viewType.value = mainType.value
}

const chipIcon = (type) => {
  return type === 'water' ? '☕'
    : type === 'earth' ? '🍳'
    : type === 'grass' ? '🚶'
    : '📚'
}

const chipLabel = (type) => {
  return type === 'water' ? '카페는 어때?'
    : type === 'earth' ? '요리는 어때?'
    : type === 'grass' ? '산책은 어때?'
    : '책은 어때?'
}

/* 스크롤/뒤로가기 */
const scrollAreaRef = ref(null)

const handleBack = () => {
  // 메인 타입이 아닌 화면이면: 메인 추천으로만 돌아가기
  if (viewType.value !== mainType.value) {
    viewType.value = mainType.value

    requestAnimationFrame(() => {
      if (scrollAreaRef.value) scrollAreaRef.value.scrollTop = 0
    })
    return
  }

  // 이미 메인 타입 화면이면: 진짜 이전 페이지로
  router.back()
}

const backButtonText = computed(() => {
  return viewType.value !== mainType.value
    ? '메인추천으로 돌아가기'
    : '돌아가기'
})

</script>

<template>
  <div class="page-container">
    <div class="scroll-area" ref="scrollAreaRef">
      <div class="content">
        <div class="date-header">
          {{ formattedDate }}
        </div>

        <div v-if="isLoading || errorMsg || !currentData" class="modal-overlay">
          <div class="modal-card">
            <template v-if="isLoading">
              <div class="loading-text">불러오는 중...</div>
              <div class="loading-spinner"></div>
            </template>

            <template v-else-if="errorMsg">
              <p>{{ errorMsg }}</p>
              <button @click="router.back()" class="modal-confirm-btn">확인</button>
            </template>

            <template v-else >
              <div class="info-modal">추천은 기록을 바탕으로 만들어져요!<br>
              먼저 오늘의 기록을 작성해 주세요</div>
              <button @click="router.push('/daily')" class="modal-confirm-btn">오늘 기록 작성하기</button>
            </template>
          </div>
        </div>


        <template v-else>
          <div class="header">
            <!-- <div class="character-image">
              <div
                class="character-circle"
              :style="{ backgroundColor: wrapperBg }"
            >
              <img
                v-if="displayImg"
                :src="displayImg"
                alt="캐릭터"
                class="main-character-img"
              />
              <span v-else class="placeholder">캐릭터</span>
            </div>
          </div> -->

            <h2>{{ getTitle() }}</h2>

            <!-- <p>
              <span :style="{ color: currentColor, fontWeight: 'bold' }">
                {{ currentCharacterName }}
              </span>
              타입을 위한 맞춤 정보에요!
            </p> -->
          </div>

          <!-- Dynamic Recommendation Component -->
          <component :is="currentView" :data="currentData" />

          <div class="comment-section">
            <div
              class="character-avatar"
              :style="{ backgroundColor: `${currentColor}40` }"
            >
              <img
                v-if="displayImg"
                :src="displayImg"
                alt="캐릭터"
                class="main-character-img-comment"
              />
              <span v-else class="placeholder">캐릭터</span>
            </div>
            <div
              class="comment-bubble"
              :style="{ backgroundColor: `${currentColor}20` }"
            >
              <p>{{ currentData?.recommendationComment || characterMessages[viewType] }}</p>
            </div>
          </div>

          <div class="switcher-wrap">
            <div class="switcher">
              <!-- 다른 3개 타입만(보유 타입만 노출) -->
              <button
                v-for="type in otherTypes"
                :key="type"
                class="switcher-chip"
                :class="{ active: viewType === type, disabled: !isTypeAvailable(type) }"
                :style="{ '--c': typeColors[type] }"
                @click="isTypeAvailable(type) && changeViewType(type)"
                :disabled="!isTypeAvailable(type)"
              >
                <span class="chip-icon">{{ chipIcon(type) }}</span>
                <span class="chip-text">{{ chipLabel(type) }}</span>
              </button>
            </div>
          </div>

          <button v-if="viewType !== mainType" @click="handleBack" class="back-btn">
            {{ backButtonText }}
          </button>
        </template>
      </div>
    </div>

    <div class="ad-banner">
      <p>광고란</p>
    </div>

    <BottomNav />
  </div>
</template>

<style scoped>
.page-container {
  min-height: 100vh;
  background-color: var(--background);
  padding-bottom: 123px;
}

.scroll-area {
  max-width: 28rem;
  margin: 0 auto;
  overflow-y: auto;
  max-height: calc(100vh - 123px);
}

.content {
  padding: 45px 1rem 1rem;
}

.date-header {
  text-align: center;
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--muted-foreground);
  margin-bottom: 2rem;
  letter-spacing: 1px;
}

.header {
  text-align: center;
  margin-bottom: 2rem;
}

.main-character-img {
  margin-top: 2rem;
}

.character-image {
  display: block;
  justify-content: center;
  margin-bottom: 2rem;
}

.character-circle {
  width: 6rem;
  height: 6rem;
  border-radius: 50%;
  margin: 0 auto 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  overflow: hidden;
}

.header h2 {
  font-size: 1.5rem;
  margin-bottom: 0.5rem;
  font-weight: 700;
}

.header p {
  font-size: 0.95rem;
  color: var(--muted-foreground);
}

.switcher-wrap {
  position: relative;
  bottom: 0;
  z-index: 5;
  margin-top: 18px;
  padding: 14px 0 6px;
  background: linear-gradient(
    to top,
    var(--background) 60%,
    rgba(255, 255, 255, 0)
  );
}

.switcher {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

.switcher-chip {
  display: flex;
  align-items: center;
  gap: 8px;

  padding: 10px 12px;
  border-radius: 14px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  background: rgba(255, 255, 255, 0.85);

  box-shadow: 0 6px 14px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(6px);

  cursor: pointer;
  transition: transform 120ms ease, box-shadow 120ms ease, opacity 120ms ease;
}

.switcher-chip:active {
  transform: translateY(1px);
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.06);
}

.chip-icon {
  width: 28px;
  height: 28px;
  border-radius: 10px;

  display: flex;
  align-items: center;
  justify-content: center;

  background: color-mix(in srgb, var(--c) 18%, white);
  border: 1px solid color-mix(in srgb, var(--c) 35%, white);
  font-size: 16px;
}

.chip-text {
  font-size: 0.9rem;
  font-weight: 700;
  color: color-mix(in srgb, var(--c) 65%, #111);
  letter-spacing: -0.2px;
}

.switcher-chip.active {
  background: color-mix(in srgb, var(--c) 16%, white);
  border-color: color-mix(in srgb, var(--c) 35%, white);
}

.switcher-chip.disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.comment-section {
  display: flex;
  gap: 1rem;
  align-items: flex-end;
  margin-top: 2.5rem;
  margin-bottom: 1.5rem;
}

.character-avatar {
  width: 3.5rem;
  height: 3.5rem;
  border-radius: 50%;
  flex-shrink: 0;
  overflow: hidden;
}

.main-character-img-comment {
  /* width: 100%;
  height: 100%; */
  /* object-fit: cover; */
}

.comment-bubble {
  flex: 1;
  border-radius: 1rem;
  border-bottom-left-radius: 0;
  padding: 1rem;
}

.comment-bubble p {
  font-size: 0.9rem;
  line-height: 1.5;
}

.back-btn {
  position: relative;
  margin-top: 2rem;
  bottom: 0;
  width: 100%;
  padding: 1rem;
  background-color: var(--secondary);
  color: var(--secondary-foreground);
  border-radius: 0.75rem;
  font-weight: 500;
  transition: opacity 150ms;
}

.back-btn:hover {
  opacity: 0.9;
}

.ad-banner {
  position: fixed;
  bottom: 70px;
  left: 50%;
  transform: translateX(-50%);
  width: min(420px, 100vw);
  height: 53px;
  background-color: var(--card);
  border-top: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
}

.ad-banner p {
  color: var(--muted-foreground);
  font-size: 0.875rem;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  inset: 0;
  /* background-color: rgba(0, 0, 0, 0.4); */
  /* backdrop-filter: blur(4px); */
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
}

.modal-card {
  background-color: var(--background);
  border-radius: 1rem;
  padding: 2rem;
  width: 100%;
  max-width: 18rem;
  text-align: center;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  animation: popIn 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes popIn {
  0% { transform: scale(0.9); opacity: 0; }
  100% { transform: scale(1); opacity: 1; }
}

.modal-card h3 {
  font-size: 1.5rem;
  margin-bottom: 0.5rem;
  color: var(--foreground);
}

.modal-card p {
  color: var(--muted-foreground);
  margin-bottom: 1.5rem;
}

.modal-confirm-btn {
  width: 100%;
  background-color: var(--primary);
  color: white;
  padding: 0.75rem;
  border-radius: 0.75rem;
  font-weight: bold;
  font-size: 1rem;
}

.info-modal {
  font-size: 18px;
  color: var(--foreground);
  margin-bottom: 1rem;
}


</style>
