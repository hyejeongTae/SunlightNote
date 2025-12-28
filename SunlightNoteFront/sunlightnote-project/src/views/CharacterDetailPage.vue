<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'

import { getUserCharacter } from '@/api/usercharacter'
import { slotIdToCharacterId, characterIdToSlotId } from '@/constants/characterMap' // ✅ 네가 만든 매핑 파일 경로로 맞춰

// wind
import windLiv from '@/assets/character/wind/wind_Liv.png'
import windLivShadow from '@/assets/character/wind/wind_Liv_shadow.png'
import windChick from '@/assets/character/wind/wind_chick.png'
import windChickShadow from '@/assets/character/wind/wind_chick_shadow.png'
import windMagpie from '@/assets/character/wind/wind_magpie.png'
import windMagpieShadow from '@/assets/character/wind/wind_magpie_shadow.png'
import windSparrow from '@/assets/character/wind/wind_sparrow.png'
import windSparrowShadow from '@/assets/character/wind/wind_sparrow_shadow.png'

// water
import waterMiru from '@/assets/character/water/water_Miru.png'
import waterMiruShadow from '@/assets/character/water/water_Miru_front_shadow.png'
import waterCrab from '@/assets/character/water/water_crab.png'
import waterCrabShadow from '@/assets/character/water/water_crab_shadow.png'
import waterJellyfish from '@/assets/character/water/water_jellyfish.png'
import waterJellyfishShadow from '@/assets/character/water/water_jellyfish_shadow.png'
import waterShellfish from '@/assets/character/water/water_shellfish.png'
import waterShellfishShadow from '@/assets/character/water/water_shellfish_shadow.png'

// grass
import grassRuru from '@/assets/character/grass/grass_Ruru.png'
import grassRuruShadow from '@/assets/character/grass/grass_Ruru_shadow.png'
import grassCat from '@/assets/character/grass/grass_cat.png'
import grassCatShadow from '@/assets/character/grass/grass_cat_shadow.png'
import grassDog from '@/assets/character/grass/grass_dog.png'
import grassDogShadow from '@/assets/character/grass/grass_dog_shadow.png'
import grassRacoon from '@/assets/character/grass/grass_racoon.png'
import grassRacoonShadow from '@/assets/character/grass/grass_racoon_shadow.png'

// earth
import earthGran from '@/assets/character/earth/earth_Gran.png'
import earthGranShadow from '@/assets/character/earth/earth_Gran_shadow.png'
import earthBear from '@/assets/character/earth/earth_bear.png'
import earthBearShadow from '@/assets/character/earth/earth_bear_shadow.png'
import earthElephant from '@/assets/character/earth/earth_elephant.png'
import earthElephantShadow from '@/assets/character/earth/earth_elephant_shadow.png'
import earthRabbit from '@/assets/character/earth/earth_rabbit.png'
import earthRabbitShadow from '@/assets/character/earth/earth_rabbit_shadow.png'

const route = useRoute()
const router = useRouter()
const store = useAppStore()

// 라우트 param은 slotId(wind_liv)로 들어온다고 가정
const slotId = ref(store.normalizeCharacterId(route.params.id))

watch(
  () => route.params.id,
  (v) => {
    slotId.value = store.normalizeCharacterId(v)
  }
)

const showConfirmDialog = ref(false)
const loading = ref(false)
const loadError = ref('')

// ---- labels ----
const typeLabelMap = {
  wind: '바람',
  water: '물',
  grass: '풀',
  earth: '흙'
}

// ---- local index (이미지/로컬 이름 유지) ----
const characterIndex = {
  wind_liv: { id: 'wind_liv', type: 'wind', name: '리브', image: windLiv, shadowImage: windLivShadow },
  wind_chick: { id: 'wind_chick', type: 'wind', name: '병아리', image: windChick, shadowImage: windChickShadow },
  wind_magpie: { id: 'wind_magpie', type: 'wind', name: '까치', image: windMagpie, shadowImage: windMagpieShadow },
  wind_sparrow: { id: 'wind_sparrow', type: 'wind', name: '참새', image: windSparrow, shadowImage: windSparrowShadow },

  water_miru: { id: 'water_miru', type: 'water', name: '미루', image: waterMiru, shadowImage: waterMiruShadow },
  water_crab: { id: 'water_crab', type: 'water', name: '꽃게', image: waterCrab, shadowImage: waterCrabShadow },
  water_jellyfish: { id: 'water_jellyfish', type: 'water', name: '해파리', image: waterJellyfish, shadowImage: waterJellyfishShadow },
  water_shellfish: { id: 'water_shellfish', type: 'water', name: '조개', image: waterShellfish, shadowImage: waterShellfishShadow },

  grass_ruru: { id: 'grass_ruru', type: 'grass', name: '루루', image: grassRuru, shadowImage: grassRuruShadow },
  grass_cat: { id: 'grass_cat', type: 'grass', name: '고양이', image: grassCat, shadowImage: grassCatShadow },
  grass_dog: { id: 'grass_dog', type: 'grass', name: '강아지', image: grassDog, shadowImage: grassDogShadow },
  grass_racoon: { id: 'grass_racoon', type: 'grass', name: '너구리', image: grassRacoon, shadowImage: grassRacoonShadow },

  earth_gran: { id: 'earth_gran', type: 'earth', name: '그란', image: earthGran, shadowImage: earthGranShadow },
  earth_bear: { id: 'earth_bear', type: 'earth', name: '곰', image: earthBear, shadowImage: earthBearShadow },
  earth_elephant: { id: 'earth_elephant', type: 'earth', name: '코끼리', image: earthElephant, shadowImage: earthElephantShadow },
  earth_rabbit: { id: 'earth_rabbit', type: 'earth', name: '토끼', image: earthRabbit, shadowImage: earthRabbitShadow }
}

// ---- server dto (mbti/favorites/hobby/motto 등) ----
const serverDto = ref(null)

const normalizeType = (t) => String(t ?? '').trim().toLowerCase()

const fetchDetail = async () => {
  loadError.value = ''
  serverDto.value = null

  const sid = store.normalizeCharacterId(slotId.value)
  const numericId = slotIdToCharacterId[sid]

  // 매핑 안 잡히면 서버 호출 스킵 (라우팅이 잘못된 케이스)
  if (!numericId) {
    loadError.value = '존재하지 않는 캐릭터입니다.'
    return
  }

  loading.value = true
  try {
    const { data } = await getUserCharacter(numericId)
    serverDto.value = data ?? null

    // 서버에서 characterId가 오면 역매핑으로 slotId 보정
    const serverSlot = characterIdToSlotId?.[data?.characterId]
    if (serverSlot) slotId.value = store.normalizeCharacterId(serverSlot)
  } catch (e) {
    console.error(e)
    loadError.value = '캐릭터 정보를 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

watch(
  () => slotId.value,
  () => {
    fetchDetail()
  },
  { immediate: true }
)

const isOwned = (id) => store.isOwnedCharacter(id)

// ---- merge local + server ----
const character = computed(() => {
  const key = store.normalizeCharacterId(slotId.value)
  const local = characterIndex[key]

  const fallback = {
    id: key ?? '',
    type: 'unknown',
    name: '알 수 없음',
    image: null,
    shadowImage: null,
    mbti: '-',
    favorites: '-',
    hobby: '-',
    motto: '-'
  }

  if (!local) return fallback

  // 서버 데이터가 없으면 로컬(이미지/이름)만 사용
  if (!serverDto.value) {
    return {
      ...local,
      mbti: fallback.mbti,
      favorites: fallback.favorites,
      hobby: fallback.hobby,
      motto: fallback.motto
    }
  }

  return {
    ...local,
    // 타입은 서버 값을 우선(대문자 등 정규화)
    type: normalizeType(serverDto.value.characterType) || local.type,
    // 상세 텍스트는 서버 우선
    mbti: serverDto.value.characterMbti ?? '-',
    favorites: serverDto.value.characterFavorites ?? '-',
    hobby: serverDto.value.characterHobby ?? '-',
    motto: serverDto.value.characterMotto ?? '-'
  }
})

const displayName = computed(() => (isOwned(character.value.id) ? character.value.name : '???'))

const displayImage = computed(() => {
  if (!character.value.image) return null
  return isOwned(character.value.id) ? character.value.image : character.value.shadowImage
})

// store/main id & 현재 id 둘 다 normalize해서 비교
const isMain = computed(() => {
  const a = store.normalizeCharacterId(store.mainCharacterId)
  const b = store.normalizeCharacterId(character.value.id)
  return !!a && a === b
})

const handleBack = () => router.push('/dex')

const handleSetMain = () => {
  if (!isOwned(character.value.id)) return
  if (isMain.value) return
  showConfirmDialog.value = true
}

const handleConfirm = async () => {
  if (!isOwned(character.value.id)) return

  const sid = store.normalizeCharacterId(character.value.id)
  const numericId = slotIdToCharacterId[sid]
  if (!numericId) {
    showConfirmDialog.value = false
    return
  }

  try {
    await store.changeMainCharacterByCharacterId(numericId)
  } catch (e) {
    console.error(e)
  } finally {
    showConfirmDialog.value = false
  }
}

const typeBgColorMap = {
  wind: '#DDE2E8',
  water: '#83C5E8',
  grass: '#7BCB6B',
  earth: '#C18A74'
}

// wrapper(원형 배경) 색: 타입색 + 투명도
const wrapperBgColor = computed(() => {
  const t = character.value.type
  const c = typeBgColorMap[t]
  return c ? `${c}30` : 'var(--card)'
})

// pill(타입 라벨) 보더/텍스트에 쓸 색
const wrapperAccentColor = computed(() => {
  const t = character.value.type
  return typeBgColorMap[t] ?? 'var(--border)'
})
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="header">
          <button @click="handleBack" class="back-btn">←</button>
        </div>

        <div class="top-section">
          <div class="character-circle" :style="{ backgroundColor: wrapperBgColor, borderColor: wrapperAccentColor }">
            <div v-if="loading" class="placeholder">불러오는 중...</div>

            <img
              v-else-if="displayImage"
              :src="displayImage"
              :alt="displayName"
              class="character-img"
            />

            <div v-else class="placeholder">캐릭터 이미지</div>
          </div>

          <div class="top-meta">
            <div class="meta-row">
              <span class="pill" :style="{ borderColor: wrapperAccentColor, color: wrapperAccentColor }">
                {{ typeLabelMap[character.type] ?? character.type }}
              </span>
              <span class="pill strong">{{ displayName }}</span>
            </div>

            <button
              @click="handleSetMain"
              class="main-btn"
              :class="{ disabled: !isOwned(character.id) || isMain }"
              :disabled="!isOwned(character.id) || isMain"
            >
              {{ isMain ? '메인 캐릭터' : '메인 설정' }}
            </button>

            <p v-if="loadError" class="error-text">{{ loadError }}</p>
          </div>
        </div>

        <div class="info-section">
          <div class="info-item">
            <div class="info-number">1</div>
            <div class="info-content">
              <p><b>mbti</b> · {{ isOwned(character.id) ? character.mbti : '-' }}</p>
            </div>
          </div>

          <div class="info-item">
            <div class="info-number">2</div>
            <div class="info-content">
              <p><b>favorites</b> · {{ isOwned(character.id) ? character.favorites : '-' }}</p>
            </div>
          </div>

          <div class="info-item">
            <div class="info-number">3</div>
            <div class="info-content">
              <p><b>hobby</b> · {{ isOwned(character.id) ? character.hobby : '-' }}</p>
            </div>
          </div>

          <div class="info-item">
            <div class="info-number">4</div>
            <div class="info-content">
              <p><b>motto</b> · {{ isOwned(character.id) ? character.motto : '-' }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showConfirmDialog" class="modal-overlay" @click="showConfirmDialog = false">
      <div class="modal-content" @click.stop>
        <h3>메인 캐릭터로 설정하시겠습니까?</h3>
        <div class="modal-buttons">
          <button @click="showConfirmDialog = false" class="cancel-btn">취소</button>
          <button @click="handleConfirm" class="confirm-btn">확인</button>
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
  min-height: calc(100vh - 123px);
  display: flex;
  flex-direction: column;
}

.header {
  margin-bottom: 0.75rem;
}

/* ✅ back button: glass circle */
.back-btn {
  width: 2.5rem;
  height: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;

  font-size: 1.5rem;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 10px 22px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  color: var(--muted-foreground);
  transition: color 150ms, transform 120ms, box-shadow 120ms, background 120ms;
}

.back-btn:hover {
  color: var(--foreground);
  transform: translateY(-1px);
  box-shadow: 0 12px 26px rgba(0, 0, 0, 0.12);
}

.back-btn:active {
  transform: translateY(0);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.10);
}

.top-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

/* ✅ main character: glass bubble */
.character-circle {
  width: 15rem;
  height: 15rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;

  background: rgba(255, 255, 255, 0.52);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow:
    0 18px 40px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);

  /* 기존 2px solid var(--border) 느낌을 유리 테두리로 대체 */
}

.character-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.placeholder {
  text-align: center;
  color: var(--muted-foreground);
  font-size: 0.875rem;
}

.top-meta {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
}

.meta-row {
  display: flex;
  gap: 0.5rem;
  justify-content: center;
}

/* ✅ pill: glass chip */
.pill {
  border-radius: 999px;
  padding: 0.35rem 0.75rem;
  font-size: 0.85rem;
  color: var(--muted-foreground);

  background: rgba(255, 255, 255, 0.52);
  border: 1px solid rgba(255, 255, 255, 0.32);
  box-shadow:
    0 10px 18px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.pill.strong {
  color: var(--foreground);
  font-weight: 800;
}

/* ✅ main button: glass card button */
.main-btn {
  width: 100%;
  max-width: 20rem;
  padding: 0.85rem 1rem;
  border-radius: 0.9rem;
  font-size: 0.95rem;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  transition: transform 120ms, box-shadow 120ms, background 120ms, opacity 150ms;
}

.main-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.12);
  background: rgba(255, 255, 255, 0.62);
}

.main-btn:active {
  transform: translateY(0);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.10);
}

.main-btn.disabled {
  opacity: 0.4;
  pointer-events: none;
}

.error-text {
  font-size: 0.85rem;
  color: var(--destructive);
}

.info-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

/* ✅ info item: glass tile */
.info-item {
  border-radius: 0.9rem;
  padding: 1.1rem;
  display: flex;
  align-items: center;
  flex: 1;
  min-height: 3.5rem;

  background: rgba(255, 255, 255, 0.50);
  border: 1px solid rgba(255, 255, 255, 0.30);
  box-shadow:
    0 14px 28px rgba(0, 0, 0, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.info-number {
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 0.55rem;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 0.85rem;
  font-weight: 800;

  background: var(--background);
  border: 1px solid var(--border);
  /* box-shadow: 0 10px 18px rgba(0, 0, 0, 0.10); */
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.info-content {
  flex: 1;
}

.info-content p {
  font-size: 0.95rem;
}

/* ✅ modal overlay: keep darker, but soften */
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
  z-index: 50;
}

/* ✅ modal content: glass panel */
.modal-content {
  width: 100%;
  max-width: 24rem;
  border-radius: 1.1rem;
  padding: 1.5rem;

  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 22px 60px rgba(0, 0, 0, 0.22);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.modal-content h3 {
  text-align: center;
  margin-bottom: 1.5rem;
}

.modal-buttons {
  display: flex;
  gap: 0.75rem;
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  border-radius: 0.85rem;
  padding: 0.8rem;
  transition: transform 120ms, box-shadow 120ms, opacity 150ms, background 120ms;
}

/* ✅ cancel: glass-muted */
.cancel-btn {
  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  color: var(--foreground);
}

.cancel-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 16px 30px rgba(0, 0, 0, 0.12);
}

.cancel-btn:active {
  transform: translateY(0);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.10);
}

/* ✅ confirm: keep primary but glassy */
.confirm-btn {
  background: rgba( var(--primary-rgb, 0, 0, 0), 0.0 ); /* fallback용, 아래에서 덮어씀 */
  color: var(--primary-foreground);
  border-radius: 0.85rem;

  /* primary 계열 유리 느낌 */
  background: color-mix(in srgb, var(--primary) 78%, white 22%);
  border: 1px solid rgba(255, 255, 255, 0.28);
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.12);
  transition: transform 120ms, box-shadow 120ms, opacity 150ms;
}

.confirm-btn:hover {
  transform: translateY(-1px);
  opacity: 0.95;
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
}

.confirm-btn:active {
  transform: translateY(0);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

/* ✅ ad banner: glass bar */
.ad-banner {
  position: fixed;
  bottom: 70px;
  left: 50%;
  transform: translateX(-50%);
  width: min(420px, 100vw);
  height: 53px;
  z-index: 10;

  background: rgba(255, 255, 255, 0.55);
  border-top: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 -10px 24px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  display: flex;
  align-items: center;
  justify-content: center;
}

.ad-banner p {
  color: var(--muted-foreground);
}
</style>

