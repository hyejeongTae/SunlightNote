<script setup>
import { ref, computed, onMounted, watch, onBeforeUnmount, nextTick  } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import ImageWithFallback from '@/components/ImageWithFallback.vue'
import BottomNav from '@/components/BottomNav.vue'

import backgroundImage_wind from '@/assets/background/wind.png'
import backgroundImage_water from '@/assets/background/water.png'
import backgroundImage_grass from '@/assets/background/grass.png'
import backgroundImage_earth from '@/assets/background/earth.png'
import characterBook from '@/assets/icons/icon_svg/book.svg'
import userProfile from '@/assets/icons/icon_svg/user.svg'

import musicOn from '@/assets/icons/icon_svg/music.svg'
import musicOff from '@/assets/icons/icon_svg/musicOff.svg'

const router = useRouter()
const store = useAppStore()

const showMenu = ref(false)

const types = ['wind', 'water', 'grass', 'earth']
const backgrounds = [backgroundImage_wind, backgroundImage_water, backgroundImage_grass, backgroundImage_earth]

const currentBgIndex = ref(0)

watch(
  () => store.mainCharacterType,
  (t) => {
    const idx = types.indexOf(t)
    currentBgIndex.value = idx >= 0 ? idx : 0
  },
  { immediate: true }
)

onMounted(async () => {
  try {
    await store.fetchMainCharacter()
    await store.fetchUserCharacters()
  } catch (e) {
    console.error(e)
  }

  // 첫 로그인 가이드 체크
  // userId가 없으면(비로그인 등) 실행하지 않거나, 일반 키 사용.
  // 안전하게 store.userId가 있으면 붙임.
  const key = store.userId ? `hasSeenHomeGuide_${store.userId}` : 'hasSeenHomeGuide'
  console.log('[HomePage] Checking guide for key:', key)
  
  const hasSeen = localStorage.getItem(key)
  console.log('[HomePage] hasSeen value:', hasSeen)

  if (!hasSeen) {
    console.log('[HomePage] Showing guide!')
    showGuide.value = true
    localStorage.setItem(key, 'true')
  }
})

const showGuide = ref(false)

const handleGuideClick = () => {
  console.log('[HomePage] Guide clicked, closing.')
  showGuide.value = false
}

const prevBackground = () => {
  currentBgIndex.value = (currentBgIndex.value - 1 + backgrounds.length) % backgrounds.length
}
const nextBackground = () => {
  currentBgIndex.value = (currentBgIndex.value + 1) % backgrounds.length
}

const handleDexClick = () => {
  showMenu.value = false
  router.push('/dex')
}
const handleProfileClick = () => {
  showMenu.value = false
  router.push('/profile')
}

// wind
import windLiv from '@/assets/character/wind/wind_Liv.png'
import windChick from '@/assets/character/wind/wind_chick.png'
import windMagpie from '@/assets/character/wind/wind_magpie.png'
import windSparrow from '@/assets/character/wind/wind_sparrow.png'

// water
import waterMiru from '@/assets/character/water/water_Miru.png'
import waterCrab from '@/assets/character/water/water_crab.png'
import waterJellyfish from '@/assets/character/water/water_jellyfish.png'
import waterShellfish from '@/assets/character/water/water_shellfish.png'

// grass
import grassRuru from '@/assets/character/grass/grass_Ruru.png'
import grassCat from '@/assets/character/grass/grass_cat.png'
import grassDog from '@/assets/character/grass/grass_dog.png'
import grassRacoon from '@/assets/character/grass/grass_racoon.png'

// earth
import earthGran from '@/assets/character/earth/earth_Gran.png'
import earthBear from '@/assets/character/earth/earth_bear.png'
import earthElephant from '@/assets/character/earth/earth_elephant.png'
import earthRabbit from '@/assets/character/earth/earth_rabbit.png'

// key 전부 소문자 id로 통일
const characterConfig = {
  wind_liv: { img: windLiv, style: { top: '30%', right: '54%', width: '100px' } },
  wind_chick: { img: windChick, style: { top: '20%', right: '20%', width: '100px' } },
  wind_magpie: { img: windMagpie, style: { top: '63%', right: '65%', width: '100px' } },
  wind_sparrow: { img: windSparrow, style: { top: '63%', right: '30%', width: '100px' } },

  water_miru: { img: waterMiru, style: { bottom: '25%', left: '30%', width: '120px' } },
  water_crab: { img: waterCrab, style: { bottom: '5%', left: '20%', width: '120px' } },
  water_jellyfish: { img: waterJellyfish, style: { bottom: '50%', left: '35%', width: '120px' } },
  water_shellfish: { img: waterShellfish, style: { bottom: '5%', left: '60%', width: '100px' } },

  grass_ruru: { img: grassRuru, style: { bottom: '0%', right: '26%', width: '90px' } },
  grass_cat: { img: grassCat, style: { bottom: '25%', right: '15%', width: '140px' } },
  grass_dog: { img: grassDog, style: { bottom: '27%', right: '40%', width: '170px' } },
  grass_racoon: { img: grassRacoon, style: { bottom: '15%', right: '63%', width: '140px' } },

  earth_gran: { img: earthGran, style: { bottom: '15%', left: '70%', transform: 'translateX(-50%)', width: '220px' } },
  earth_bear: { img: earthBear, style: { bottom: '5%', left: '30%', transform: 'translateX(-50%)', width: '180px' } },
  earth_elephant: { img: earthElephant, style: { bottom: '35%', left: '45%', transform: 'translateX(-50%)', width: '300px' } },
  earth_rabbit: { img: earthRabbit, style: { bottom: '0%', left: '50%', transform: 'translateX(-50%)', width: '120px' } }
}

const displayedCharacters = computed(() => {
  const bgTypeMap = ['wind', 'water', 'grass', 'earth']
  const currentType = bgTypeMap[currentBgIndex.value]

  if (!store.ownedCharacters || !Array.isArray(store.ownedCharacters)) return []

  return store.ownedCharacters
    .map(id => store.normalizeCharacterId(id))
    .filter(id => id && id.split('_')[0] === currentType)
    .map(id => {
      const config = characterConfig[id]
      if (!config) return null
      return { id, ...config }
    })
    .filter(char => char && char.img)
})

let rafId = null

function positionBubble() {
  const anchor = document.querySelector('[data-guide-anchor="write-diary"]')
  const bubble = document.getElementById('guideBubble')
  if (!anchor || !bubble) return

  const rect = anchor.getBoundingClientRect()

  const centerX = rect.left + rect.width / 2
  const top = rect.top - bubble.offsetHeight - 14 // 위로 띄울 간격

  bubble.style.left = `${centerX}px`
  bubble.style.top = `${Math.max(8, top)}px` // 화면 위로 튀는 것 방지
}

function schedulePosition() {
  cancelAnimationFrame(rafId)
  rafId = requestAnimationFrame(positionBubble)
}

onMounted(async () => {
  // nav 렌더 이후 좌표 계산
  await nextTick()
  schedulePosition()

  window.addEventListener('resize', schedulePosition)
  window.addEventListener('scroll', schedulePosition, true) // 내부 스크롤 컨테이너 대응
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', schedulePosition)
  window.removeEventListener('scroll', schedulePosition, true)
  cancelAnimationFrame(rafId)
})
</script>

<template>
  <div class="page-container">
    <div class="background-section">
      <div class="background-wrapper">
        <ImageWithFallback :src="backgrounds[currentBgIndex]" alt="배경" class="background-image" />
        <div class="background-overlay"></div>
      </div>

      <button class="music-button" @click="store.toggleBgm">
        <span class="button-text">
          <img :src="store.isBgmPlaying ? musicOn : musicOff" alt="음악 버튼" />
        </span>
      </button>

      <button @click="showMenu = !showMenu" class="menu-button">⋮</button>

      <div v-if="showMenu" class="menu-dropdown">
        <button @click="handleDexClick" class="menu-item">
          <span><img :src="characterBook" alt="도감"  class="menu-icon"/></span>
        </button>
        <button @click="handleProfileClick" class="menu-item">
          <span><img :src="userProfile" alt="내정보" class="menu-icon"/></span>
        </button>
      </div>

      <div class="center-text">
        <p></p>
      </div>

      <div
        v-for="char in displayedCharacters"
        :key="char.id"
        class="character-item"
        :style="char.style"
      >
        <img :src="char.img" :alt="char.id" />
      </div>

      <button @click="prevBackground" class="nav-button left">‹</button>
      <button @click="nextBackground" class="nav-button right">›</button>
    </div>

    <div class="ad-banner">
      <p>광고란</p>
    </div>

    <!-- 가이드 모달 -->
    <div v-if="showGuide" class="guide-overlay" @click="handleGuideClick">
      <div class="speech-bubble" id="guideBubble">
        <p>이 버튼을 눌러<br>첫 일지를 작성해주세요!</p>
        <div class="bubble-tail"></div>
      </div>
    </div>

    <BottomNav />
  </div>
</template>

<style scoped>
.page-container { min-height: 100vh; background-color: var(--background); padding-bottom: 123px; }
.background-section { position: relative; height: calc(100vh - 123px); overflow: hidden; }
.background-wrapper { position: absolute; inset: 0; }
.background-image { width: 100%; height: 100%; object-fit: cover; }
.background-overlay { position: absolute; inset: 0; background: linear-gradient(to bottom, rgba(0, 0, 0, 0), rgba(0, 0, 0, 0)); }

.music-button,
.menu-button {
  position: absolute;
  top: 45px;
  width: 3rem;
  height: 3rem;

  /* glass background */
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.35),
    rgba(255, 255, 255, 0.15)
  );
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  /* glass edge */
  /* border: 1px solid rgba(255, 255, 255, 0.3); */
  box-shadow:
    0 6px 18px rgba(0, 0, 0, 0.15),
    inset 0 1px 1px rgba(255, 255, 255, 0.4);

  border-radius: 0.75rem;

  display: flex;
  align-items: center;
  justify-content: center;

  color: rgba(255, 255, 255, 0.95);
  font-size: 1.5rem;

  transition:
    background 150ms,
    box-shadow 150ms,
    transform 150ms;
}

.music-button:hover,
.menu-button:hover {
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.45),
    rgba(255, 255, 255, 0.25)
  );
  box-shadow:
    0 10px 24px rgba(0, 0, 0, 0.18),
    inset 0 1px 1px rgba(255, 255, 255, 0.5);
}

.music-button:active,
.menu-button:active {
  transform: scale(0.96);
}
.music-button { left: 1rem; }
.menu-button { right: 1rem; }
.button-text { width: 50%; text-align: center; }

.menu-dropdown {
  position: absolute;
  top: 108px;
  right: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  animation: fadeIn 0.3s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-8px); }
  to { opacity: 1; transform: translateY(0); }
}
.menu-item {
  width: 3rem;
  height: 3rem;
  border-radius: 50%;

  display: flex;
  align-items: center;
  justify-content: center;

  /* glass background */
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.35),
    rgba(255, 255, 255, 0.15)
  );
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  /* glass edge */
  /* border: 1px solid rgba(255, 255, 255, 0.3); */
  box-shadow:
    0 6px 18px rgba(0, 0, 0, 0.16),
    inset 0 1px 1px rgba(255, 255, 255, 0.4);

  color: rgba(255, 255, 255, 0.95);

  transition:
    background 150ms,
    box-shadow 150ms,
    transform 150ms;
}

.menu-item:hover {
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.45),
    rgba(255, 255, 255, 0.25)
  );
  box-shadow:
    0 10px 24px rgba(0, 0, 0, 0.2),
    inset 0 1px 1px rgba(255, 255, 255, 0.5);
}

.menu-item:active {
  transform: scale(0.94);
}

.menu-icon {
  width: 25px;
  height: 25px;
}

.center-text {
  position: absolute;
  top: 5rem;
  left: 0;
  right: 0;
  text-align: center;
  color: white;
  font-size: 1.25rem;
}
.character-item {
  position: absolute;
  z-index: 5;
  filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.2));
  transition: all 0.5s ease-out;
}
.character-item img { width: 100%; height: auto; display: block; }

.nav-button {
  position: absolute;
  top: calc(50% + 42px);
  transform: translateY(-50%);
  width: 3rem;
  height: 3rem;

  /* glass background */
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.35),
    rgba(255, 255, 255, 0.15)
  );
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  /* glass edge */
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.15),
    inset 0 1px 1px rgba(255, 255, 255, 0.4);

  border-radius: 0.75rem;

  display: flex;
  align-items: center;
  justify-content: center;

  color: rgba(255, 255, 255, 0.95);
  font-size: 2.5rem;

  transition:
    background 150ms,
    box-shadow 150ms,
    transform 150ms;
}

.nav-button:hover {
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.45),
    rgba(255, 255, 255, 0.25)
  );
  box-shadow:
    0 12px 32px rgba(0, 0, 0, 0.18),
    inset 0 1px 1px rgba(255, 255, 255, 0.5);
}

.nav-button:active {
  transform: translateY(-50%) scale(0.96);
}


.nav-button.left {
  
  left: 1rem; 
 }

.nav-button.right {
 right: 1rem; 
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
.ad-banner p { color: var(--muted-foreground); }

/* 가이드 모달 스타일 */
.guide-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  background-color: transparent; /* 클릭 감지용 투명 배경 */
}

.speech-bubble {
  position: fixed;
  bottom: 120px;
  left: 52%;
  transform: translateX(-50%);
  background: white;
  border: 3px solid black;
  border-radius: 20px;
  padding: 15px 25px;
  font-weight: bold;
  font-size: 1.1rem;
  box-shadow: 4px 4px 0px rgba(0,0,0,0.2);
  animation: bounceIn 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  text-align: center;
  line-height: 1.4;
}

@keyframes bounceIn {
  0% { transform: scale(0.8); opacity: 0; }
  100% { transform: scale(1); opacity: 1; }
}

.bubble-tail {
  position: absolute;
  bottom: -15px;
  right: 30px;
  width: 0;
  height: 0;
  border-left: 15px solid transparent;
  border-right: 15px solid transparent;
  border-top: 15px solid black;
}

/* 내부 흰색 삼각형 (테두리 효과를 위해 겹침) */
.bubble-tail::after {
  content: '';
  position: absolute;
  top: -18px;
  left: -12px;
  width: 0;
  height: 0;
  border-left: 12px solid transparent;
  border-right: 12px solid transparent;
  border-top: 12px solid white;
}
</style>
