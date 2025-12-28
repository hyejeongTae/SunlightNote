// src/stores/app.js
import { getProfile } from '@/api/user'
import {
  getUserCharacters,
  getMainCharacter,
  setMainCharacter as setMainCharacterApi
} from '@/api/usercharacter'
import { getMyEgg as getMyEggApi, checkEgg as checkEggApi, giveEggBySurvey as giveEggBySurveyApi } from '@/api/egg'
import { getDailyLog as getDailyLogApi } from '@/api/dailylog'
import { characterIdToSlotId } from '@/constants/characterMap'

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore(
  'app',
  () => {
    // ---- util ----
    const normalizeCharacterId = (id) => {
      if (!id) return null
      return String(id).trim().replace(/-/g, '_').toLowerCase()
    }

    // ---- State ----
    const isAccountDeactivated = ref(false)
    const setAccountDeactivated = (flag) => {
      isAccountDeactivated.value = !!flag
    }

    // store 내부 id는 항상 normalize된 형태로 유지
    const mainCharacterId = ref(null) // ex) 'wind_liv'
    const mainCharacterType = ref('wind') // wind/water/grass/earth

    const isWalking = ref(false)

    // egg
    const egg = ref(null) // EggDto 전체 저장
    const hasEgg = ref(false)

    const ownedCharacters = ref([])
    const currentMainCharacterComment = ref('') // 오늘의 캐릭터 코멘트
    const mainCharacterComment = ref('') // 대표 캐릭터의 전반적인 코멘트

    // bgm
    const isBgmPlaying = ref(false)
    const bgmAudio = ref(null)

    // 로그인 유저 정보
    // 로그인 유저 정보
    const userId = ref(null)
    const email = ref('')
    const nickname = ref('')
    const joinDate = ref('')

    const setAuth = (payload) => {
      userId.value = payload.userId ?? null
      email.value = payload.email ?? ''
      nickname.value = payload.nickname ?? ''
      // 서버의 createdAt(YYYY-MM-DD)을 joinDate로 저장
      joinDate.value = payload.joinDate ?? ''
    }

    const clearAuth = () => {
      userId.value = null
      email.value = ''
      nickname.value = ''
      joinDate.value = ''
      isAccountDeactivated.value = false

      // user state reset
      mainCharacterId.value = null
      mainCharacterType.value = 'wind'
      ownedCharacters.value = []
      egg.value = null
      hasEgg.value = false

      isSurveyCompleted.value = false
      surveyData.value = { mealsPerDay: 3, walkingMinutes: 60, sleepHours: 9, waterCups: 8 }
      dailyLogs.value = {}
      currentMainCharacterComment.value = ''
      mainCharacterComment.value = ''
      localStorage.removeItem('accessToken')
    }

    // fetchMe supports an option to skip triggering the global auth redirect
    // on 401/403 (used for silent cookie-based session checks). Usage:
    // await fetchMe({ skipAuthRedirect: true })
    const fetchMe = async ({ skipAuthRedirect = false } = {}) => {
      const { data } = await getProfile(skipAuthRedirect ? { skipAuthRedirect: true } : undefined)
      setAuth({
        userId: data.userId ?? data.id,
        email: data.email,
        nickname: data.nickname,
        joinDate: data.createdAt
      })

      if (typeof data.status === 'boolean') {
        isAccountDeactivated.value = !data.status
      }

      // 설문 완료 여부 판단 (알이 있거나, 캐릭터가 1개 이상이면 설문 완료로 간주)
      try {
        await fetchMyEgg()
      } catch (e) {
        egg.value = null
        hasEgg.value = false
      }

      try {
        await fetchUserCharacters()
      } catch (e) {
        ownedCharacters.value = []
      }

      // 조건: 알 존재 OR 캐릭터 존재 => 설문 완료
      if (hasEgg.value || (ownedCharacters.value && ownedCharacters.value.length > 0)) {
        isSurveyCompleted.value = true
      } else {
        isSurveyCompleted.value = false
      }

      // 오늘 데일리 로그 여부 확인
      try {
        const now = new Date()
        const y = now.getFullYear()
        const m = String(now.getMonth() + 1).padStart(2, '0')
        const d = String(now.getDate()).padStart(2, '0')
        const today = `${y}-${m}-${d}`

        const { data: todayLog } = await getDailyLogApi(today)
        if (todayLog) {
          registerDailyLog(todayLog)
        }
      } catch (e) {
        // ignore
      }

      return data
    }

    // ---- survey ----
    const surveyData = ref({
      mealsPerDay: 3,
      walkingMinutes: 60,
      sleepHours: 9,
      waterCups: 8
    })

    const isSurveyCompleted = ref(false)

    function completeSurvey(data) {
      updateSurveyData(data)
      isSurveyCompleted.value = true
    }

    const dailyLogs = ref({})
    const walkTime = ref(0)

    // ---- userCharacter mapping helpers ----
    const toSlotIdFromDto = (dto) => {
      const slotId = characterIdToSlotId?.[dto?.characterId]
      return slotId ? normalizeCharacterId(slotId) : null
    }

    // ---- userCharacter Actions (API 연동) ----
    const fetchUserCharacters = async () => {
      const { data } = await getUserCharacters()
      const slots = (Array.isArray(data) ? data : [])
        .map(toSlotIdFromDto)
        .filter(Boolean)

      ownedCharacters.value = slots
      return data
    }

    const fetchMainCharacter = async () => {
      const { data } = await getMainCharacter()
      const slotId = toSlotIdFromDto(data)

      if (slotId) {
        mainCharacterId.value = slotId
        mainCharacterType.value = String(data?.characterType ?? slotId.split('_')[0]).toLowerCase()
      }

      return data
    }

    // 대표 캐릭터 서버 반영용 (상세페이지에서 사용)
    const changeMainCharacterByCharacterId = async (characterId) => {
      await setMainCharacterApi(characterId)
      await fetchMainCharacter()
      await fetchUserCharacters()
    }

    // ---- egg Actions (API 연동) ----
    const fetchMyEgg = async () => {
      // 알이 없는 유저면 백엔드에서 500/404가 날 수 있으니 호출한 쪽에서 try/catch 권장
      const { data } = await getMyEggApi()
      egg.value = data ?? null
      hasEgg.value = !!egg.value
      return data
    }

    // POST /api/egg 결과
    // 0: 7일 미완료/조건불충족
    // 1: 부화(7일)
    // 2: 알 지급(새 알 생성)
    // 3: 첫 데일리로그 1개 작성 시 즉시 부화
    const runCheckEggAndSync = async () => {
      const { data: result } = await checkEggApi()

      // 알 상태 최신화
      // (부화/지급 후 화면에서 egg.type/hatchedCharacterId 필요)
      try {
        await fetchMyEgg()
      } catch (e) {
        // 알이 없거나 서버가 아직 알을 만들지 못한 경우 방어
        egg.value = null
        hasEgg.value = false
      }

      // 부화가 발생한 경우 서버에서 user_character가 추가되므로 즉시 동기화
      if (result === 1 || result === 3) {
        await fetchMainCharacter()
        await fetchUserCharacters()
      }

      return result
    }

    const submitEggSurvey = async () => {
      const payload = {
        mealCount: surveyData.value.mealsPerDay,
        sleepCount: surveyData.value.sleepHours,
        walkCount: surveyData.value.walkingMinutes,
        waterCount: surveyData.value.waterCups
      }
      await giveEggBySurveyApi(payload)

      // 설문 지급 후 알 상태 반영
      try {
        await fetchMyEgg()
      } catch (e) {
        egg.value = null
        hasEgg.value = false
      }
    }

    // ---- Actions ----
    function activateAccount() {
      isAccountDeactivated.value = false
    }

    // 로컬 UI 상태용(서버 비활성화 아님)
    function deactivateAccount() {
      isAccountDeactivated.value = true
    }

    function setMainCharacter(characterId) {
      const normalized = normalizeCharacterId(characterId)
      if (!normalized) return

      mainCharacterId.value = normalized
      mainCharacterType.value = normalized.split('_')[0]
    }

    function registerDailyLog(log) {
      if (!log || !log.date) return
      dailyLogs.value[log.date] = log

      // 오늘 날짜의 로그라면 코멘트 상태 업데이트
      const now = new Date()
      const y = now.getFullYear()
      const m = String(now.getMonth() + 1).padStart(2, '0')
      const d = String(now.getDate()).padStart(2, '0')
      const today = `${y}-${m}-${d}`

      if (log.date === today && log.dailySummary) {
        currentMainCharacterComment.value = log.dailySummary
        mainCharacterComment.value = log.dailySummary
      }
    }

    function unregisterDailyLog(date) {
      if (!date) return
      delete dailyLogs.value[date]

      const now = new Date()
      const y = now.getFullYear()
      const m = String(now.getMonth() + 1).padStart(2, '0')
      const d = String(now.getDate()).padStart(2, '0')
      const today = `${y}-${m}-${d}`

      if (date === today) {
        currentMainCharacterComment.value = ''
        mainCharacterComment.value = ''
      }
    }

    function setWalkingState(state) {
      isWalking.value = state
    }

    function updateSurveyData(data) {
      surveyData.value = { ...surveyData.value, ...data }
    }

    function setBgmAudio(el) {
      bgmAudio.value = el
    }

    async function toggleBgm() {
      if (!bgmAudio.value) return

      try {
        if (isBgmPlaying.value) {
          bgmAudio.value.pause()
          isBgmPlaying.value = false
        } else {
          await bgmAudio.value.play()
          isBgmPlaying.value = true
        }
      } catch (e) {
        console.error('배경음악 재생 실패:', e)
      }
    }

    // ---- Computed ----
    const currentMainCharacterColor = computed(() => {
      const colors = {
        wind: '#DDE2E8',
        water: '#83C5E8',
        grass: '#7BCB6B',
        earth: '#C18A74'
      }
      return colors[mainCharacterType.value]
    })

    const currentMainCharacterName = computed(() => {
      const names = {
        wind: '바람',
        water: '물',
        grass: '풀',
        earth: '흙'
      }
      return names[mainCharacterType.value]
    })

    const hasDailyLogToday = computed(() => {
      const now = new Date()
      const y = now.getFullYear()
      const m = String(now.getMonth() + 1).padStart(2, '0')
      const d = String(now.getDate()).padStart(2, '0')
      const today = `${y}-${m}-${d}`
      return !!dailyLogs.value[today]
    })

    // ---- Helpers ----
    const isOwnedCharacter = (id) => {
      const normalized = normalizeCharacterId(id)
      if (!normalized) return false
      return Array.isArray(ownedCharacters.value) && ownedCharacters.value.includes(normalized)
    }

    return {
      // util
      normalizeCharacterId,

      // State
      isAccountDeactivated,
      setAccountDeactivated,
      mainCharacterId,
      mainCharacterType,
      egg,
      hasEgg,
      ownedCharacters,
      isWalking,
      surveyData,
      dailyLogs,
      walkTime,
      isBgmPlaying,
      userId,
      email,
      nickname,
      isSurveyCompleted,
      currentMainCharacterComment,
      mainCharacterComment,

      // Auth / Survey
      fetchMe,
      clearAuth,
      setAuth,
      completeSurvey,

      // userCharacter (API)
      fetchUserCharacters,
      fetchMainCharacter,
      changeMainCharacterByCharacterId,

      // egg (API)
      fetchMyEgg,
      runCheckEggAndSync,
      submitEggSurvey,

      // Actions
      activateAccount,
      deactivateAccount,
      setMainCharacter, // 로컬용(유지)
      registerDailyLog,
      unregisterDailyLog,
      setWalkingState,
      updateSurveyData,
      setBgmAudio,
      toggleBgm,

      // Helpers
      isOwnedCharacter,

      // Computed
      // Computed
      currentMainCharacterColor,
      currentMainCharacterName,
      hasDailyLogToday,

      // User Info
      joinDate
    }
  },
  {
    persist: true
  }
)
