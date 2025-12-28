<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'

import eggEarth from '@/assets/egg/Egg_earth.png'
import eggWind from '@/assets/egg/Egg_wind.png'
import eggWater from '@/assets/egg/Egg_water.png'
import eggGrass from '@/assets/egg/Egg_grass.png'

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

const router = useRouter()
const store = useAppStore()

onMounted(async () => {
  try {
    await store.fetchUserCharacters()
    await store.fetchMainCharacter()
    await store.fetchMyEgg()
  } catch (e) {
    console.error(e)
  }
})

const eggImage = computed(() => {
  const type = store.egg?.type || store.mainCharacterType || 'earth'
  switch (type) {
    case 'earth': return eggEarth
    case 'wind': return eggWind
    case 'water': return eggWater
    case 'grass': return eggGrass
    default: return eggEarth
  }
})

const types = [
  { id: 'wind', name: '바람', color: '#DDE2E8' },
  { id: 'water', name: '물', color: '#83C5E8' },
  { id: 'grass', name: '풀', color: '#7BCB6B' },
  { id: 'earth', name: '흙', color: '#C18A74' }
]

const typeSlots = {
  wind: [
    { id: 'wind_liv', name: '리브', image: windLiv, shadowImage: windLivShadow },
    { id: 'wind_chick', name: '병아리', image: windChick, shadowImage: windChickShadow },
    { id: 'wind_magpie', name: '까치', image: windMagpie, shadowImage: windMagpieShadow },
    { id: 'wind_sparrow', name: '참새', image: windSparrow, shadowImage: windSparrowShadow }
  ],
  water: [
    { id: 'water_miru', name: '미루', image: waterMiru, shadowImage: waterMiruShadow },
    { id: 'water_crab', name: '꽃게', image: waterCrab, shadowImage: waterCrabShadow },
    { id: 'water_jellyfish', name: '해파리', image: waterJellyfish, shadowImage: waterJellyfishShadow },
    { id: 'water_shellfish', name: '조개', image: waterShellfish, shadowImage: waterShellfishShadow }
  ],
  grass: [
    { id: 'grass_ruru', name: '루루', image: grassRuru, shadowImage: grassRuruShadow },
    { id: 'grass_cat', name: '고양이', image: grassCat, shadowImage: grassCatShadow },
    { id: 'grass_dog', name: '강아지', image: grassDog, shadowImage: grassDogShadow },
    { id: 'grass_racoon', name: '너구리', image: grassRacoon, shadowImage: grassRacoonShadow }
  ],
  earth: [
    { id: 'earth_gran', name: '그란', image: earthGran, shadowImage: earthGranShadow },
    { id: 'earth_bear', name: '곰', image: earthBear, shadowImage: earthBearShadow },
    { id: 'earth_elephant', name: '코끼리', image: earthElephant, shadowImage: earthElephantShadow },
    { id: 'earth_rabbit', name: '토끼', image: earthRabbit, shadowImage: earthRabbitShadow }
  ]
}

const getSlotsByType = (typeId) => typeSlots[typeId] ?? []

const isOwned = (characterId) => store.isOwnedCharacter(characterId)

const handleCharacterClick = (characterId) => {
  if (isOwned(characterId)) router.push(`/character/${store.normalizeCharacterId(characterId)}`)
}

const slotIndex = computed(() => {
  const idx = {}
  Object.entries(typeSlots).forEach(([typeId, slots]) => {
    slots.forEach((s) => {
      idx[s.id] = { ...s, type: typeId }
    })
  })
  return idx
})

const mainSlot = computed(() => {
  const key = store.normalizeCharacterId(store.mainCharacterId)
  if (!key) return null
  return slotIndex.value[key] ?? null
})

const mainTypeLabel = computed(() => {
  if (!mainSlot.value) return ''
  return types.find(t => t.id === mainSlot.value.type)?.name ?? mainSlot.value.type
})

const mainBgColor = computed(() => {
  if (!mainSlot.value) return 'var(--card)'
  const c = types.find(t => t.id === mainSlot.value.type)?.color
  return c ? `${c}30` : 'var(--card)'
})

const handleClose = () => {
  router.push('/')
}
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="header">
          <button @click="handleClose" class="close-btn">✕</button>
        </div>

        <div class="character-main">
          <div class="main-display-row">
            <div class="main-character-wrapper">
              <div v-if="store.egg && store.egg.hatchedYn !== 'Y'" class="egg-display-wrapper">
                <div class="egg-circle">
                  <img :src="eggImage" alt="My Egg" class="egg-mini-image" />
                </div>
                <span class="egg-label">보유중</span>
              </div>

              <div class="main-character-circle" :style="{ backgroundColor: mainBgColor }">
                <template v-if="mainSlot">
                  <img :src="mainSlot.image" :alt="mainSlot.name" class="main-character-img" />
                </template>
                <template v-else>
                  <div class="placeholder-text">
                    캐릭터 이미지<br />
                    <span>(메인 캐릭터)</span>
                  </div>
                </template>
              </div>

              <div v-if="mainSlot" class="main-info">
                <span class="main-name">{{ mainSlot.name }}</span>
              </div>
            </div>
          </div>

          <button class="type-btn">{{ mainTypeLabel }} 타입</button>
        </div>

        <div v-for="type in types" :key="type.id" class="type-section">
          <div class="type-header">{{ type.name }} 타입</div>

          <div class="character-grid">
            <button
              v-for="slot in getSlotsByType(type.id)"
              :key="slot.id"
              class="character-card"
              :style="{ backgroundColor: `${type.color}30` }"
              @click="handleCharacterClick(slot.id)"
            >
              <div class="character-image-wrapper">
                <img
                  v-if="isOwned(slot.id) ? slot.image : slot.shadowImage"
                  :src="isOwned(slot.id) ? slot.image : slot.shadowImage"
                  :alt="slot.name"
                  class="character-img"
                />
              </div>

              <span class="character-label">
                {{ isOwned(slot.id) ? slot.name : '???' }}
              </span>
            </button>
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
  background-color: var(--background);
  padding-bottom: 170px;
}

.scroll-area {
  max-width: 28rem;
  margin: 0 auto;
  overflow-y: auto;
  max-height: calc(100vh - 170px);
}

.content {
  padding: 45px 1rem 1rem;
}

.header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 1rem;
}

.close-btn {
  width: 2.5rem;
  height: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;

  /* glass */
  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 10px 22px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  border-radius: 999px;
  color: var(--muted-foreground);
  transition: color 150ms, transform 120ms, box-shadow 120ms, background 120ms;
}

.close-btn:hover {
  color: var(--foreground);
  transform: translateY(-1px);
  box-shadow: 0 12px 26px rgba(0, 0, 0, 0.12);
}

.close-btn:active {
  transform: translateY(0);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.10);
}

.character-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 1.5rem;
}

.main-display-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1.5rem;
  margin-bottom: 1rem;
}

.main-character-wrapper {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.egg-display-wrapper {
  position: absolute;
  top: 1rem;
  left: -3rem;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

/* ✅ egg circle: glass bubble */
.egg-circle {
  width: 5rem;
  height: 5rem;
  border-radius: 50%;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.40);
  box-shadow:
    0 10px 22px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  display: flex;
  align-items: center;
  justify-content: center;
}

.egg-mini-image {
  width: 70%;
  height: auto;
  animation: float 3s ease-in-out infinite;
}

.egg-label {
  font-size: 0.8rem;
  color: var(--primary);
  font-weight: 700;
}

.placeholder-text {
  text-align: center;
  color: var(--muted-foreground);
  font-size: 0.875rem;
}

/* ✅ type button: glass pill */
.type-btn {
  padding: 0.55rem 1.5rem;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 10px 22px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  transition: transform 120ms, box-shadow 120ms, background 120ms;
}

.type-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 26px rgba(0, 0, 0, 0.12);
}

.type-btn:active {
  transform: translateY(0);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.10);
}

.type-section {
  margin-bottom: 2rem;
}

/* ✅ type header: glass bar */
.type-header {
  height: 2rem;
  border-radius: 0.75rem;
  display: flex;
  align-items: center;
  padding: 0 1rem;
  margin-bottom: 1rem;

  background: rgba(255, 255, 255, 0.50);
  border: 1px solid rgba(255, 255, 255, 0.30);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.character-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
  margin-bottom: 1rem;
}

/* ✅ character card: glass tile */
.character-card {
  aspect-ratio: 1;
  border-radius: 0.85rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0.6rem;
  gap: 0.5rem;

  background: rgba(255, 255, 255, 0.52);
  border: 1px solid rgba(255, 255, 255, 0.30);
  box-shadow:
    0 14px 28px rgba(0, 0, 0, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  transition: transform 120ms, box-shadow 120ms, opacity 150ms, background 120ms;
}

.character-card:hover {
  opacity: 0.92;
  transform: translateY(-2px);
  box-shadow:
    0 18px 36px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.60);
}

.character-card:active {
  transform: translateY(0);
  box-shadow:
    0 12px 24px rgba(0, 0, 0, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.50);
}

.character-image-wrapper {
  flex: 1;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.character-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.character-label {
  font-size: 0.75rem;
  font-weight: 700;
  text-align: center;
  color: var(--foreground);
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

/* ✅ main character circle: glass bubble */
.main-character-circle {
  width: 12rem;
  height: 12rem;
  border-radius: 50%;
  overflow: hidden;

  background: rgba(255, 255, 255, 0.52);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow:
    0 18px 40px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);

  display: flex;
  align-items: center;
  justify-content: center;
}

.main-character-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.main-info {
  margin-top: 0.6rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.2rem;
}

.main-type {
  font-size: 0.8rem;
  color: var(--muted-foreground);
  font-weight: 600;
}

.main-name {
  font-size: 0.95rem;
  color: var(--foreground);
  font-weight: 800;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}
</style>

