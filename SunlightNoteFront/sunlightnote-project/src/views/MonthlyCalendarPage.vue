<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'
import { onMounted, watch } from 'vue'
import { getMonthlySummary, createMonthlySummary } from '@/api/monthlysummary'


// Emotion Images
import happyIcon from '@/assets/icons/icon_png/1.png'
import neutralIcon from '@/assets/icons/icon_png/2.png'
import sadIcon from '@/assets/icons/icon_png/3.png'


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

const monthlySummaryComment = ref('')
const monthlyLoading = ref(false)
const currentDate = ref(new Date())
const emotionMapData = ref({}) // Backend emotion map (day -> emotion)

const pad2 = (n) => String(n).padStart(2, '0')

const targetMonthFirstDate = computed(() => {
  const y = currentDate.value.getFullYear()
  const m = pad2(currentDate.value.getMonth() + 1)
  return `${y}-${m}-01`
})

const fetchMonthlyComment = async () => {
  monthlyLoading.value = true
  monthlySummaryComment.value = ''
  emotionMapData.value = {}

  try {
    let res = await getMonthlySummary(targetMonthFirstDate.value)
    
    // 만약 코멘트가 없고(null/empty), 조회하려는 달이 "지난 달" 이전이라면 생성을 시도해야 함
    // (기존에는 404가 떠서 catch로 갔으나, 이제는 실시간 emotionMap 때문에 200이 뜸)
    if (!res?.data?.monthlyComment) {
      const viewedDate = new Date(targetMonthFirstDate.value)
      const now = new Date()
      const isPast = (viewedDate.getFullYear() < now.getFullYear()) || 
                     (viewedDate.getFullYear() === now.getFullYear() && viewedDate.getMonth() < now.getMonth())
      
      if (isPast) {
        try {
          await createMonthlySummary()
          // 생성 후 재조회
          res = await getMonthlySummary(targetMonthFirstDate.value)
        } catch (createErr) {
          console.error('Auto-create monthly summary failed', createErr)
        }
      }
    }

    monthlySummaryComment.value = res?.data?.monthlyComment || ''
    
    // emotionMap 파싱
    try {
      if (res?.data?.emotionMap) {
        emotionMapData.value = JSON.parse(res.data.emotionMap)
      } else {
        emotionMapData.value = {}
      }
    } catch (e) {
      console.error('Emotion Map Parsing Error', e)
      emotionMapData.value = {}
    }
  } catch (err) {
    console.error('Fetch monthly summary failed', err)
    monthlySummaryComment.value = ''
    emotionMapData.value = {}
  } finally {
    monthlyLoading.value = false
  }
}

onMounted(fetchMonthlyComment)
watch(targetMonthFirstDate, fetchMonthlyComment)

// Constants
const weekDays = ['일', '월', '화', '수', '목', '금', '토']

// Methods & Computed
const getMonthData = () => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()

  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)

  const startDay = firstDay.getDay()
  const totalDays = lastDay.getDate()

  return { year, month, startDay, totalDays }
}

const monthName = computed(() => {
  return `${currentDate.value.getMonth() + 1}월`
})

// Navigation Guards
const canGoPrev = computed(() => {
  const joinDateStr = store.joinDate // 'YYYY-MM-DD' (Backend returns YYYY-MM-DD or YYYY.MM.DD)
  if (!joinDateStr) return true
  
  const cleaned = String(joinDateStr).replace(/\./g, '-')
  const parts = cleaned.split('-')
  // parts[0]=Year, parts[1]=Month, parts[2]=Day
  const joinMonthStart = new Date(parts[0], parts[1] - 1, 1)
  joinMonthStart.setHours(0, 0, 0, 0)

  const currentMonthStart = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth(), 1)
  currentMonthStart.setHours(0, 0, 0, 0)
  
  // 가입한 달보다 현재 달이 더 커야 이전으로 갈 수 있음
  // 즉, 현재 달 > 가입 달 이면 true
  // 같으면 false (가입한 달보다 이전으로 못 감)
  return currentMonthStart > joinMonthStart
})

const canGoNext = computed(() => {
  const today = new Date()
  const currentMonthStart = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth(), 1)
  const todayMonthStart = new Date(today.getFullYear(), today.getMonth(), 1)

  currentMonthStart.setHours(0, 0, 0, 0)
  todayMonthStart.setHours(0, 0, 0, 0)

  return currentMonthStart < todayMonthStart
})

const prevMonth = () => {
  if (!canGoPrev.value) return
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() - 1, 1)
}

const nextMonth = () => {
  if (!canGoNext.value) return
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + 1, 1)
}

// Calendar Grid Data
const calendarDays = computed(() => {
  const { year, month, startDay, totalDays } = getMonthData()
  const days = []

  for (let i = 0; i < startDay; i++) days.push(null)

  for (let day = 1; day <= totalDays; day++) {
    const dateObj = new Date(year, month, day)

    const offset = dateObj.getTimezoneOffset() * 60000
    const localISODate = new Date(dateObj.getTime() - offset).toISOString().split('T')[0]

    const log = store.dailyLogs?.[localISODate]

    // 1순위: Store (오늘의 기록 등 실시간 반영) - 그러나 Store에는 오늘만 잇음
    // 2순위: Backend Emotion Map
    
    let emotionStr = log?.mood
    
    // Store에 없으면 Backend Map 확인
    if (!emotionStr && emotionMapData.value[day]) {
      emotionStr = emotionMapData.value[day]
    }

    let emotionImg = null
    if (emotionStr) {
      if (emotionStr === 'happy') emotionImg = happyIcon
      else if (emotionStr === 'neutral' || emotionStr === 'normal') emotionImg = neutralIcon
      else if (emotionStr === 'sad' || emotionStr === 'tired') emotionImg = sadIcon
      else emotionImg = neutralIcon
    }

    const now = new Date()
    now.setHours(0, 0, 0, 0)
    const dayDate = new Date(dateObj)
    dayDate.setHours(0, 0, 0, 0)

    const isFuture = dayDate > now

    days.push({
      day,
      dateString: localISODate,
      log,
      emotionImg,
      isFuture
    })
  }

  return days
})

const goToDailyLog = (dayData) => {
  if (!dayData || dayData.isFuture) return

  const today = new Date()
  const offset = today.getTimezoneOffset() * 60000
  const localToday = new Date(today.getTime() - offset).toISOString().split('T')[0]

  if (dayData.log) {
    if (dayData.dateString === localToday) {
      router.push({ path: '/daily/today' })
    } else {
      router.push({ path: '/daily/view', query: { date: dayData.dateString } })
    }
  } else {
    router.push({ path: '/daily', query: { date: dayData.dateString } })
  }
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

// 캐릭터별 이번 달 디폴트 메시지
const defaultMonthlyMessages = {
  wind: '하루하루의 로그가 모이면 의미 있는 패턴이 만들어질 거야.\n이번 달을 그렇게 써보는 건 어때.',
  water: '서두르지 않아도 돼.\n오늘의 기록 하나하나가 모여 이번 달을 채워줄 거야.',
  grass: '지금부터 기록 시작!!\n이번 달은 우리가 같이 만들어가는 거야!',
  earth: '지금부터 남기는 기록들이 이번 달을 만든다.\n부담 없이 이어가면 된다.'
}

// 메인캐릭터 타입 색상(고정)
const mainTypeColors = {
  wind: '#DDE2E8',
  water: '#83C5E8',
  grass: '#7BCB6B',
  earth: '#C18A74'
}

const mainCharacterId = computed(() => store.mainCharacterId)
const mainCharacterImg = computed(() => mainCharacterImageMap[mainCharacterId.value] || null)
const mainCharacterBg = computed(() => mainTypeColors[store.mainCharacterType] || '#DDE2E8')

const mainCharacterComment = computed(() => {
  if (monthlyLoading.value) return '월간 요약을 불러오는 중…'

  // 1순위: 월간 요약 코멘트 (과거 달 기록)
  if (monthlySummaryComment.value) return monthlySummaryComment.value

  // 2순위: 이번 달인 경우 캐릭터별 디폴트 메시지
  const today = new Date()
  const viewDate = currentDate.value
  if (today.getFullYear() === viewDate.getFullYear() && today.getMonth() === viewDate.getMonth()) {
     // store.mainCharacterType이 없으면 wind 기본
     const type = store.mainCharacterType || 'wind'
     return defaultMonthlyMessages[type] || defaultMonthlyMessages.wind
  }

  // 3순위: 그 외 (혹시 모를 경우)
  return '이번 한달도 고생 많으셨어요!'
})

</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="top-bar">
          <button @click="router.push('/weekly')" class="back-btn">← 주간으로</button>
        </div>

        <div class="header">
          <button
            @click="prevMonth"
            class="nav-btn"
            :disabled="!canGoPrev"
            :style="{ opacity: canGoPrev ? 1 : 0.3 }"
          >‹</button>

          <div class="date-display">{{ monthName }}</div>

          <button
            @click="nextMonth"
            class="nav-btn"
            :disabled="!canGoNext"
            :style="{ opacity: canGoNext ? 1 : 0.3 }"
          >›</button>
        </div>

        <div class="calendar-card">
          <div class="weekdays">
            <div v-for="day in weekDays" :key="day" class="weekday-label">
              {{ day }}
            </div>
          </div>

          <div class="calendar-grid">
            <div
              v-for="(item, index) in calendarDays"
              :key="index"
              class="calendar-cell"
            >
              <button
                v-if="item"
                class="day-button"
                :class="{ 'is-future': item.isFuture, 'has-log': item.log }"
                @click="goToDailyLog(item)"
                :disabled="item.isFuture"
              >
                <span class="day-number">{{ item.day }}</span>
                <div class="emotion-wrapper">
                  <img v-if="item.emotionImg" :src="item.emotionImg" alt="mood" class="emotion-img" />
                </div>
              </button>
            </div>
          </div>
        </div>

        <!-- 캐릭터 코멘트: 항상 메인캐릭터 + 메인타입 색 -->
        <div class="character-comment-section">
          <div class="character-circle" :style="{ backgroundColor: mainCharacterBg }">
            <img
              v-if="mainCharacterImg"
              :src="mainCharacterImg"
              alt="main-character"
              class="character-img"
            />
            <span v-else class="character-emoji">🧚</span>
          </div>
          <div class="speech-bubble">
            <p>{{ mainCharacterComment }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="ad-banner">
      <p>광고란</p>
    </div>

    <BottomNav />
  </div>
</template>

<style scoped>
/* .page-container {
  min-height: 100vh;
  background-color: var(--background);
  padding-bottom: 170px;
}

.scroll-area {
  max-width: 28rem;
  margin: 0 auto;
  overflow-y: auto;
  max-height: calc(100vh - 170px);
} */

/* .content {
  padding: 45px 1rem 1rem;
} */

.top-bar {
  margin-bottom: 0.5rem;
}

.back-btn {
  background: none;
  border: none;
  font-size: 1rem;
  color: var(--muted-foreground);
  cursor: pointer;
  padding: 0;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.back-btn:hover {
  text-decoration: underline;
  color: var(--foreground);
}

.page-container {
  min-height: 100vh;
  background: linear-gradient(180deg, var(--background) 0%, rgba(0,0,0,0.02) 100%);
  padding-bottom: 123px;
}

/* ---- scroll ---- */
.scroll-area {
  max-width: 28rem;
  margin: 0 auto;
  overflow-y: auto;
  max-height: calc(100vh - 123px);
}

.content {
  padding: 45px 1rem 1rem;
}

/* ---- glass tokens ---- */
:root {
  --glass-bg: rgba(255, 255, 255, 0.55);
  --glass-border: rgba(255, 255, 255, 0.35);
  --glass-shadow: 0 14px 30px rgba(0,0,0,0.10);
}

/* ---- header ---- */
.header {
  display: grid;
  grid-template-columns: 44px 1fr 44px;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.nav-btn {
  width: 44px;
  height: 44px;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: 0 10px 18px rgba(0,0,0,0.10);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  color: var(--foreground);
  font-size: 1.6rem;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;

  position: relative;
  overflow: hidden;
  transition: transform 0.12s, box-shadow 0.12s;
}
.nav-btn::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(255,255,255,0.65) 0%,
    rgba(255,255,255,0.15) 40%,
    rgba(255,255,255,0.00) 70%
  );
  pointer-events: none;
}
.nav-btn:hover { transform: translateY(-1px); }
.nav-btn:active { transform: translateY(0); box-shadow: 0 6px 12px rgba(0,0,0,0.10); }


.date-display {
  height: 44px;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: 0 10px 18px rgba(0,0,0,0.10);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  display: flex;
  align-items: center;
  justify-content: center;

  font-weight: 800;
  letter-spacing: -0.02em;

  position: relative;
  overflow: hidden;
}
.date-display::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(255,255,255,0.65) 0%,
    rgba(255,255,255,0.15) 40%,
    rgba(255,255,255,0.00) 70%
  );
  pointer-events: none;
}

.calendar-card {
  background: rgba(255, 255, 255, 0.15); /* 반투명 */
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  border-radius: 0.75rem;
  padding: 1rem;

  border: 1px solid rgba(255, 255, 255, 0.25); /* 유리 테두리 */
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.08); /* 살짝 떠 있는 느낌 */
}

.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0.25rem;
  margin-bottom: 0.5rem;
}

.weekday-label {
  text-align: center;
  font-size: 0.875rem;
  color: var(--muted-foreground);
  padding: 0.25rem 0;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0.25rem;
}

.calendar-cell {
  aspect-ratio: 1;
}

.day-button {
  width: 100%;
  height: 100%;

  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);

  border-radius: 0.4rem;
  padding: 0.25rem;

  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;

  border: 1px solid rgba(255, 255, 255, 0.22);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  transition:
    background-color 0.15s,
    box-shadow 0.15s,
    transform 0.1s;
}

.day-button:hover {
  background: rgba(255, 255, 255, 0.24);
}

.day-button:active {
  transform: translateY(1px);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}


.day-button:not(:disabled):hover {
  background-color: #e5e5e5;
}

.day-button.is-future {
  opacity: 0.5;
  cursor: default;
  background-color: transparent;
}

.day-number {
  font-size: 0.75rem;
  color: var(--foreground);
  margin-bottom: 0.1rem;
  align-self: flex-start;
  margin-left: 0.2rem;
}

.emotion-wrapper {
  flex: 1;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.emotion-img {
  width: 80%;
  height: 80%;
  object-fit: contain;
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
}
</style>
