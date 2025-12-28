<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import cupImage1 from '@/assets/icons/icon_svg/water-1.svg'
import cupImage2 from '@/assets/icons/icon_svg/water-2.svg'
import mealImage1 from '@/assets/icons/meal-1.svg'
import mealImage2 from '@/assets/icons/meal-2.svg'
const router = useRouter()
const store = useAppStore()

const mealsPerDay = ref(3)
const walkingMinutes = ref(30)
const sleepHours = ref(9)
const waterCups = ref(8)
const showConfirmDialog = ref(false)

const handleSubmit = () => {
  showConfirmDialog.value = true
}

const handleConfirm = async () => {
  store.completeSurvey({
    mealsPerDay: mealsPerDay.value,
    walkingMinutes: walkingMinutes.value,
    sleepHours: sleepHours.value,
    waterCups: waterCups.value
  })

  try {
    // 서버에 설문 결과 전송 -> 알 지급
    await store.submitEggSurvey()

    showConfirmDialog.value = false
    router.push('/egg-reward')
  } catch (e) {
    console.error('설문 알 지급 실패:', e)
    showConfirmDialog.value = false
  }
}
</script>

<template>
  <div class="page-container">
    <div class="scroll-area" ref="scrollAreaRef">
      <div class="content-wrapper">
        <div class="title">
          <div class="title-box">
            <h2>평소 당신의 하루를 알려주세요!</h2>
          </div>
        </div>

        <div class="form-sections">
          <!-- 하루 몇 끼 -->
          <div class="section-card">
            <div class="section-label">하루 몇 끼 먹나요?</div>
            <div class="meal-selector">
              <button v-for="num in [1, 2, 3, 4]" :key="num" @click="mealsPerDay = num"
                :class="['meal-option', { active: mealsPerDay >= num }]">
                <span class="meal-icon"><img :src="mealsPerDay >= num ? mealImage2 : mealImage1" alt="meal"
                    class="meal-icon"></span>
              </button>
            </div>
            <div class="value-display">{{ mealsPerDay }}끼</div>
          </div>

          <!-- 걷기 -->
          <div class="section-card">
            <div class="section-label">하루에 얼마나 걷나요?</div>
            <div class="value-box">{{ walkingMinutes }}분 정도</div>
            <div class="range-labels">
              <span>거의 안 걸음</span>
              <span>많이 걸음</span>
            </div>
            <input
            v-model="walkingMinutes" 
            type="range" 
            min="0"
            max="180" 
            step="10" 
            class="range-slider" />
          </div>

          <!-- 잠 -->
          <div class="section-card">
            <div class="section-label">잠</div>
            <div class="range-display">
              <span>거의 못 잠</span>
              <span class="value-box-small">{{ sleepHours }}H</span>
              <span>많이 잠</span>
            </div>
            <input v-model="sleepHours" type="range" min="0" max="20" class="range-slider" />
          </div>

          <!-- 물 -->
          <div class="section-card">
            <div class="section-label">물 (1컵 = 250ml)</div>
            <div class="water-grid">
              <button v-for="i in 16" :key="i" @click="waterCups = i" :class="['water-drop', { active: i <= waterCups }]">
                <img :src="i <= waterCups ? cupImage2 : cupImage1" alt="water-cup" class="cup-icon" />
              </button>
            </div>
          </div>

          <button @click="handleSubmit" class="submit-button">
            시작하기
          </button>
        </div>
      </div>

      <!-- 확인 팝업 -->
      <div v-if="showConfirmDialog" class="modal-overlay" @click="showConfirmDialog = false">
        <div class="modal-content" @click.stop>
          <h3>설문이 완료되었습니다!</h3>
          <p>당신의 평소 하루를 저장했습니다.</p>
          <button @click="handleConfirm" class="confirm-button">확인</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-container {
  min-height: 100vh;
  background-color: var(--background);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
  padding-top: 1rem;
}

.scroll-area {
  max-width: 28rem;
  margin: 0 auto;
  overflow-y: auto;
  max-height: calc(100vh - 170px);
}

.content-wrapper {
  width: 100%;
  max-width: 28rem;
}

.title {
  text-align: center;
  margin-bottom: 1rem;
}

.title-box {
  background-color: var(--card);
  border-radius: 1rem;
  padding: 1rem 1.5rem;
}

.form-sections {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.section-card {
  background-color: var(--card);
  border-radius: 1rem;
  padding: 1.25rem;
}

.section-label {
  display: inline-block;
  background-color: #C18A74;
  color: white;
  padding: 0.25rem 1rem;
  border-radius: 0.5rem;
  margin-bottom: 1rem;
}

.meal-selector {
  display: flex;
  justify-content: space-around;
  align-items: center;
  margin-bottom: 0.75rem;
}

.meal-option {
  transition: all 150ms;
  opacity: 0.5;
  transform: scale(1);
}

.meal-option.active {
  opacity: 1;
  transform: scale(1.25);
}

.meal-icon {
  width: 1cm;
}

.value-display,
.value-box {
  text-align: center;
  background-color: white;
  border-radius: 0.75rem;
  padding: 0.75rem;
  margin-bottom: 0.75rem;
}

.range-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  color: var(--muted-foreground);
  margin-bottom: 0.5rem;
}

.range-display {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
  color: var(--muted-foreground);
}

.value-box-small {
  padding: 0.25rem 1rem;
  background-color: var(--background);
  border-radius: 0.5rem;
  color: var(--foreground);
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

.water-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 0.5rem;
  justify-items: center;
}

.water-drop {
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  padding: 0;
  opacity: 0.3;
  transform: scale(0.9);
  transition: all 150ms;
}

.water-drop.active {
  opacity: 1;
  transform: scale(1);
}

.submit-button {
  width: 100%;
  background-color: var(--primary);
  color: var(--primary-foreground);
  border-radius: 1rem;
  padding: 1rem;
  font-size: 1.25rem;
  /* margin-top: 1rem; */
  transition: opacity 150ms;
}

.submit-button:hover {
  opacity: 0.9;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
  z-index: 50;
}

.modal-content {
  background-color: var(--card);
  border-radius: 1rem;
  padding: 1.5rem;
  width: 100%;
  max-width: 24rem;
  text-align: center;
}

.modal-content h3 {
  margin-bottom: 1rem;
}

.modal-content p {
  color: var(--muted-foreground);
  margin-bottom: 1.5rem;
}

.confirm-button {
  width: 100%;
  background-color: var(--primary);
  color: var(--primary-foreground);
  border-radius: 0.75rem;
  padding: 0.75rem;
  transition: opacity 150ms;
}

.confirm-button:hover {
  opacity: 0.9;
}
</style>
