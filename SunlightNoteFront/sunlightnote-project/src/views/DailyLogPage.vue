<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useLoadingStore } from '@/stores/loading'
import BottomNav from '@/components/BottomNav.vue'
import FoodSearchModal from '@/components/FoodSearchModal.vue'
import WalkTimeModal from '@/components/WalkTimeModal.vue'
import AlertModal from '@/components/AlertModal.vue'

import { getDailyLog, createDailyLog, updateDailyLog } from '@/api/dailylog'
import { createDailyMeal, updateDailyMeal, uploadDailyMealImage, deleteDailyMealImage } from '@/api/dailymeal'
import { getCurrentWeather } from '@/api/weather'
import { checkEgg } from '@/api/egg'

import happyEmoji from '@/assets/icons/icon_png/1.png'
import neutralEmoji from '@/assets/icons/icon_png/2.png'
import sadEmoji from '@/assets/icons/icon_png/3.png'
import cupImage1 from '@/assets/icons/icon_svg/water-1.svg'
import cupImage2 from '@/assets/icons/icon_svg/water-2.svg'
import walkImage from '@/assets/icons/icon_svg/walk.svg'

const router = useRouter()
const route = useRoute()
const store = useAppStore()
const loadingStore = useLoadingStore()

const pad2 = (n) => String(n).padStart(2, '0')
const now = new Date()
const localTodayStr = `${now.getFullYear()}-${pad2(now.getMonth() + 1)}-${pad2(now.getDate())}`

const targetDateStr = route.query.date || localTodayStr
const targetDate = new Date(targetDateStr)

const dateText = targetDate
  .toLocaleDateString('ko-KR', { year: 'numeric', month: '2-digit', day: '2-digit', weekday: 'short' })
  .replace(/\.\s?/g, '.')
  .toUpperCase()

const selectedMood = ref(null)
const sleepHours = ref(9)
const waterCount = ref(6)
const dailyComment = ref('')

const dailyLogId = ref(null)
const hasExistingLog = ref(false)

// 식단 데이터
const meals = ref({
  breakfast: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null },
  lunch: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null },
  dinner: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null },
  snack: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null }
})

const mealTypeMap = {
  breakfast: 'BREAKFAST',
  lunch: 'LUNCH',
  dinner: 'DINNER',
  snack: 'SNACK'
}

// 날씨 데이터
const weather = ref({
  iconCode: null,
  temp: null
})

const showFoodModal = ref(false)
const showWalkTimeModal = ref(false)
const showAlert = ref(false)
const alertMessage = ref('')
const currentMealType = ref(null)

const moods = [
  { type: 'happy', emoji: happyEmoji, color: '#7BCB6B' },
  { type: 'neutral', emoji: neutralEmoji, color: '#83C5E8' },
  { type: 'sad', emoji: sadEmoji, color: '#DDE2E8' }
]

const openFoodModal = (type) => {
  currentMealType.value = type
  showFoodModal.value = true
}

const handleFoodSelect = (food) => {
  if (currentMealType.value) {
    meals.value[currentMealType.value].foods.push(food)
  }
  showFoodModal.value = false
}

const removeFood = (type, index) => {
  meals.value[type].foods.splice(index, 1)
}

const handleImageUpload = (event, type) => {
  const file = event.target.files?.[0]
  if (!file) return

  // 10MB Limit Check
  const maxSize = 10 * 1024 * 1024
  if (file.size > maxSize) {
    alertMessage.value = '이미지 용량은 10MB를 초과할 수 없습니다.'
    showAlert.value = true
    event.target.value = ''
    return
  }

  meals.value[type].imageFile = file

  const reader = new FileReader()
  reader.onload = (e) => {
    meals.value[type].imagePreview = e.target.result
  }
  reader.readAsDataURL(file)
}

const removeImage = async (type) => {
  const id = meals.value[type].dailyMealId
  try {
    if (id) {
      await deleteDailyMealImage(id)
    }
    meals.value[type].imagePreview = null
    meals.value[type].imageFile = null
    meals.value[type].imageUrl = null
  } catch (e) {
    console.error('이미지 삭제 실패', e)
  }
}

const mealImageSrc = (type) => meals.value[type].imagePreview || meals.value[type].imageUrl

const walkTimeDisplay = computed(() => {
  const totalSeconds = store.walkTime || 0
  const h = Math.floor(totalSeconds / 3600)
  const m = Math.floor((totalSeconds % 3600) / 60)
  return `${h}:${String(m).padStart(2, '0')}`
})

const handleWalkTimeSave = (seconds) => {
  store.walkTime = seconds
}

const getLocationOnce = () =>
  new Promise((resolve) => {
    if (!navigator.geolocation) return resolve({ lat: null, lon: null })
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lat: pos.coords.latitude, lon: pos.coords.longitude }),
      () => resolve({ lat: null, lon: null }),
      { enableHighAccuracy: false, timeout: 5000 }
    )
  })

const fetchWeatherIfPossible = async () => {
  const { lat, lon } = await getLocationOnce()
  if (lat == null || lon == null) return

  try {
    const { data } = await getCurrentWeather(lat, lon)
    weather.value = {
      iconCode: data?.icon ?? null,
      temp: data?.temp ?? null
    }
  } catch (e) {
    // ignore
  }
}

const applyDailyLogToUI = (data) => {
  dailyLogId.value = data?.id ?? null
  hasExistingLog.value = !!dailyLogId.value

  selectedMood.value = data?.emotion ?? null
  sleepHours.value = Math.round((data?.sleepMinutes ?? 0) / 60)
  waterCount.value = data?.waterIntakeCup ?? 0
  dailyComment.value = data?.comment ?? ''

  store.walkTime = (data?.totalWalkMinutes ?? 0) * 60

  if (data?.weatherIcon || data?.weatherTemp != null) {
    weather.value = {
      iconCode: data.weatherIcon ?? null,
      temp: data.weatherTemp ?? null
    }
  }

  const next = {
    breakfast: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null },
    lunch: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null },
    dinner: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null },
    snack: { foods: [], imageUrl: null, imagePreview: null, imageFile: null, dailyMealId: null }
  }

  for (const m of data?.meals ?? []) {
    const key =
      m.mealType === 'BREAKFAST' ? 'breakfast' :
      m.mealType === 'LUNCH' ? 'lunch' :
      m.mealType === 'DINNER' ? 'dinner' :
      m.mealType === 'SNACK' ? 'snack' : null
    if (!key) continue

    next[key].dailyMealId = m.id
    next[key].imageUrl = m.imageUrl ?? null

    next[key].foods = (m.foods ?? []).map((f) => {
      const name = f.meal?.name ?? f.customMeal ?? '음식'
      return {
        mealId: f.mealId ?? null,
        mealName: f.meal?.name ?? null,
        customMeal: f.customMeal ?? null,
        carbs: f.carbs ?? null,
        pro: f.pro ?? null,
        fat: f.fat ?? null,
        name
      }
    })
  }

  meals.value = next
}

const buildDailyLogPayload = ({ lat = null, lon = null } = {}) => ({
  date: targetDateStr,
  emotion: selectedMood.value,
  sleepMinutes: Number(sleepHours.value) * 60,
  waterIntakeCup: Number(waterCount.value),
  totalWalkMinutes: Math.floor((store.walkTime || 0) / 60),
  comment: dailyComment.value,
  commentShort: null,
  lat,
  lon
})

const normalizeFoodItem = (food) => {
  if (food && typeof food === 'object') {
    if (food.mealId) {
      return {
        mealId: food.mealId,
        mealName: food.mealName ?? null,
        customMeal: null,
        carbs: food.carbs ?? null,
        pro: food.pro ?? null,
        fat: food.fat ?? null
      }
    }

    if (food.mealName) {
      return {
        mealId: null,
        mealName: food.mealName,
        customMeal: null,
        carbs: food.carbs ?? null,
        pro: food.pro ?? null,
        fat: food.fat ?? null
      }
    }

    if (food.customMeal || food.name) {
      return { customMeal: food.customMeal ?? food.name }
    }
  }

  if (typeof food === 'string') return { customMeal: food }
  return { customMeal: '음식' }
}

const buildDailyMealPayload = (typeKey, logId) => ({
  dailyLogId: logId,
  date: targetDateStr,
  mealType: mealTypeMap[typeKey],
  foods: (meals.value[typeKey].foods ?? []).map(normalizeFoodItem)
})

// ---- load ----
const loadDailyLogFromServer = async () => {
  loadingStore.start()
  try {
    const { data } = await getDailyLog(targetDateStr)
    applyDailyLogToUI(data)
    if (data) {
      store.registerDailyLog(data)
      // 만약 오늘 날짜이고 이미 로그가 있다면, 조회 페이지로 이동 (작성 페이지 진입 방지)
      // 단, query에 edit=true 같은게 있다면 편집 허용할 수도 있겠지만 유저 요청대로 일단 조회로 넘김
      if (targetDateStr === localTodayStr && !route.query.edit) {
         router.replace('/daily/today')
      }
    }
  } catch (e) {
    hasExistingLog.value = false
    dailyLogId.value = null
  } finally {
    loadingStore.stop()
  }
}

// ---- save ----
// ---- save ----
const saveDailyLogUpsert = async () => {
  const { lat, lon } = await getLocationOnce()

  if (!hasExistingLog.value || !dailyLogId.value) {
    const { data } = await createDailyLog(buildDailyLogPayload({ lat, lon }))
    dailyLogId.value = data?.id ?? null
    hasExistingLog.value = !!dailyLogId.value
    if (data) store.registerDailyLog(data)
    // 첫 로그 부화 여부 포함 반환
    return { id: dailyLogId.value, isHatched: data?.isHatched ?? false }
  }

  const { data } = await updateDailyLog(dailyLogId.value, buildDailyLogPayload({ lat, lon }))
  dailyLogId.value = data?.id ?? dailyLogId.value
  if (data) store.registerDailyLog(data)
  return { id: dailyLogId.value, isHatched: false }
}

const upsertMealsAndImages = async (logId) => {
  const typeKeys = ['breakfast', 'lunch', 'dinner', 'snack']

  for (const typeKey of typeKeys) {
    const cur = meals.value[typeKey]
    const payload = buildDailyMealPayload(typeKey, logId)

    if (cur.dailyMealId) {
      const { data } = await updateDailyMeal(cur.dailyMealId, payload)
      cur.dailyMealId = data?.id ?? cur.dailyMealId
    } else {
      const { data } = await createDailyMeal(payload)
      cur.dailyMealId = data?.id ?? cur.dailyMealId
    }

    if (cur.dailyMealId && cur.imageFile) {
      const { data } = await uploadDailyMealImage(cur.dailyMealId, cur.imageFile)
      if (data?.imageUrl) cur.imageUrl = data.imageUrl
      cur.imageFile = null
      cur.imagePreview = null
    }
  }
}

const handleRegister = async () => {
  if (!selectedMood.value) {
    alert('오늘의 감정을 선택해주세요!')
    return
  }

  // ✅ 클릭 즉시 로딩 표시
  loadingStore.start()

  try {
    const { id: logId, isHatched } = await saveDailyLogUpsert()
    if (!logId) throw new Error('dailyLogId is null')

    await upsertMealsAndImages(logId)

    // Backend에서 첫 로그 부화 처리된 경우
    if (isHatched) {
      await router.push('/egg-hatch')
      return
    }

    if (targetDateStr === localTodayStr) {
      try {
        const { data } = await checkEgg()
        // data === 1 (7일 부화) -> backend가 처리했을 수 있음, 확인 필요
        // data === 2 (알 지급)
        if (data === 1) {
           // deprecated for first log, but valid for 7-day log
           await router.push('/egg-hatch')
           return
        }
        if (data === 2) {
          await router.push('/egg-reward')
          return
        }
      } catch (e) {
        // ignore egg error
      }
      // (기존 동작: 추천 생성 호출 없음)
    }

    alert('데일리 로그가 등록되었습니다!')
    await router.push(
      targetDateStr === localTodayStr
        ? '/daily/today'
        : { path: '/daily/view', query: { date: targetDateStr } }
    )
  } catch (e) {
    alert('저장에 실패했습니다.')
  } finally {
    // 라우터 afterEach에서도 stop되지만,
    // 클릭 즉시 start를 걸었으니 안전하게 여기서도 stop
    loadingStore.stop()
  }
}

onMounted(async () => {
  await loadDailyLogFromServer()

  if (!hasExistingLog.value || !weather.value?.iconCode) {
    await fetchWeatherIfPossible()
  }
})
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="date-header">
          <h2>{{ dateText }}</h2>
        </div>

        <div class="top-info">
          <!-- 날씨 -->
          <div
            class="weather-badge"
            v-if="weather.iconCode || weather.temp != null"
          >
            <img
              v-if="weather.iconCode"
              class="weather-icon-img"
              :src="`https://openweathermap.org/img/wn/${weather.iconCode}@2x.png`"
              alt="weather"
            />
            <span class="weather-temp">
              {{ weather.temp != null ? `${Math.round(weather.temp)}°` : '' }}
            </span>
          </div>

          <!-- 산책 시간 -->
          <div class="time-badge" @click="showWalkTimeModal = true" style="cursor: pointer;">
            <span><img :src="walkImage" alt="walk" class="walk-icon" /></span>
            <span>산책</span>
            <span class="time-text">{{ walkTimeDisplay }}</span>
          </div>
        </div>

        <!-- 오늘 감정 -->
        <div class="section-card">
          <div class="section-label">오늘 감정</div>
          <div class="mood-selector">
            <button
              v-for="mood in moods"
              :key="mood.type"
              @click="selectedMood = mood.type"
              :class="['mood-btn', { active: selectedMood === mood.type }]"
              :style="{ backgroundColor: mood.color }"
              type="button"
            >
              <img :src="mood.emoji" :alt="mood.type" class="icon-mood" />
            </button>
          </div>
        </div>

        <!-- 잠 -->
        <div class="section-card">
          <div class="section-label">잠</div>
          <div class="range-display">
            <span>0H</span>
            <span class="value-box">{{ sleepHours }}H</span>
            <span>15H</span>
          </div>
          <input v-model="sleepHours" type="range" min="0" max="15" class="range-slider" />
        </div>

        <!-- 물 -->
        <div class="section-card">
          <div class="section-label">물 (1컵 = 250ml) : {{ waterCount * 250 }}ml</div>
          <div class="water-grid">
            <button
              v-for="i in 16"
              :key="i"
              @click="waterCount = i"
              :class="['water-drop', { active: i <= waterCount }]"
              type="button"
            >
              <img :src="i <= waterCount ? cupImage2 : cupImage1" alt="water-cup" class="cup-icon" />
            </button>
          </div>
        </div>

        <!-- 식단 기록 -->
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
                <button @click="openFoodModal(type)" class="add-food-btn" type="button">+ 추가</button>
              </div>

              <div class="meal-row">
                <!-- 이미지 업로드 -->
                <div class="image-upload-area left-square">
                  <div v-if="mealImageSrc(type)" class="image-preview">
                    <img :src="mealImageSrc(type)" alt="Meal" />
                    <button @click="removeImage(type)" class="remove-image" type="button">×</button>
                  </div>

                  <div v-else class="upload-btn-wrapper">
                    <input
                      :id="`file-${type}`"
                      type="file"
                      accept="image/*"
                      class="file-input"
                      style="display: none"
                      @change="(e) => handleImageUpload(e, type)"
                    />
                    <label :for="`file-${type}`" class="upload-label">📷</label>
                  </div>
                </div>

                <!-- 음식 리스트 -->
                <div class="meal-food-area">
                  <div v-if="meals[type].foods.length > 0" class="food-list">
                    <span v-for="(food, idx) in meals[type].foods" :key="idx" class="food-tag">
                      {{ typeof food === 'object' ? (food.name ?? food.customMeal ?? food.mealName ?? '음식') : food }}
                      <button @click="removeFood(type, idx)" class="remove-food" type="button">×</button>
                    </span>
                  </div>
                  <div v-else class="no-food">
                    {{ type === 'breakfast' ? '하루의 시작!\n무엇으로 에너지를 채웠나요?' : type === 'lunch' ? '든든한 점심시간!\n어떤 메뉴를 즐겼나요?' : type === 'dinner' ? '하루의 마무리!\n따뜻한 저녁시간이었나요?' : '꿀같은 휴식! 어떤 간식을 먹었나요?' }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 하루 코멘트 -->
        <div class="section-card">
          <div class="section-label">하루 코멘트</div>
          <div class="comment-box">
            <textarea v-model="dailyComment" placeholder="오늘 하루는 어땠나요?" class="comment-textarea" />
          </div>
        </div>

        <div class="register-btn-wrapper">
          <button @click="handleRegister" class="register-btn" type="button">등록</button>
        </div>
      </div>
    </div>

    <FoodSearchModal :show="showFoodModal" @close="showFoodModal = false" @select="handleFoodSelect" />

    <WalkTimeModal
      :show="showWalkTimeModal"
      :initial-seconds="store.walkTime || 0"
      @close="showWalkTimeModal = false"
      @save="handleWalkTimeSave"
    />

    <AlertModal
      :show="showAlert"
      :message="alertMessage"
      @close="showAlert = false"
    />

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

.weather-badge {
  background-color: var(--card);
  border-radius: 0.75rem;
  padding: 0.5rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  height: 2.5rem;
}

.weather-icon-img {
  width: 28px;
  height: 28px;
}

.time-badge {
  background-color: var(--card);
  border-radius: 0.75rem;
  padding: 0.5rem 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  height: 2.5rem;
  border: 3px solid #c18a74;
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
  transform: translateX(1rem);
}

.mood-btn {
  width: 5rem;
  height: 5rem;
  border-radius: 50%;
  font-size: 2rem;
  opacity: 0.6;
  transform: scale(1);
  transition: all 150ms;
}

.mood-btn.active {
  opacity: 1;
  transform: scale(1.1);
  box-shadow: 0 0 0 4px var(--primary), 0 0 0 6px white;
}

.range-display {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
  color: var(--muted-foreground);
}

.value-box {
  padding: 0.25rem 1rem;
  background-color: var(--background);
  border-radius: 0.5rem;
  color: var(--foreground);
  border: 3px solid #c18a74;
}

.range-slider {
  width: 100%;
  height: 0.5rem;
  background-color: var(--background);
  border-radius: 1rem;
  appearance: none;
  outline: none;
}

.range-slider::-webkit-slider-thumb {
  appearance: none;
  width: 1.25rem;
  height: 1.25rem;
  border-radius: 50%;
  background-color: var(--primary);
  cursor: pointer;
}

.walk-icon {
  width: 1.55rem;
  height: 1.55rem;
}

.water-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 0.75rem;
  justify-items: center;
}

.water-drop {
  font-size: 1.5rem;
  opacity: 0.3;
  transform: scale(0.9);
  transition: all 150ms;
}

.water-drop.active {
  opacity: 1;
  transform: scale(1);
}

/* Meal Styles */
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.meal-title {
  font-weight: 500;
  color: var(--foreground);
}

.add-food-btn {
  font-size: 0.875rem;
  color: var(--primary);
}

.meal-row {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
  margin-top: 0.5rem;
}

.image-upload-area.left-square {
  flex: 0 0 80px;
}

.meal-food-area {
  flex: 1;
  min-width: 0;
}

.left-square .upload-btn-wrapper,
.left-square .image-preview {
  width: 80px;
  height: 80px;
  border-radius: 0.5rem;
  overflow: hidden;
}

.left-square .image-preview {
  position: relative;
}

.left-square .image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.left-square .upload-label {
  width: 100%;
  height: 100%;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.food-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 0;
}

.food-tag {
  background-color: var(--background);
  padding: 0.25rem 0.5rem;
  border-radius: 0.25rem;
  font-size: 0.875rem;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.remove-food {
  color: var(--muted-foreground);
  font-size: 1rem;
  line-height: 1;
}

.no-food {
  color: var(--muted-foreground);
  font-size: 0.875rem;
}

.upload-label {
  display: inline-block;
  background-color: var(--secondary);
  border-radius: 0.5rem;
  font-size: 0.875rem;
  cursor: pointer;
  color: var(--secondary-foreground);
}

.image-preview {
  position: relative;
  border-radius: 0.5rem;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-image {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  background-color: rgba(0, 0, 0, 0.5);
  color: white;
  width: 1.5rem;
  height: 1.5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.comment-box {
  background-color: white;
  border-radius: 1rem;
  padding: 1rem;
  min-height: 120px;
}

.comment-textarea {
  width: 100%;
  min-height: 100px;
  background: transparent;
  border: none;
  outline: none;
  resize: none;
}

.register-btn-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 0.75rem;
}

.register-btn {
  background-color: rgba(196, 240, 179, 0.712);
  color: var(--foreground);
  padding: 0.5rem 1.5rem;
  border-radius: 0.5rem;
  transition: all 150ms;
}

.register-btn:hover {
  background-color: var(--primary);
  color: var(--primary-foreground);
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

.time-text {
  font-size: 1rem;
  font-weight: 600;
  min-width: 3rem;
  text-align: center;
}
</style>
