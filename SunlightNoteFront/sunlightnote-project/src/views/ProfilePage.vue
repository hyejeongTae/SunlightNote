<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import BottomNav from '@/components/BottomNav.vue'

import { getProfile, deactivate as deactivateApi } from '@/api/user'

const router = useRouter()
const store = useAppStore()

const profile = ref(null)

const showDeactivateDialog = ref(false)
const deactivatePassword = ref('')
const deactivateError = ref('')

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

// id -> 이미지 매핑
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

// 메인 캐릭터 id -> 이름
const mainCharacterNameMap = {
  wind_liv: '리브',
  wind_chick: '병아리',
  wind_magpie: '까치',
  wind_sparrow: '참새',

  water_miru: '미루',
  water_crab: '꽃게',
  water_jellyfish: '해파리',
  water_shellfish: '조개',

  grass_ruru: '루루',
  grass_cat: '고양이',
  grass_dog: '강아지',
  grass_racoon: '너구리',

  earth_gran: '그란',
  earth_bear: '곰',
  earth_elephant: '코끼리',
  earth_rabbit: '토끼'
}

const normalizeId = (v) => {
  if (!v) return ''
  return typeof store.normalizeCharacterId === 'function'
    ? store.normalizeCharacterId(v)
    : String(v).trim().replace(/-/g, '_').toLowerCase()
}

const mainId = computed(() => normalizeId(store.mainCharacterId))
const mainImg = computed(() => (mainId.value ? characterImageMap[mainId.value] ?? null : null))
const mainCharacterName = computed(() => mainCharacterNameMap[mainId.value] || store.currentMainCharacterName || '캐릭터')

const wrapperBg = computed(() => {
  const t = store.mainCharacterType
  const c = typeColors[t]
  return c ? `${c}40` : 'var(--card)'
})

const formatDate = (v) => {
  if (!v) return '-'
  const s = String(v)
  if (s.includes('T')) return s.split('T')[0]
  if (s.includes(' ')) return s.split(' ')[0]
  return s.slice(0, 10)
}

const formatGender = (v) => {
  if (!v) return '-'
  const g = String(v).toLowerCase()
  if (g === 'm' || g === 'male' || g === 'man' || g === '남' || g === '남자') return '남성'
  if (g === 'f' || g === 'female' || g === 'woman' || g === '여' || g === '여자') return '여성'
  return v
}

const loadProfile = async () => {
  const { data } = await getProfile()
  profile.value = data

  // store auth 동기화(다른 화면에서 store.email/nickname 쓰면 일관성 유지)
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

const handleEdit = () => {
  router.push('/profile/edit')
}

const handleDeactivate = () => {
  deactivatePassword.value = ''
  deactivateError.value = ''
  showDeactivateDialog.value = true
}

const handleConfirmDeactivate = async () => {
  deactivateError.value = ''
  const pw = deactivatePassword.value.trim()
  if (!pw) {
    deactivateError.value = '비밀번호를 입력해 주세요.'
    return
  }
  try {
    await deactivateApi({ password: pw })
    showDeactivateDialog.value = false
    if (typeof store.clearAuth === 'function') store.clearAuth()
    router.push('/login')
  } catch (e) {
    deactivateError.value = '비밀번호가 일치하지 않거나 요청에 실패했습니다.'
    console.error(e)
  }
}

const handleBack = () => {
  router.push('/')
}

// 화면 표시값
const displayNickname = computed(() => profile.value?.nickname ?? store.nickname ?? '-')
const displayEmail = computed(() => profile.value?.email ?? store.email ?? '-')
const displayGender = computed(() => formatGender(profile.value?.gender))
const displayBirthdate = computed(() => formatDate(profile.value?.birthdate))
const displayCreatedAt = computed(() => formatDate(profile.value?.createdAt))
const displayStatus = computed(() => {
  const s = profile.value?.status
  if (s === true) return '활성'
  if (s === false) return '비활성'
  return '-'
})
</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content">
        <div class="header">
          <h2>내 정보</h2>
          <button @click="handleBack" class="close-btn">✕</button>
        </div>

        <div class="character-image">
          <div class="character-circle" :style="{ backgroundColor: wrapperBg }">
            <img v-if="mainImg" :src="mainImg" alt="메인 캐릭터" class="main-character-img" />
            <span v-else class="placeholder">메인<br />캐릭터</span>
          </div>
        </div>

        <div class="info-list">
          <div class="info-card">
            <p class="label">닉네임</p>
            <p class="value">{{ displayNickname }}</p>
          </div>
          <div class="info-card">
            <p class="label">이메일</p>
            <p class="value">{{ displayEmail }}</p>
          </div>
          <div class="info-card">
            <p class="label">성별</p>
            <p class="value">{{ displayGender }}</p>
          </div>
          <div class="info-card">
            <p class="label">생년월일</p>
            <p class="value">{{ displayBirthdate }}</p>
          </div>
          <div class="info-card">
            <p class="label">가입일</p>
            <p class="value">{{ displayCreatedAt }}</p>
          </div>
          <div class="info-card">
            <p class="label">상태</p>
            <p class="value">{{ displayStatus }}</p>
          </div>
          <div class="info-card">
            <p class="label">메인 캐릭터</p>
            <p class="value">{{ mainCharacterName }}</p>
          </div>
        </div>

        <div class="button-group">
          <button @click="handleEdit" class="edit-btn">수정하기</button>
          <button @click="handleDeactivate" class="deactivate-btn">비활성화</button>
        </div>
      </div>
    </div>

    <div v-if="showDeactivateDialog" class="modal-overlay" @click="showDeactivateDialog = false">
      <div class="modal-content" @click.stop>
        <h3>계정을 비활성화하시겠습니까?</h3>
        <p>비활성화 후에도 다시 활성화할 수 있습니다.</p>

        <div style="display:flex; flex-direction:column; gap:0.5rem; margin-bottom:1rem;">
          <input
            v-model="deactivatePassword"
            type="password"
            class="input-like"
            placeholder="비밀번호 입력"
          />
          <p v-if="deactivateError" style="font-size:0.875rem; color:var(--destructive); text-align:center;">
            {{ deactivateError }}
          </p>
        </div>

        <div class="modal-buttons">
          <button @click="showDeactivateDialog = false" class="cancel-btn">취소</button>
          <button @click="handleConfirmDeactivate" class="confirm-btn-destructive">비활성화</button>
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
  overflow: hidden;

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

.info-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

/* ✅ info card: glass tile */
.info-card {
  border-radius: 0.9rem;
  padding: 1rem;

  background: rgba(255, 255, 255, 0.50);
  border: 1px solid rgba(255, 255, 255, 0.30);
  box-shadow:
    0 14px 28px rgba(0, 0, 0, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.label {
  font-size: 0.875rem;
  color: var(--muted-foreground);
  margin-bottom: 0.25rem;
}

.value {
  font-size: 1rem;
}

.button-group {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.edit-btn,
.deactivate-btn {
  width: 100%;
  border-radius: 0.9rem;
  padding: 1rem;
  transition: transform 120ms, box-shadow 120ms, opacity 150ms, background 120ms;
}

/* ✅ edit: keep primary but a bit glossy */
.edit-btn {
  background: color-mix(in srgb, var(--primary) 78%, white 22%);
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.12);
  color: var(--primary-foreground);
}

.edit-btn:hover {
  transform: translateY(-1px);
  opacity: 0.96;
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
}

.edit-btn:active {
  transform: translateY(0);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

/* ✅ deactivate: glass-muted */
.deactivate-btn {
  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.10);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  color: var(--muted-foreground);
}

.deactivate-btn:hover {
  transform: translateY(-1px);
  opacity: 0.95;
  box-shadow: 0 16px 30px rgba(0, 0, 0, 0.12);
}

.deactivate-btn:active {
  transform: translateY(0);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.10);
}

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

/* ✅ modal: glass panel */
.modal-content {
  border-radius: 1.1rem;
  padding: 1.5rem;
  width: 100%;
  max-width: 24rem;

  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow: 0 22px 60px rgba(0, 0, 0, 0.22);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.modal-content h3 {
  text-align: center;
  margin-bottom: 1rem;
}

.modal-content p {
  text-align: center;
  font-size: 0.875rem;
  color: var(--muted-foreground);
  margin-bottom: 1rem;
}

.modal-buttons {
  display: flex;
  gap: 0.75rem;
}

.cancel-btn,
.confirm-btn-destructive {
  flex: 1;
  border-radius: 0.9rem;
  padding: 0.8rem;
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

/* ✅ destructive: keep red but glossy */
.confirm-btn-destructive {
  background: color-mix(in srgb, var(--destructive) 82%, white 18%);
  border: 1px solid rgba(255, 255, 255, 0.22);
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.14);
  color: var(--destructive-foreground);
}

.confirm-btn-destructive:hover {
  transform: translateY(-1px);
  opacity: 0.96;
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.16);
}

.confirm-btn-destructive:active {
  transform: translateY(0);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.14);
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

/* ✅ input-like: glass input */
.input-like {
  width: 100%;
  border-radius: 0.85rem;
  padding: 0.95rem 1rem;
  outline: none;

  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.35);
  box-shadow:
    0 12px 22px rgba(0, 0, 0, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  color: var(--foreground);
}

.input-like::placeholder {
  color: var(--muted-foreground);
}

.input-like:focus {
  box-shadow:
    0 16px 30px rgba(0, 0, 0, 0.12),
    0 0 0 2px color-mix(in srgb, var(--primary) 55%, white 45%),
    inset 0 1px 0 rgba(255, 255, 255, 0.60);
}
</style>

