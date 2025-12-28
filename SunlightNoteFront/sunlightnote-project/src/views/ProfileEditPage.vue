<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'

import { getProfile, updateProfile } from '@/api/user'

const router = useRouter()
const store = useAppStore()

const profile = ref(null)

// 수정 가능 필드(서비스 updateProfile에서 반영되는 것만)
const nickname = ref('')
const gender = ref('')
const birthdate = ref('') // YYYY-MM-DD

// 표시 전용
const email = ref('')

const saveError = ref('')

const typeColors = {
  wind: '#DDE2E8',
  water: '#83C5E8',
  grass: '#7BCB6B',
  earth: '#C18A74'
}

// 메인 캐릭터 이미지들
import windLiv from '@/assets/character/wind/wind_Liv.png'
import windChick from '@/assets/character/wind/wind_chick.png'
import windMagpie from '@/assets/character/wind/wind_magpie.png'
import windSparrow from '@/assets/character/wind/wind_sparrow.png'

import waterMiru from '@/assets/character/water/water_Miru.png'
import waterCrab from '@/assets/character/water/water_crab.png'
import waterJellyfish from '@/assets/character/water/water_jellyfish.png'
import waterShellfish from '@/assets/character/water/water_shellfish.png'

import grassRuru from '@/assets/character/grass/grass_Ruru.png'
import grassCat from '@/assets/character/grass/grass_cat.png'
import grassDog from '@/assets/character/grass/grass_dog.png'
import grassRacoon from '@/assets/character/grass/grass_racoon.png'

import earthGran from '@/assets/character/earth/earth_Gran.png'
import earthBear from '@/assets/character/earth/earth_bear.png'
import earthElephant from '@/assets/character/earth/earth_elephant.png'
import earthRabbit from '@/assets/character/earth/earth_rabbit.png'

const characterImageMap = {
  wind_liv: windLiv,
  wind_chick: windChick,
  wind_magpie: windMagpie,
  wind_sparrow: windSparrow,

  water_miru: waterMiru,
  water_crab: waterCrab,
  water_jellyfish: waterJellyfish,
  water_shellfish: waterShellfish,

  grass_ruru: grassRuru,
  grass_cat: grassCat,
  grass_dog: grassDog,
  grass_racoon: grassRacoon,

  earth_gran: earthGran,
  earth_bear: earthBear,
  earth_elephant: earthElephant,
  earth_rabbit: earthRabbit
}

const normalizeId = (v) => {
  if (!v) return ''
  return typeof store.normalizeCharacterId === 'function'
    ? store.normalizeCharacterId(v)
    : String(v).trim().replace(/-/g, '_').toLowerCase()
}

const mainId = computed(() => normalizeId(store.mainCharacterId))
const mainImg = computed(() => (mainId.value ? characterImageMap[mainId.value] ?? null : null))

const wrapperBg = computed(() => {
  const t = store.mainCharacterType
  const c = typeColors[t]
  return c ? `${c}40` : 'var(--card)'
})

const toDateOnly = (v) => {
  if (!v) return ''
  const s = String(v)
  if (s.includes('T')) return s.split('T')[0]
  if (s.includes(' ')) return s.split(' ')[0]
  return s.slice(0, 10)
}

const loadProfile = async () => {
  const { data } = await getProfile()
  profile.value = data

  email.value = data?.email ?? ''
  nickname.value = data?.nickname ?? ''
  gender.value = data?.gender ?? ''
  birthdate.value = toDateOnly(data?.birthdate)

  if (typeof store.setAuth === 'function') {
    store.setAuth({
      userId: data.userId ?? data.id ?? null,
      email: data.email ?? '',
      nickname: data.nickname ?? ''
    })
  }
}

onMounted(async () => {
  await loadProfile()
  if (typeof store.fetchMainCharacter === 'function' && !store.mainCharacterId) {
    try { await store.fetchMainCharacter() } catch (e) { /* ignore */ }
  }
})

const handleSave = async () => {
  saveError.value = ''

  // 서비스 updateProfile에서 의미 있게 반영되는 필드만 보냄
  const payload = {
    nickname: nickname.value,
    gender: gender.value || null,
    birthdate: birthdate.value || null
  }

  try {
    await updateProfile(payload)
    await loadProfile() // 서버 값으로 재동기화
    router.push('/profile')
  } catch (e) {
    saveError.value = '저장에 실패했습니다. 입력값을 확인해 주세요.'
    console.error(e)
  }
}

const handleCancel = () => {
  router.push('/profile')
}
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="header">
          <h2>정보 수정</h2>
          <button @click="handleCancel" class="close-btn">✕</button>
        </div>

        <div class="character-image">
          <div class="character-circle" :style="{ backgroundColor: wrapperBg }">
            <img v-if="mainImg" :src="mainImg" alt="메인 캐릭터" class="main-character-img" />
            <span v-else class="placeholder">메인<br />캐릭터</span>
          </div>
        </div>

        <div class="form-section">
          <div class="form-group">
            <label>닉네임</label>
            <input v-model="nickname" type="text" class="input-field" />
          </div>

          <div class="form-group">
            <label>이메일</label>
            <input v-model="email" type="email" class="input-field" readonly />
          </div>

          <div class="form-group">
            <label>성별</label>
            <input v-model="gender" type="text" class="input-field" placeholder="예: 남/여 또는 male/female" />
          </div>

          <div class="form-group">
            <label>생년월일</label>
            <input v-model="birthdate" type="date" class="input-field" />
          </div>

          <p v-if="saveError" style="font-size:0.875rem; color:var(--destructive); text-align:center;">
            {{ saveError }}
          </p>
        </div>

        <div class="button-group">
          <button @click="handleCancel" class="cancel-btn">취소</button>
          <button @click="handleSave" class="save-btn">저장</button>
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
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 2rem;
}

/* ✅ close button: glass */
.close-btn {
  width: 2.5rem;
  height: 2.5rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 10px 22px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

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

.character-image {
  display: flex;
  justify-content: center;
  margin-bottom: 2rem;
}

/* ✅ character circle: glass bubble */
.character-circle {
  width: 8rem;
  height: 8rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden; /* 이미지 잘림 방지 */

  background: rgba(255, 255, 255, 0.52);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow:
    0 16px 34px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);

  position: relative;
}

/* (선택) 유리 반사 하이라이트 */
.character-circle::before {
  content: "";
  position: absolute;
  inset: -35%;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.60),
    rgba(255, 255, 255, 0) 55%
  );
  transform: rotate(12deg);
  pointer-events: none;
}

.main-character-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.placeholder {
  text-align: center;
  font-size: 0.875rem;
  color: var(--muted-foreground);
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  font-size: 0.875rem;
  color: var(--muted-foreground);
}

/* ✅ input: glass input */
.input-field {
  width: 100%;
  border-radius: 0.85rem;
  padding: 1rem;
  outline: none;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow:
    0 12px 22px rgba(0, 0, 0, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  color: var(--foreground);
  transition: box-shadow 150ms, transform 120ms, background 120ms;
}

.input-field::placeholder {
  color: var(--muted-foreground);
}

.input-field:focus {
  box-shadow:
    0 16px 30px rgba(0, 0, 0, 0.12),
    0 0 0 2px color-mix(in srgb, var(--primary) 55%, white 45%),
    inset 0 1px 0 rgba(255, 255, 255, 0.60);
}

/* 버튼 그룹 */
.button-group {
  display: flex;
  gap: 0.75rem;
}

.cancel-btn,
.save-btn {
  flex: 1;
  border-radius: 0.9rem;
  padding: 1rem;
  transition: transform 120ms, box-shadow 120ms, opacity 150ms, background 120ms;
}

/* ✅ cancel: glass */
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
  opacity: 0.95;
  box-shadow: 0 16px 30px rgba(0, 0, 0, 0.12);
}

.cancel-btn:active {
  transform: translateY(0);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.10);
}

/* ✅ save: keep primary but glossy */
.save-btn {
  background: color-mix(in srgb, var(--primary) 78%, white 22%);
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.12);
  color: var(--primary-foreground);
}

.save-btn:hover {
  transform: translateY(-1px);
  opacity: 0.96;
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
}

.save-btn:active {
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
