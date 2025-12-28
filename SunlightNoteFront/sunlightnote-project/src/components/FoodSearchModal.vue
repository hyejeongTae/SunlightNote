<script setup>
import { ref, watch } from 'vue'
import { getMeals } from '@/api/meal'

const props = defineProps({
  show: Boolean
})

const emit = defineEmits(['close', 'select'])

const searchQuery = ref('')
const allMeals = ref([]) // MealDto[]
const searchResults = ref([])
const loading = ref(false)
const error = ref('')

const loadMeals = async () => {
  loading.value = true
  error.value = ''
  try {
    const { data } = await getMeals()
    allMeals.value = Array.isArray(data) ? data : []
    searchResults.value = []
  } catch (e) {
    error.value = '음식 목록을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

watch(
  () => props.show,
  (open) => {
    if (open) {
      searchQuery.value = ''
      searchResults.value = []
      loadMeals()
    }
  }
)

const handleSearch = () => {
  const q = searchQuery.value.trim()
  if (!q) {
    searchResults.value = []
    return
  }
  const lower = q.toLowerCase()
  searchResults.value = allMeals.value.filter(m =>
    String(m.name ?? '').toLowerCase().includes(lower)
  )
}

const selectFoodItem = (m) => {
  emit('select', {
    mealId: m.id,
    mealName: m.name,
    customMeal: null,
    carbs: m.carbs ?? null,
    pro: m.pro ?? null,
    fat: m.fat ?? null
  })

  searchQuery.value = ''
  searchResults.value = []
}
</script>


<template>
  <div v-if="show" class="modal-overlay" @click="$emit('close')">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>음식 검색</h3>
        <button @click="$emit('close')" class="close-btn">✕</button>
      </div>

      <!-- 검색 화면 -->
      <div>
        <div class="search-box">
          <input
            v-model="searchQuery"
            @input="handleSearch"
            placeholder="음식 이름을 입력하세요"
            class="search-input"
            autoFocus
          />
        </div>

        <div v-if="loading" class="no-results">불러오는 중...</div>
        <div v-else-if="error" class="no-results">{{ error }}</div>

        <div class="results-list">
          <button
            v-for="m in searchResults"
            :key="m.id"
            @click="selectFoodItem(m)"
            class="result-item"
          >
            {{ m.name }}
</button>

          <div v-if="searchQuery && searchResults.length === 0" class="no-results">
            검색 결과가 없습니다
          </div>
        </div>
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
  max-width: 320px;
  border-radius: 1rem;
  padding: 1.5rem;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.close-btn {
  font-size: 1.5rem;
  color: var(--muted-foreground);
  background: none;
  border: none;
  cursor: pointer;
}

.search-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--border);
  border-radius: 0.5rem;
  margin-bottom: 1rem;
  outline: none;
}

.search-input:focus {
  border-color: var(--primary);
}

.results-list {
  overflow-y: auto;
  flex: 1;
  max-height: 300px;
}

.result-item {
  width: 100%;
  padding: 0.75rem;
  text-align: left;
  border-bottom: 1px solid var(--border);
  transition: background-color 150ms;
  background: none;
  border: none;
  border-bottom: 1px solid #eee;
  cursor: pointer;
}

.result-item:hover {
  background-color: var(--muted);
}

.no-results {
  text-align: center;
  color: var(--muted-foreground);
  padding: 2rem 0;
}

.selected-food-display {
  text-align: center;
  padding: 1rem;
  background-color: var(--muted);
  border-radius: 0.5rem;
}

.food-name {
  font-weight: 600;
  font-size: 1.1rem;
}

.input-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.amount-input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid var(--border);
  border-radius: 0.5rem;
  text-align: right;
  font-size: 1.1rem;
}

.unit {
  font-weight: 500;
  color: var(--muted-foreground);
}

.btn-group {
  display: flex;
  gap: 0.5rem;
}

.cancel-btn, .confirm-btn {
  flex: 1;
  padding: 0.75rem;
  border-radius: 0.5rem;
  font-weight: 500;
  border: none;
  cursor: pointer;
}

.cancel-btn {
  background-color: var(--muted);
}

.confirm-btn {
  background-color: var(--primary);
  color: white;
}
</style>
