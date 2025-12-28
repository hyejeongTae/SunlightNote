<!-- src/views/WeeklyAnalysisPage.vue -->
<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'
import { getWeeklyAnalysis } from '@/api/weeklysummary'

const router = useRouter()
const route = useRoute()
const store = useAppStore()

const weekDays = ['일', '월', '화', '수', '목', '금', '토']

// ===== 날짜 유틸 (로컬 기준 YYYY-MM-DD) =====
const toLocalISODate = (date) => {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  const offset = d.getTimezoneOffset() * 60000
  return new Date(d.getTime() - offset).toISOString().split('T')[0]
}

const parseLocalISODate = (str) => {
  const [y, m, d] = str.split('-').map(Number)
  return new Date(y, m - 1, d)
}

const startOfWeekSunday = (date) => {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  d.setDate(d.getDate() - d.getDay())
  return d
}

// joinDate 파싱 (YYYY.MM.DD / YYYY-MM-DD 대응)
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

// 현재 분석 중인 주
const currentWeek = ref(new Date())

// ✅ analysis API 결과: List<Map<Integer,Integer>> (0~5)
const weeklyAnalysisRaw = ref([]) // length 6 기대
const isLoading = ref(false)
const error = ref('')

// startDate 쿼리 → 주 동기화
watch(
  () => route.query.startDate,
  (newDate) => {
    currentWeek.value = newDate ? parseLocalISODate(newDate) : new Date()
  },
  { immediate: true }
)

// 주간(일~토) 기본 배열
const weeklyData = computed(() => {
  const start = startOfWeekSunday(currentWeek.value)

  return Array.from({ length: 7 }, (_, i) => {
    const date = new Date(start)
    date.setDate(start.getDate() + i)

    const dateString = toLocalISODate(date)
    return {
      dayName: weekDays[i],
      dateObj: date,
      dateString,
      dayOfMonth: date.getDate()
    }
  })
})

// 헤더 날짜 범위
const headerTitle = computed(() => {
  const s = weeklyData.value[0].dateObj
  const e = weeklyData.value[6].dateObj
  return `${s.getMonth() + 1}.${String(s.getDate()).padStart(2, '0')} - ${e.getMonth() + 1}.${String(e.getDate()).padStart(2, '0')}`
})

// 주 이동 가능 여부 확인
const canGoPrev = computed(() => {
  // store.joinDate 사용 ('YYYY-MM-DD' 가정)
  const joinDateStr = store.joinDate
  const joinDate = parseJoinDate(joinDateStr)
  if (!joinDate) return true
  // 현재 주의 시작일 > 가입일의 주 시작일 => 이전 이동 가능
  return startOfWeekSunday(weeklyData.value[0].dateObj) > startOfWeekSunday(joinDate)
})

const canGoNext = computed(() => {
  return weeklyData.value[6].dateObj < today0.value
})

// 주 이동 및 쿼리 동기화
const syncQueryStartDate = (date) => {
  const startDate = toLocalISODate(startOfWeekSunday(date))
  if (route.query.startDate === startDate) return

  router.replace({
    path: route.path,
    query: { ...route.query, startDate }
  })
}

const prevWeek = () => {
  if (!canGoPrev.value) return
  currentWeek.value = new Date(currentWeek.value.setDate(currentWeek.value.getDate() - 7))
  syncQueryStartDate(currentWeek.value)
}

const nextWeek = () => {
  if (!canGoNext.value) return
  currentWeek.value = new Date(currentWeek.value.setDate(currentWeek.value.getDate() + 7))
  syncQueryStartDate(currentWeek.value)
}

// ✅ 백엔드 analysis는 "끝 날짜(day)" 기준 7일치
const fetchWeeklyAnalysis = async () => {
  try {
    error.value = ''
    isLoading.value = true

    const endDateObj = weeklyData.value[6]?.dateObj || new Date()
    const y = endDateObj.getFullYear()
    const m = endDateObj.getMonth() + 1
    const d = endDateObj.getDate()

    const res = await getWeeklyAnalysis(y, m, d)
    weeklyAnalysisRaw.value = Array.isArray(res.data) ? res.data : []
  } catch (e) {
    weeklyAnalysisRaw.value = []
    error.value = '주간 분석을 불러오지 못했어요.'
  } finally {
    isLoading.value = false
  }
}

watch(
  () => route.query.startDate,
  () => {
    fetchWeeklyAnalysis()
  },
  { immediate: true }
)

// ========== raw 접근 유틸 ==========
// result.get(x) => 0: 수면, 1: 물, 2: 산책, 3: 탄수, 4: 단백질, 5: 지방
const getMapAt = (idx) => {
  const arr = weeklyAnalysisRaw.value
  if (!Array.isArray(arr) || !arr[idx] || typeof arr[idx] !== 'object') return {}
  return arr[idx]
}

const sleepMap = computed(() => getMapAt(0))
const waterMap = computed(() => getMapAt(1))
const walkMap = computed(() => getMapAt(2))
const carbMap = computed(() => getMapAt(3))
const proMap = computed(() => getMapAt(4))
const fatMap = computed(() => getMapAt(5))

// 단위/표시용 변환
const minutesToHours1 = (min) => {
  const v = Number(min) || 0
  return Math.round((v / 60) * 10) / 10 // 소수 1자리
}

// 차트 데이터 생성 (주 7일 순서 고정)
const buildSeries = (valueGetter) =>
  weeklyData.value.map((day) => ({
    day: day.dayName,
    value: valueGetter(day.dayOfMonth)
  }))

// sleep: 분 -> 시간(소수1)
const sleepChartData = computed(() =>
  buildSeries((dom) => minutesToHours1(sleepMap.value[dom] ?? 0))
)

// water: 컵
const waterChartData = computed(() =>
  buildSeries((dom) => Number(waterMap.value[dom] ?? 0))
)

// walk: 분 -> 분 그대로(너가 원하면 시간으로 바꿔도 됨)
const walkChartData = computed(() =>
  buildSeries((dom) => Number(walkMap.value[dom] ?? 0))
)

// nutrients: g
const carbChartData = computed(() =>
  buildSeries((dom) => Number(carbMap.value[dom] ?? 0))
)
const proChartData = computed(() =>
  buildSeries((dom) => Number(proMap.value[dom] ?? 0))
)
const fatChartData = computed(() =>
  buildSeries((dom) => Number(fatMap.value[dom] ?? 0))
)

const getMax = (data, min) => Math.max(min, ...data.map((d) => d.value))

const sleepMax = computed(() => getMax(sleepChartData.value, 12)) // 시간 기준
const waterMax = computed(() => getMax(waterChartData.value, 10))
const walkMax = computed(() => getMax(walkChartData.value, 60)) // 분 기준(기본 60)
const carbMax = computed(() => getMax(carbChartData.value, 300))
const proMax = computed(() => getMax(proChartData.value, 200))
const fatMax = computed(() => getMax(fatChartData.value, 200))

// 뒤로가기
const handleBack = () => {
  router.push({ path: '/weekly', query: { startDate: weeklyData.value[0].dateString } })
}
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="top-bar">
          <button @click="handleBack" class="back-btn">← 주간으로</button>
        </div>

        <div class="header">
          <button
            @click="prevWeek"
            class="nav-btn"
            :disabled="!canGoPrev"
            :style="{ opacity: canGoPrev ? 1 : 0.3 }"
          >‹</button>

          <h2>{{ headerTitle }}</h2>

          <button
            @click="nextWeek"
            class="nav-btn"
            :disabled="!canGoNext"
            :style="{ opacity: canGoNext ? 1 : 0.3 }"
          >›</button>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <div class="charts-section">
          <div class="chart-card">
            <h3>수면 시간 (시간)</h3>
            <div class="simple-chart">
              <div v-for="(data, idx) in sleepChartData" :key="idx" class="chart-bar">
                <div class="bar-container" :style="{ height: '150px' }">
                  <div class="bar" :style="{ height: `${(data.value / sleepMax) * 100}%`, backgroundColor: '#DDE2E8' }">
                    <span class="bar-value" v-if="data.value > 0">{{ data.value }}</span>
                  </div>
                </div>
                <span class="bar-label">{{ data.day }}</span>
              </div>
            </div>
          </div>

          <div class="chart-card">
            <h3>물 섭취량 (컵)</h3>
            <div class="simple-chart">
              <div v-for="(data, idx) in waterChartData" :key="idx" class="chart-bar">
                <div class="bar-container" :style="{ height: '150px' }">
                  <div class="bar" :style="{ height: `${(data.value / waterMax) * 100}%`, backgroundColor: '#83C5E8' }">
                    <span class="bar-value" v-if="data.value > 0">{{ data.value }}</span>
                  </div>
                </div>
                <span class="bar-label">{{ data.day }}</span>
              </div>
            </div>
          </div>

          <div class="chart-card">
            <h3>산책 시간 (분)</h3>
            <div class="simple-chart">
              <div v-for="(data, idx) in walkChartData" :key="idx" class="chart-bar">
                <div class="bar-container" :style="{ height: '150px' }">
                  <div class="bar" :style="{ height: `${(data.value / walkMax) * 100}%`, backgroundColor: '#7BCB6B' }">
                    <span class="bar-value" v-if="data.value > 0">{{ data.value }}</span>
                  </div>
                </div>
                <span class="bar-label">{{ data.day }}</span>
              </div>
            </div>
          </div>

          <div class="chart-card">
            <h3>탄수화물 (g)</h3>
            <div class="simple-chart">
              <div v-for="(data, idx) in carbChartData" :key="idx" class="chart-bar">
                <div class="bar-container" :style="{ height: '150px' }">
                  <div class="bar" :style="{ height: `${(data.value / carbMax) * 100}%`, backgroundColor: '#C18A74' }">
                    <span class="bar-value" v-if="data.value > 0">{{ data.value }}</span>
                  </div>
                </div>
                <span class="bar-label">{{ data.day }}</span>
              </div>
            </div>
          </div>

          <div class="chart-card">
            <h3>단백질 (g)</h3>
            <div class="simple-chart">
              <div v-for="(data, idx) in proChartData" :key="idx" class="chart-bar">
                <div class="bar-container" :style="{ height: '150px' }">
                  <div class="bar" :style="{ height: `${(data.value / proMax) * 100}%`, backgroundColor: '#A67C6B' }">
                    <span class="bar-value" v-if="data.value > 0">{{ data.value }}</span>
                  </div>
                </div>
                <span class="bar-label">{{ data.day }}</span>
              </div>
            </div>
          </div>

          <div class="chart-card">
            <h3>지방 (g)</h3>
            <div class="simple-chart">
              <div v-for="(data, idx) in fatChartData" :key="idx" class="chart-bar">
                <div class="bar-container" :style="{ height: '150px' }">
                  <div class="bar" :style="{ height: `${(data.value / fatMax) * 100}%`, backgroundColor: '#D9C2B8' }">
                    <span class="bar-value" v-if="data.value > 0">{{ data.value }}</span>
                  </div>
                </div>
                <span class="bar-label">{{ data.day }}</span>
              </div>
            </div>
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
.page-container {
  min-height: 100vh;
  background: linear-gradient(180deg, var(--background) 0%, rgba(0, 0, 0, 0.02) 100%);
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

/* ---- header (calendar처럼) ---- */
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
.header h2 {
  height: 44px;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.80);
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 10px 18px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);

  display: flex;
  align-items: center;
  justify-content: center;

  margin: 0;
  font-size: 1.05rem;
  font-weight: 800;
  letter-spacing: -0.02em;

  position: relative;
  overflow: hidden;
  text-align: center;
}
.header h2::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.65) 0%,
    rgba(255, 255, 255, 0.15) 40%,
    rgba(255, 255, 255, 0.00) 70%
  );
  pointer-events: none;
}

/* ---- charts ---- */
.charts-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.chart-card {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  border-radius: 0.75rem;
  padding: 1rem;

  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.chart-card h3 {
  margin-bottom: 1rem;
  font-size: 1rem;
  font-weight: 700;
  text-align: center;
}

/* 막대 차트도 calendar day-button 느낌으로 */
.simple-chart {
  display: flex;
  justify-content: space-around;
  gap: 0.5rem;
}

.chart-bar {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.bar-container {
  width: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 0.25rem 0;
}

.bar {
  width: 1rem;
  max-width: 20px;
  border-radius: 0.35rem 0.35rem 0 0;
  position: relative;
  min-height: 0;
  display: flex;
  justify-content: center;
  transition: height 0.5s ease-out;

  /* glass */
  background: rgba(255, 255, 255, 0.22);
  border: 1px solid rgba(255, 255, 255, 0.22);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
}

.bar-value {
  position: absolute;
  top: -1.25rem;
  font-size: 0.7rem;
  color: var(--muted-foreground);
  font-weight: 800;
}

.bar-label {
  margin-top: 0.5rem;
  font-size: 0.8rem;
  color: var(--muted-foreground);
}

/* ---- ad banner / error ---- */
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

.error-msg {
  margin: 0.25rem 0 1rem;
  font-size: 0.85rem;
  color: #b00020;
}
</style>
