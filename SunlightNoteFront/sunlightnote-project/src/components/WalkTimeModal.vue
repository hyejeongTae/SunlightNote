<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  show: Boolean,
  initialSeconds: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['close', 'save'])

const hours = ref(0)
const minutes = ref(0)

const clampInt = (v, min, max) => {
  const n = Number.parseInt(v, 10)
  if (Number.isNaN(n)) return min
  return Math.min(max, Math.max(min, n))
}

const syncFromSeconds = (sec) => {
  const total = Math.max(0, Number(sec) || 0)
  hours.value = Math.floor(total / 3600)
  minutes.value = Math.floor((total % 3600) / 60)
}

watch(
  () => props.show,
  (open) => {
    if (open) syncFromSeconds(props.initialSeconds)
  }
)

watch(hours, (v) => {
  hours.value = clampInt(v, 0, 23)
})
watch(minutes, (v) => {
  minutes.value = clampInt(v, 0, 59)
})

const totalSeconds = computed(() => (hours.value * 3600) + (minutes.value * 60))

const handleSave = () => {
  emit('save', totalSeconds.value)
  emit('close')
}
</script>

<template>
  <div v-if="show" class="modal-overlay" @click="$emit('close')">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>산책 시간 입력</h3>
        <button @click="$emit('close')" class="close-btn">✕</button>
      </div>

      <div class="input-container">
        <div class="input-group">
          <input
            type="number"
            v-model.number="hours"
            class="time-input"
            min="0"
            max="23"
            inputmode="numeric"
            placeholder="0"
          />
          <span class="unit">시간</span>
        </div>

        <div class="input-group">
          <input
            type="number"
            v-model.number="minutes"
            class="time-input"
            min="0"
            max="59"
            inputmode="numeric"
            placeholder="0"
          />
          <span class="unit">분</span>
        </div>
      </div>

      <div class="btn-group">
        <button @click="$emit('close')" class="cancel-btn">취소</button>
        <button @click="handleSave" class="confirm-btn">저장</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal-content {
  background-color: white;
  width: 90%;
  max-width: 300px;
  border-radius: 1rem;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 600;
}

.close-btn {
  font-size: 1.5rem;
  color: var(--muted-foreground);
  background: none;
  border: none;
  cursor: pointer;
}

.input-container {
  display: flex;
  justify-content: center;
  gap: 1rem;
}

.input-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.time-input {
  width: 4rem;
  padding: 0.5rem;
  border: 1px solid var(--border);
  border-radius: 0.5rem;
  text-align: center;
  font-size: 1.25rem;
}

.unit {
  font-weight: 500;
  color: var(--foreground);
}

.btn-group {
  display: flex;
  gap: 0.5rem;
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  padding: 0.75rem;
  border-radius: 0.5rem;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: opacity 0.2s;
}

.cancel-btn {
  background-color: var(--muted);
}

.confirm-btn {
  background-color: var(--primary);
  color: white;
}

.cancel-btn:hover,
.confirm-btn:hover {
  opacity: 0.9;
}
</style>
