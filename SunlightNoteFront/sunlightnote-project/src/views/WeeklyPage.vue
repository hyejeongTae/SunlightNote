<!-- src/views/WeeklyPage.vue -->
<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'
import { getWeeklyShort } from '@/api/weeklysummary'

// Emotion Images
import happyIcon from '@/assets/icons/icon_png/1.png'
import neutralIcon from '@/assets/icons/icon_png/2.png'
import sadIcon from '@/assets/icons/icon_png/3.png'

const router = useRouter()
const route = useRoute()
const store = useAppStore()

const weekDays = ['일', '월', '화', '수', '목', '금', '토']

/* =======================
   날짜 유틸 (로컬 기준)
   ======================= */

// Date -> YYYY-MM-DD (로컬 기준)
const toLocalISODate = (date) => {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  const offset = d.getTimezoneOffset() * 60000
  return new Date(d.getTime() - offset).toISOString().split('T')[0]
}

// YYYY-MM-DD -> Date(로컬 자정)
const parseLocalISODate = (str) => {
  const [y, m, d] = str.split('-').map(Number)
  return new Date(y, m - 1, d)
}

// 해당 날짜가 속한 주의 '일요일' 반환
const startOfWeek = (date) => {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  d.setDate(d.getDate() - d.getDay())
  return d
}

// joinDate 파싱 (YYYY.MM.DD / YYYY-MM-DD 둘 다 대응)
const parseJoinDate = (s) => {
  if (!s) return null
  const cleaned = String(s).trim().replace(/\./g, '-')
  const [y, m, d] = cleaned.split('-').map(Number)
  if (!y || !m || !d) return null
  return new Date(y, m - 1, d)
}

const today0 = computed(() => {
  const t = new Date()
  t.setHours(0, 0, 0, 0)
  return t
})

/* =======================
   상태
   ======================= */

const currentWeek = ref(new Date())

// weekly short API 결과: Map<Integer, String>
const weeklyShortMap = ref({}) // ex) { 13: "요약", 14:"요약"... }
const isLoading = ref(false)
const error = ref('')

// 쿼리 startDate가 있으면 해당 주로 동기화
watch(
  () => route.query.startDate,
  (newDate) => {
    if (newDate) currentWeek.value = parseLocalISODate(newDate)
    else currentWeek.value = new Date()
  },
  { immediate: true }
)

// 현재 주의 7일 데이터
const days = computed(() => {
  const result = []
  const start = startOfWeek(currentWeek.value)

  for (let i = 0; i < 7; i++) {
    const date = new Date(start)
    date.setDate(start.getDate() + i)

    const dateString = toLocalISODate(date)
    const log = store.dailyLogs[dateString]

    let emotionImg = null
    // 백엔드 필드명: emotion
    if (log?.emotion === 'happy') emotionImg = happyIcon
    else if (log?.emotion === 'neutral') emotionImg = neutralIcon
    else if (log?.emotion === 'sad') emotionImg = sadIcon

    result.push({
      dateObj: date,
      dateString,
      dayName: weekDays[i],
      log: log || null,
      emotionImg
    })
  }

  return result
})

// 헤더 표시
const weekHeader = computed(() => {
  if (!days.value.length) return ''
  const s = days.value[0].dateObj
  const e = days.value[6].dateObj
  const fmt = (d) => `${d.getMonth() + 1}.${String(d.getDate()).padStart(2, '0')}`
  return `${fmt(s)} - ${fmt(e)}`
})

// 이동 가능 여부
const canGoPrev = computed(() => {
  // store.joinDate 사용 ('YYYY-MM-DD' 가정)
  const joinDateStr = store.joinDate
  const joinDate = parseJoinDate(joinDateStr)
  if (!joinDate) return true
  // 현재 주의 시작일 > 가입일의 주 시작일 => 이전 이동 가능
  return startOfWeek(days.value[0].dateObj) > startOfWeek(joinDate)
})

const canGoNext = computed(() => {
  const end = new Date(days.value[6].dateObj)
  end.setHours(0, 0, 0, 0)
  return end < today0.value
})

// 쿼리 startDate 동기화(주 이동/새로고침 유지용)
const syncQueryStartDate = (anyDateInWeek) => {
  const startDate = toLocalISODate(startOfWeek(anyDateInWeek))
  if (route.query.startDate === startDate) return

  router.replace({
    path: route.path,
    query: { ...route.query, startDate }
  })
}

const prevWeek = () => {
  if (!canGoPrev.value) return
  const newDate = new Date(currentWeek.value)
  newDate.setDate(newDate.getDate() - 7)
  currentWeek.value = newDate
  syncQueryStartDate(newDate)
}

const nextWeek = () => {
  if (!canGoNext.value) return
  const newDate = new Date(currentWeek.value)
  newDate.setDate(newDate.getDate() + 7)
  currentWeek.value = newDate
  syncQueryStartDate(newDate)
}

// 일지 이동
const goToDailyLog = (dateString) => {
  const today = toLocalISODate(new Date())
  const log = store.dailyLogs[dateString]

  if (log) {
    if (dateString === today) router.push('/daily/today')
    else router.push({ path: '/daily/view', query: { date: dateString } })
  } else {
    router.push({ path: '/daily', query: { date: dateString } })
  }
}

// 분석 페이지 이동(현재 주 유지)
const goToWeeklyAnalysis = () => {
  router.push({ path: '/weekly/analysis', query: { startDate: days.value[0].dateString } })
}

// 날짜 표시용
const formatDate = (date) => `${date.getMonth() + 1}.${String(date.getDate()).padStart(2, '0')}`

//  백엔드 short는 "끝 날짜(=day)" 기준으로 7일치 반환
const fetchWeeklyShort = async () => {
  try {
    error.value = ''
    isLoading.value = true

    // 이 주의 마지막 날(토) 기준으로 요청 (end = start + 6)
    const endDateObj = days.value[6]?.dateObj || new Date()
    const y = endDateObj.getFullYear()
    const m = endDateObj.getMonth() + 1
    const d = endDateObj.getDate()

    const res = await getWeeklyShort(y, m, d)
    weeklyShortMap.value = res.data || {}
  } catch (e) {
    weeklyShortMap.value = {}
    error.value = '주간 요약을 불러오지 못했어요.'
  } finally {
    isLoading.value = false
  }
}

watch(
  () => route.query.startDate,
  () => {
    fetchWeeklyShort()
  },
  { immediate: true }
)

//  특정 날짜의 short 코멘트 가져오기 (키=dayOfMonth)
const getShortComment = (dateObj, dateString) => {
  const key = dateObj.getDate() // dayOfMonth
  return weeklyShortMap.value?.[key] ?? store.dailyLogs[dateString]?.commentShort ?? null
}
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <!-- 헤더: 날짜 선택 -->
        <div class="header">
          <button @click="prevWeek" class="nav-btn" :disabled="!canGoPrev" :style="{ opacity: canGoPrev ? 1 : 0.3 }">‹</button>
          <div class="date-display">{{ weekHeader }}</div>
          <button @click="nextWeek" class="nav-btn" :disabled="!canGoNext" :style="{ opacity: canGoNext ? 1 : 0.3 }">›</button>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <!-- 섹션 1: 요일 및 감정 -->
        <div class="section-card">
          <div class="weekdays-bar">
            <div v-for="(day, index) in days" :key="index" class="weekday">
              {{ day.dayName }}
            </div>
          </div>

          <div class="emotions-grid">
            <div v-for="(day, index) in days" :key="index" class="emotion-cell">
              <template v-if="day.dateObj <= today0">
                <div v-if="day.emotionImg" class="emotion-icon-wrapper" @click="goToDailyLog(day.dateString)">
                  <img :src="day.emotionImg" alt="mood" />
                </div>
                <div v-else class="empty-cell" @click="goToDailyLog(day.dateString)" style="cursor: pointer;"></div>
              </template>
            </div>
          </div>
        </div>

        <!-- 섹션 2 -->
        <div class="button-section">
          <button @click="goToWeeklyAnalysis" class="action-btn">
            7일 한번에
          </button>
          <button @click="router.push('/monthly')" class="action-btn">
            달력으로
          </button>
        </div>

        <!-- 섹션 3 -->
        <div class="records-section">
          <template v-for="(day, index) in days" :key="day.dateString">
            <div
              v-if="day.dateObj <= today0"
              class="record-box-wrapper"
              @click="goToDailyLog(day.dateString)"
            >
              <div class="record-box">
                <p>
                  <span class="record-day">{{ formatDate(day.dateObj) }} {{ day.dayName }}요일  : </span>
                  <span class="record-text">
                    {{
                      getShortComment(day.dateObj, day.dateString)
                        ?? '이 날은 기록이 없어요...'
                    }}
                  </span>
                </p>
              </div>
              <div class="dots" v-if="index < days.length - 1 && days[index+1].dateObj <= today0">
                <p>  </p>
              </div>
            </div>
          </template>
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
/* ---- background ---- */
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

/* nav button (circle glass) */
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

/* date pill (glass) */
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

/* ---- section card (main glass area) ---- */
.section-card {
  background: var(--glass-bg);
  border-radius: 1.3rem;
  padding: 1rem 1rem 1.1rem;
  margin-bottom: 1rem;

  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);

  position: relative;
  overflow: hidden;
}
.section-card::before {
  content: "";
  position: absolute;
  left: -20%;
  top: -40%;
  width: 140%;
  height: 140%;
  background: radial-gradient(
    circle at 20% 20%,
    rgba(255,255,255,0.55),
    rgba(255,255,255,0) 55%
  );
  pointer-events: none;
}

/* ---- weekdays ---- */
.weekdays-bar {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0.6rem;
  margin-bottom: 0.9rem;
}

.weekday {
  height: 36px;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: 0 10px 18px rgba(0,0,0,0.06);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  display: flex;
  align-items: center;
  justify-content: center;

  color: var(--foreground);
  font-size: 0.9rem;
  font-weight: 800;
}

/* ---- buttons ---- */
.button-section {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1rem;
  align-items: center;
}

.action-btn {
  height: 44px;
  padding: 0 1.2rem;
  border-radius: 999px;

  background: rgba(248, 232, 189, 0.397); /* 웜 베이지 */
  color: #6b4f3f;
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: 0 12px 22px rgba(0,0,0,0.08);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  font-weight: 800;
  transition: transform 0.12s, box-shadow 0.12s;
}
.action-btn:hover { transform: translateY(-1px); }
.action-btn:active { transform: translateY(0); box-shadow: 0 7px 14px rgba(0,0,0,0.08); }

/* ---- emotions ---- */
.emotions-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0.6rem;
  justify-items: center;
}

.emotion-cell {
  width: 100%;
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.emotion-icon-wrapper {
  width: 100%;
  height: 100%;
  border-radius: 999px;
  overflow: hidden;

  background: rgba(255,255,255,0.85);
  border: 2px solid rgba(0,0,0,0.07);
  box-shadow: 0 12px 22px rgba(0,0,0,0.10);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  transition: transform 0.12s, box-shadow 0.12s;
}
.emotion-icon-wrapper:hover { transform: translateY(-2px) scale(1.03); }
.emotion-icon-wrapper:active { transform: translateY(0) scale(0.99); box-shadow: 0 7px 14px rgba(0,0,0,0.10); }

.emotion-icon-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.empty-cell {
  width: 100%;
  height: 100%;
  border-radius: 999px;

  background: rgba(0,0,0,0.03);
  border: 2px dashed rgba(0,0,0,0.10);
}

/* optional: if you use it */
.empty-cell.is-selected-empty {
  border-color: rgba(166, 124, 107, 0.55);
  background: rgba(166, 124, 107, 0.10);
}

/* ---- records ---- */
.record-box-wrapper {
  margin-bottom: 0.65rem;
  cursor: pointer;
}

.record-box-wrapper:hover .record-box {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(0,0,0,0.08);
}

.record-box {
  background: rgba(255, 255, 255, 0.68);
  border-radius: 1.1rem;
  padding: 1rem 1.1rem;

  border: 1px solid rgba(255,255,255,0.30);
  box-shadow: 0 10px 22px rgba(0,0,0,0.06);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);

  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.record-day {
  font-weight: 800;
  color: var(--primary);
  letter-spacing: -0.02em;
}

.record-text {
  color: var(--foreground);
  opacity: 0.9;
  line-height: 1.35;
}

/* ---- ad banner (glass) ---- */
.ad-banner {
  position: fixed;
  bottom: 70px;
  left: 50%;
  transform: translateX(-50%);
  width: min(420px, 100vw);
  height: 53px;
  z-index: 10;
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
/* ---- error ---- */
.error-msg {
  margin: 0.25rem 0 1rem;
  font-size: 0.85rem;
  color: #b00020;
  font-weight: 600;
}
</style>
