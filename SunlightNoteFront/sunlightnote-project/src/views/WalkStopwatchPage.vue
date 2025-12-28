<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'
import { startWalk, endWalk } from '@/api/walklog'

const store = useAppStore()

const isWalking = ref(false)
const isPaused = ref(false)
const seconds = ref(0)
let interval = null

// 서버 산책 세션 id
const currentWalkLogId = ref(null)
const showEndModal = ref(false)

// 날짜 YYYY-MM-DD
const pad2 = (n) => String(n).padStart(2, '0')
const toLocalDateStr = (d) => `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`

const petalCount = 6
const secondsPerPetal = 10 * 60 // 10분

const activePetals = computed(() => Math.min(Math.floor(seconds.value / secondsPerPetal), petalCount))

const flowerImages = [
  new URL('@/assets/flower/flower_1.svg', import.meta.url).href,
  new URL('@/assets/flower/flower_2.svg', import.meta.url).href,
  new URL('@/assets/flower/flower_3.svg', import.meta.url).href,
  new URL('@/assets/flower/flower_4.svg', import.meta.url).href,
  new URL('@/assets/flower/flower_5.svg', import.meta.url).href,
  new URL('@/assets/flower/flower_6.svg', import.meta.url).href,
  new URL('@/assets/flower/flower_7.svg', import.meta.url).href
]

const currentFlowerImage = computed(() => flowerImages[activePetals.value])

const formatTime = (totalSeconds) => {
  const mins = Math.floor(totalSeconds / 60)
  const secs = totalSeconds % 60
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

const startTimer = () => {
  if (interval) clearInterval(interval)
  interval = setInterval(() => {
    seconds.value += 1
  }, 1000)
}

const stopTimer = () => {
  if (interval) clearInterval(interval)
  interval = null
}

const handleStart = async () => {
  if (isWalking.value) return

  const date = toLocalDateStr(new Date())

  // UI 먼저 잠그기
  isWalking.value = true
  isPaused.value = false
  store.setWalkingState(true)

  try {
    const res = await startWalk({ date })
    // axios 기준 res.data
    currentWalkLogId.value = res?.data?.id ?? null

    if (!currentWalkLogId.value) {
      throw new Error('WALK_LOG_ID_MISSING')
    }

    startTimer()
  } catch (e) {
    // 실패 시 롤백
    stopTimer()
    isWalking.value = false
    isPaused.value = false
    store.setWalkingState(false)
    currentWalkLogId.value = null
    // 필요하면 공통 토스트/모달로 교체
    console.error(e)
    alert('산책 시작에 실패했어요. 다시 시도해 주세요.')
  }
}

const togglePause = () => {
  if (!isWalking.value) return

  if (isPaused.value) {
    isPaused.value = false
    startTimer()
  } else {
    isPaused.value = true
    stopTimer()
  }
}

const handleEnd = async () => {
  if (!isWalking.value) return
  if (!currentWalkLogId.value) {
    // 서버 세션 id가 없으면 end 호출 불가 → 안전 롤백
    stopTimer()
    isWalking.value = false
    isPaused.value = false
    store.setWalkingState(false)
    seconds.value = 0
    return
  }

  // UI 먼저 멈추기(중복 클릭 방지)
  stopTimer()
  const walkLogId = currentWalkLogId.value

  isWalking.value = false
  isPaused.value = false
  store.setWalkingState(false)

  try {
    await endWalk(walkLogId)

    // 필요하면 응답의 durationMinutes로 표시 갱신 가능
    // const ended = res.data

    currentWalkLogId.value = null
    // seconds.value = 0 // 모달 닫을때 초기화
    showEndModal.value = true
  } catch (e) {
    // 종료 실패면: “산책 중” 상태로 되돌릴지 / 그냥 멈출지 정책 필요
    // 여기서는 사용자가 다시 "끝!" 누를 수 있도록 상태를 복구하는 쪽
    console.error(e)
    alert('산책 종료에 실패했어요. 네트워크 확인 후 다시 시도해 주세요.')

    isWalking.value = true
    store.setWalkingState(true)
    // 일시정지 상태로 둬서 사용자가 재시도 가능하게
    isPaused.value = true
  }
}

const closeEndModal = () => {
  showEndModal.value = false
  seconds.value = 0
}

onUnmounted(() => {
  stopTimer()
  store.setWalkingState(false)
})
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="header-text">
          <h2>{{ isWalking ? (isPaused ? '일시정지 됨' : '산책 중...') : '산책 출발' }}</h2>
          <p>{{ isWalking ? '꽃잎이 다 채워질 때까지 걸어보세요!' : '산책을 시작해보세요!' }}</p>
        </div>

        <div class="timer-container">
          <div class="flower-ring">
          <img
            :src="currentFlowerImage"
            alt="walk timer flower"
            class="flower-image"
          />
          </div>

          <div class="center-circle">
            <div class="time-display">
              <p class="time">{{ formatTime(seconds) }}</p>
              <!-- <p class="petal-count">{{ activePetals }}/{{ petalCount }}</p> -->
            </div>
          </div>
        </div>

        <div class="info-text">
          <p>꽃잎 1개 = 10분 / 총 60분 타이머</p>
        </div>

        <div class="button-group">
          <button v-if="!isWalking" @click="handleStart" class="start-btn">
            시작하기
          </button>

          <template v-else>
            <button
              @click="togglePause"
              class="pause-btn"
              :class="{ 'resume-mode': isPaused }"
            >
              {{ isPaused ? '다시시작' : '일시정지' }}
            </button>
            <button @click="handleEnd" class="end-btn">
              끝!
            </button>
          </template>
        </div>

        <div v-if="isWalking" class="warning-box">
          <p>산책 중에는 다른 페이지로 이동할 수 없습니다</p>
        </div>
      </div>
    </div>

    <div class="ad-banner">
      <p>광고란</p>
    </div>

    <!-- Complete Modal -->
    <div v-if="showEndModal" class="modal-overlay">
      <div class="modal-card">
        <h3>산책 완료!</h3>
        <p>오늘의 기록에 등록되었습니다🌿<br>
          산책 시간: {{ formatTime(seconds) }}</p>
        <button @click="closeEndModal" class="modal-confirm-btn">확인</button>
      </div>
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

.header-text {
  text-align: center;
  margin-bottom: 2rem;
}

.header-text h2 {
  margin-bottom: 0.5rem;
}

.header-text p {
  color: var(--muted-foreground);
  font-size: 0.875rem;
}

.flower-ring {
  position: relative;
  width: 230px;
  height: 230px;
  border-radius: 50%;

  /* 바깥 링 */
  border: 1.5px solid rgba(0, 0, 0, 0.12);

  display: flex;
  align-items: center;
  justify-content: center;
}

.flower-ring::before {
  content: "";
  position: absolute;
  inset: 6px; /* 링 간격 */
  border-radius: 50%;

  /* 안쪽 링 */
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.timer-container {
  width: 100%;
  max-width: 20rem;
  margin: 0 auto 0rem;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.center-circle {
  position: relative;
  width: 8rem;
  height: 8rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.time-display {
  text-align: center;
}

.time {
  font-size: 4rem;
}

.petal-count {
  font-size: 0.75rem;
  color: var(--muted-foreground);
  margin-top: 0.25rem;
}

.info-text {
  text-align: center;
  margin-bottom: 1.5rem;
}

.info-text p {
  font-size: 18px;
  /* color: var(--muted-foreground); */
}

.button-group {
  display: flex;
  gap: 0.75rem;
}

/* 공통 버튼 */
.start-btn,
.pause-btn,
.end-btn {
  flex: 1;
  padding: 1rem;
  border-radius: 0.75rem;
  border: none;
  color: #fff;

  /* glass hint */
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);

  /* 과하지 않은 반투명 광 */
  background-clip: padding-box;

  /* 볼록하지만 절제된 그림자 */
  box-shadow:
    0 6px 12px rgba(0, 0, 0, 0.16),
    inset 0 1px 0 rgba(255, 255, 255, 0.25);

  transition:
    box-shadow 0.12s ease,
    transform 0.12s ease;
}

/* 배경색 유지 */
.start-btn {
  background-color: color-mix(in srgb, #a3c585 88%, white 12%);;
}

.pause-btn {
  background-color: color-mix(in srgb, var(--muted) 88%, white 12%);
}

.pause-btn.resume-mode {
  background-color: color-mix(in srgb, #a3c585 88%, white 12%);
}

.end-btn {
  background-color: color-mix(in srgb, var(--destructive) 88%, white 12%);
}

/* hover: 거의 변화 없음 */
.start-btn:hover,
.pause-btn:hover,
.end-btn:hover {
  filter: brightness(0.98);
}

/* active: 눌림만 명확 */
.start-btn:active,
.pause-btn:active,
.end-btn:active {
  transform: translateY(1px);
  box-shadow:
    inset 4px 4px 8px rgba(0, 0, 0, 0.25),
    inset -4px -4px 8px rgba(255, 255, 255, 0.15);
}


.warning-box {
  margin-top: 1rem;
  padding: 1rem;
  background-color: #FEF9C3;
  border: 1px solid #FDE047;
  border-radius: 0.5rem;
  text-align: center;
}

.warning-box p {
  font-size: 0.875rem;
  color: #854D0E;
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

/* Modal Styles */
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(4px);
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
</style>
