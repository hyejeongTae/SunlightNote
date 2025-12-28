<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useLoadingStore } from '@/stores/loading'
import BottomNav from '@/components/BottomNav.vue'
import { getDailyLog, deleteDailyLog } from '@/api/dailylog'
import { getWalkSummary } from '@/api/walklog'

import happyEmoji from '@/assets/icons/icon_png/1.png'
import neutralEmoji from '@/assets/icons/icon_png/2.png'
import sadEmoji from '@/assets/icons/icon_png/3.png'
import cupImage1 from '@/assets/icons/icon_svg/water-1.svg'
import cupImage2 from '@/assets/icons/icon_svg/water-2.svg'
import walkImage from '@/assets/icons/icon_svg/walk.svg'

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
const store = useAppStore()
const loadingStore = useLoadingStore()

const logData = ref(null)
const selectedImage = ref(null)

const openImageModal = (imageUrl) => { selectedImage.value = imageUrl }
const closeImageModal = () => { selectedImage.value = null }

const moods = [
  { type: 'happy', emoji: happyEmoji, color: '#7BCB6B' },
  { type: 'neutral', emoji: neutralEmoji, color: '#83C5E8' },
  { type: 'sad', emoji: sadEmoji, color: '#DDE2E8' }
]

// 로컬 YYYY-MM-DD
const pad2 = (n) => String(n).padStart(2, '0')
const toLocalDateStr = (d) => `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`
const todayStr = computed(() => toLocalDateStr(new Date()))

const deleting = ref(false)
const showModal = ref(false)

const handleEdit = async () => {
  loadingStore.start()
  try {
    await router.push({ path: '/daily', query: { date: todayStr.value, edit: true } })
  } finally {
    loadingStore.stop()
  }
}

const goRecommendation = async () => {
  loadingStore.start()
  try {
    // date 쿼리 없이 이동하면 자동으로 오늘 추천 생성 (오늘용 전용 페이지로 이동)
    await router.push('/daily/recommendation/today')
  } finally {
    loadingStore.stop()
  }
}

const handleDelete = () => {
  if (deleting.value) return
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
}

const confirmDelete = async () => {
  if (deleting.value) return
  deleting.value = true
  loadingStore.start()
  try {
    const logId = logData.value?.id
    if (!logId) throw new Error('No log id')
    await deleteDailyLog(logId)
    store.unregisterDailyLog(todayStr.value)
    closeModal()
    await router.push('/daily')
  } catch (e) {
    alert('삭제에 실패했습니다.')
  } finally {
    loadingStore.stop()
    deleting.value = false
  }
}

// dailyLog 먼저 받고, 그 다음 walk-summary로 "산책 합계"만 최신값으로 덮어쓰기
const loadData = async () => {
  loadingStore.start()
  try {
    const { data } = await getDailyLog(todayStr.value)
    logData.value = data
    if (data) store.registerDailyLog(data)
    if (!logData.value) throw new Error('no data')

    // dailyLogId가 있으면 walk-summary 호출 가능
    const dailyLogId = logData.value?.id
    if (dailyLogId != null) {
      try {
        const ws = await getWalkSummary(dailyLogId)
        const total = ws?.data?.totalWalkMinutes
        if (typeof total === 'number') {
          logData.value.totalWalkMinutes = total
        }
      } catch (e) {
        // 요약 조회 실패해도 일기 화면은 보여주기
        console.error(e)
      }
    }
  } catch (e) {
    alert('오늘 작성된 일기가 없습니다.')
    await router.push('/daily')
  } finally {
    loadingStore.stop()
  }
}

// 'YYYY-MM-DD'를 Date로 바로 만들면 타임존 이슈가 날 수 있어서 안전 파싱
const formattedDateHeader = computed(() => {
  const dateStr = logData.value?.date
  if (!dateStr) return ''

  const [y, m, d] = String(dateStr).split('-').map((v) => Number(v))
  if (!y || !m || !d) return ''

  const date = new Date(y, m - 1, d)
  const days = ['SUN', 'MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT']
  const dayName = days[date.getDay()]
  return `${y}.${pad2(m)}.${pad2(d)} ${dayName}`
})

const formattedWalkTime = computed(() => {
  const totalMinutes = logData.value?.totalWalkMinutes ?? 0
  const h = Math.floor(totalMinutes / 60)
  const m = totalMinutes % 60
  return `${h}:${String(m).padStart(2, '0')}`
})

const sleepHoursView = computed(() => {
  const minutes = logData.value?.sleepMinutes ?? 0
  return Math.round(minutes / 60)
})

const waterCountView = computed(() => logData.value?.waterIntakeCup ?? 0)

const API_BASE = import.meta.env.VITE_API_BASE_URL

const resolveImageUrl = (url) => {
  if (!url) return null
  if (/^https?:\/\//i.test(url)) return url
  // 프록시(/uploads)를 타도록 상대 경로 그대로 반환
  return url.startsWith('/') ? url : `/${url}`
}

const mealMap = computed(() => {
  const base = {
    breakfast: { imageUrl: null, foods: [] },
    lunch: { imageUrl: null, foods: [] },
    dinner: { imageUrl: null, foods: [] },
    snack: { imageUrl: null, foods: [] }
  }

  const list = logData.value?.meals ?? []
  for (const m of list) {
    const key =
      m.mealType === 'BREAKFAST' ? 'breakfast' :
      m.mealType === 'LUNCH' ? 'lunch' :
      m.mealType === 'DINNER' ? 'dinner' :
      m.mealType === 'SNACK' ? 'snack' : null
    if (!key) continue

    base[key].imageUrl = resolveImageUrl(m.imageUrl)
    base[key].foods = (m.foods ?? [])
      .map(f => (f.meal?.name ?? f.customMeal ?? '음식'))
  }
  return base
})

// 메인 캐릭터 id -> 이름
const mainCharacterNameMap = {
  wind_liv: '리브',
  wind_chick: '병아리',
  wind_magpie: '까치',
  wind_sparrow: '참새',

  water_miru: '미루',
  water_crab: '꽃게',
  water_jellyfish: '해파리',
  water_shellfish: '조개',

  grass_ruru: '루루',
  grass_cat: '고양이',
  grass_dog: '강아지',
  grass_racoon: '너구리',

  earth_gran: '그란',
  earth_bear: '곰',
  earth_elephant: '코끼리',
  earth_rabbit: '토끼'
}

// 메인 캐릭터 id -> 이미지
const mainCharacterImageMap = {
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

const mainTypeColors = {
  wind: '#DDE2E8',
  water: '#83C5E8',
  grass: '#7BCB6B',
  earth: '#C18A74'
}

const mainCharacterId = computed(() => store.mainCharacterId)
const mainCharacterImg = computed(() => mainCharacterImageMap[mainCharacterId.value] || null)
const mainCharacterBg = computed(() => mainTypeColors[store.mainCharacterType] || '#DDE2E8')

const withSubjectParticle = (word) => {
  if (!word) return ''
  const lastChar = word[word.length - 1]
  const code = lastChar.charCodeAt(0)
  if (code < 0xac00 || code > 0xd7a3) return `${word}가`
  const jong = (code - 0xac00) % 28
  return jong === 0 ? `${word}가` : `${word}이`
}

const recommendationButtonText = computed(() => {
  const id = store.mainCharacterId
  const name = mainCharacterNameMap[id] || store.currentMainCharacterName || '캐릭터'
  return `${withSubjectParticle(name)} 추천하는 오늘의 취미 >`
})

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="page-container" v-if="logData">
    <div class="scroll-area">
      <div class="content">
        <div class="date-header">
          <h2>{{ formattedDateHeader }}</h2>
        </div>

        <div class="top-info">
          <div class="weather-badge" v-if="logData.weatherIcon || logData.weatherTemp != null">
            <img
              v-if="logData.weatherIcon"
              class="weather-icon-img"
              :src="logData.weatherIcon
                ? `https://openweathermap.org/img/wn/${logData.weatherIcon}@2x.png`
                : '⛅'"
              alt="weather"
            />
            <span class="weather-temp">
              {{ logData.weatherTemp != null ? `${Math.round(logData.weatherTemp)}°` : '' }}
            </span>
          </div>

          <div class="time-badge">
            <span><img :src="walkImage" alt="walk" class="walk-icon" /></span>
            <span class="time-text">{{ formattedWalkTime }}</span>
          </div>
        </div>

        <div class="section-card">
          <div class="section-label">오늘 감정</div>
          <div class="mood-selector">
            <div
              v-for="mood in moods"
              :key="mood.type"
              :class="['mood-btn', { active: logData.emotion === mood.type }]"
              :style="{ backgroundColor: mood.color, opacity: logData.emotion === mood.type ? 1 : 0.3 }"
            >
              <img :src="mood.emoji" :alt="mood.type" class="icon-mood" />
            </div>
          </div>
        </div>

        <div class="section-card">
          <div class="section-label">잠</div>
          <div class="range-display">
            <span class="value-box">{{ sleepHoursView }}H</span>
          </div>
        </div>

        <div class="section-card">
          <div class="section-label">물</div>
          <div class="water-grid">
            <div
              v-for="i in 16"
              :key="i"
              :class="['water-drop', { active: i <= waterCountView }]"
            >
              <img
                :src="i <= waterCountView ? cupImage2 : cupImage1"
                alt="water-cup"
                class="cup-icon"
              />
            </div>
          </div>
        </div>

        <div class="section-card">
          <div class="section-label">식단 기록</div>

          <div class="meal-sections">
            <div
              v-for="(label, type) in { breakfast: '아침', lunch: '점심', dinner: '저녁', snack: '간식' }"
              :key="type"
              class="meal-group"
            >
              <div class="meal-header">
                <span class="meal-title">{{ label }}</span>
              </div>

              <div class="meal-row">
                <div v-if="mealMap[type].imageUrl" class="image-upload-area left-square">
                  <div class="image-preview" @click="openImageModal(mealMap[type].imageUrl)">
                    <img :src="mealMap[type].imageUrl" alt="Meal" />
                  </div>
                </div>

                <div class="meal-food-area">
                  <div v-if="mealMap[type].foods.length > 0" class="food-list">
                    <span v-for="(name, idx) in mealMap[type].foods" :key="idx" class="food-tag">
                      {{ name }}
                    </span>
                  </div>
                  <div v-else class="no-food">기록 없음</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="section-card">
          <div class="section-label">하루 코멘트</div>
          <div class="comment-box">
            <p class="comment-text">{{ logData.comment || '내용 없음' }}</p>
          </div>
        </div>

        <div class="character-comment-section">
          <div class="character-circle" :style="{ backgroundColor: mainCharacterBg }">
            <img v-if="mainCharacterImg" :src="mainCharacterImg" alt="main-character" class="character-img" />
            <span v-else class="character-emoji">🧚</span>
          </div>
          <div class="speech-bubble">
            <p>{{ logData.dailySummary || '오늘 하루도 고생 많으셨어요!' }}</p>
          </div>
        </div>

        <button
          class="recommendation-btn"
          type="button"
          @click="goRecommendation"
        >
          {{ recommendationButtonText }}
        </button>

        <div class="register-btn-wrapper">
          <button @click="handleEdit" class="edit-btn" type="button">수정</button>
          <button @click="handleDelete" class="delete-btn" type="button" :disabled="deleting">삭제</button>
        </div>

        <div class="modal-overlay" v-if="showModal" @click="closeModal">
          <div class="modal-content">
            <p>정말로 삭제하시겠습니까?<br>(오늘의 추천 기록도 함께 삭제됩니다.)</p>
            <div class="modal-buttons">
              <button @click="closeModal" class="cancel-btn">취소</button>
              <button @click="confirmDelete" class="delete-btn">삭제</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="ad-banner"><p>광고란</p></div>
    <BottomNav />

    <div v-if="selectedImage" class="image-modal" @click="closeImageModal">
      <button class="close-btn" @click.stop="closeImageModal" type="button">✕</button>
      <div class="modal-content">
        <img :src="selectedImage" alt="Expanded Meal Image" />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 기존 스타일 그대로 */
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
  background-color: var(--card);
  border-radius: 1rem;
  padding: 1rem;
  text-align: center;
  margin-bottom: 1rem;
}

.top-info {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.weather-badge,
.time-badge {
  background-color: var(--card);
  border-radius: 0.75rem;
  padding: 0.5rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  height: 2.5rem;
}

.walk-icon {
  width: 1.55rem;
  height: 1.55rem;
}

.weather-icon-img {
  width: 28px;
  height: 28px;
}

.section-card {
  background-color: var(--card);
  border-radius: 1rem;
  padding: 1rem;
  margin-bottom: 1rem;
}

.section-label {
  display: inline-block;
  background-color: #c18a74;
  color: white;
  padding: 0.25rem 1rem;
  border-radius: 0.5rem;
  margin-bottom: 0.75rem;
  font-size: 0.875rem;
}

.mood-selector {
  display: flex;
  justify-content: space-around;
  gap: 0.75rem;
}

.icon-mood {
  width: 3rem;
  height: 3rem;
}

.mood-btn {
  width: 5rem;
  height: 5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mood-btn.active {
  transform: scale(1.1);
  box-shadow: 0 0 0 4px var(--primary), 0 0 0 6px white;
}

.range-display {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
}

.value-box {
  padding: 0.5rem 2rem;
  background-color: var(--background);
  border-radius: 0.5rem;
  color: var(--foreground);
  font-size: 1.25rem;
  font-weight: bold;
}

.water-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 0.75rem;
  justify-items: center;
}

.water-drop {
  opacity: 0.25;
  transform: scale(0.9);
  transition: all 150ms;
}

.water-drop.active {
  opacity: 1;
  transform: scale(1);
}

.meal-group {
  border-bottom: 1px solid var(--border);
  padding-bottom: 1rem;
  margin-bottom: 1rem;
}

.meal-group:last-child {
  border-bottom: none;
  padding-bottom: 0;
  margin-bottom: 0;
}

.meal-header {
  margin-bottom: 0.5rem;
}

.meal-title {
  font-weight: 500;
  color: var(--foreground);
}

.meal-row {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
  margin-top: 0.5rem;
}

.left-square {
  flex: 0 0 80px;
  width: 80px;
  height: 80px;
  border-radius: 0.5rem;
  overflow: hidden;
  background-color: var(--muted);
}

.image-preview {
  width: 100%;
  height: 100%;
  cursor: pointer;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.meal-food-area {
  flex: 1;
  min-width: 0;
}

.food-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.food-tag {
  background-color: var(--background);
  padding: 0.25rem 0.5rem;
  border-radius: 0.25rem;
  font-size: 0.875rem;
}

.no-food {
  font-size: 0.875rem;
  color: var(--muted-foreground);
}

.comment-box {
  background-color: white;
  border-radius: 1rem;
  padding: 1rem;
  min-height: 120px;
}

.comment-text {
  white-space: pre-wrap;
  color: var(--foreground);
}

.register-btn-wrapper {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
}

.edit-btn,
.delete-btn,
.cancel-btn {
  margin-top: 1rem;
  padding: 0.5rem 1.5rem;
  border-radius: 0.5rem;
  transition: all 150ms;
}

.edit-btn {
  background-color: var(--secondary);
  color: var(--secondary-foreground);
}

.delete-btn {
  background-color: var(--destructive);
  color: var(--destructive-foreground);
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

.character-comment-section {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  margin-top: 1.5rem;
  padding: 0 0.5rem;
}

.character-circle {
  width: 4rem;
  height: 4rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 3px solid white;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.character-img {
  margin-bottom: -1rem;
  object-fit: cover;
}

.speech-bubble {
  background-color: white;
  padding: 1rem;
  border-radius: 0 1rem 1rem 1rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  flex: 1;
  position: relative;
}

.speech-bubble::before {
  content: '';
  position: absolute;
  top: 0;
  left: -8px;
  width: 0;
  height: 0;
  border-top: 10px solid white;
  border-left: 10px solid transparent;
}

.recommendation-btn {
  width: 100%;
  margin-top: 1.5rem;
  padding: 1rem;
  background-color: var(--card);
  border: 1px solid var(--border);
  border-radius: 1rem;
  color: var(--foreground);
  font-weight: 500;
  transition: background-color 150ms;
}

.recommendation-btn:hover {
  background-color: var(--muted);
}

.image-modal {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal-content {
  position: relative;
  max-width: 90%;
  max-height: 90%;
}

.modal-content img {
  max-width: 100%;
  max-height: 90vh;
  object-fit: contain;
  border-radius: 0.5rem;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(4px);
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn {
  position: fixed;
  top: 1.5rem;
  right: 1.5rem;
  color: white;
  font-size: 2.5rem;
  background: rgba(0, 0, 0, 0.4);
  width: 3.5rem;
  height: 3.5rem;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 101;
}

.time-text {
  font-size: 1rem;
  font-weight: 600;
  min-width: 3rem;
  text-align: center;
}


.modal-content {
  background-color: var(--background);
  padding: 1.5rem;
  border-radius: 1rem;
  text-align: center;
  min-width: 280px;
}

.modal-content p {
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
  color: var(--foreground);
}

.modal-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

/* .cancel-btn,
.delete-btn {
  padding: 1rem 1rem;
  border-radius: 0.75rem;
  font-weight: 600;
  cursor: pointer;
  border: none;
  font-size: 0.95rem;
  transition: opacity 0.2s;
}*/

.cancel-btn {
  background-color: var(--muted);
  color: var(--muted-foreground);
}

/*.delete-btn {
  background-color: var(--destructive);
  color: var(--destructive-foreground);
}

.cancel-btn:hover,
.delete-btn:hover {
  opacity: 0.9;
} */
</style>
