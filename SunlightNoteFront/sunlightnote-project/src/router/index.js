// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useLoadingStore } from '@/stores/loading'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginPage.vue')
    },
    {
      path: '/signup',
      name: 'signup',
      component: () => import('@/views/SignUpPage.vue')
    },
    {
      path: '/survey',
      name: 'survey',
      component: () => import('@/views/SurveyPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/HomePage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/dex',
      name: 'dex',
      component: () => import('@/views/CharacterDexPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/character/:id',
      name: 'characterDetail',
      component: () => import('@/views/CharacterDetailPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('@/views/ProfilePage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/profile/edit',
      name: 'profileEdit',
      component: () => import('@/views/ProfileEditPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/weekly',
      name: 'weekly',
      component: () => import('@/views/WeeklyPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/weekly/analysis',
      name: 'weeklyAnalysis',
      component: () => import('@/views/WeeklyAnalysisPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/monthly',
      name: 'monthly',
      component: () => import('@/views/MonthlyCalendarPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/daily',
      name: 'daily',
      component: () => import('@/views/DailyLogPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/daily/view',
      name: 'dailyView',
      component: () => import('@/views/DailyLogViewPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/daily/today',
      name: 'dailyToday',
      component: () => import('@/views/TodayDailyLogViewPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/daily/recommendation',
      name: 'dailyRecommendation',
      component: () => import('@/views/DailyRecommendationViewPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/daily/recommendation/today',
      name: 'dailyRecommendationToday',
      component: () => import('@/views/TodayRecommendationViewPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/walk',
      name: 'walk',
      component: () => import('@/views/WalkStopwatchPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/hobby',
      name: 'hobby',
      component: () => import('@/views/TodayRecommendationViewPage.vue'), // Unified page
      meta: { requiresAuth: true }
    },
    {
      path: '/egg-reward',
      name: 'eggReward',
      component: () => import('@/views/EggRewardPage.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/egg-hatch',
      name: 'eggHatch',
      component: () => import('@/views/EggHatchPage.vue'),
      meta: { requiresAuth: true }
    }
  ]
})

// 네비게이션 가드 + 전역 로딩 오버레이
router.beforeEach(async (to) => {
  const loading = useLoadingStore()
  loading.start()

  const store = useAppStore()
  const isAuthed = !!localStorage.getItem('accessToken')

  // Only attempt cookie-based session verification when landing on home
  // (backend redirects OAuth callbacks to '/') to avoid firing /user/me on
  // every navigation which can cause 403 + router redirects in some browsers.
  if (!isAuthed && store.userId == null && to.name === 'home') {
    try {
      await store.fetchMe({ skipAuthRedirect: true })
    } catch (e) {
      // ignore - not authenticated via cookie
    }
  }

  // 1) 산책 중 이동 제한
  if (store.isWalking && to.name !== 'walk') {
    alert('산책 중에는 다른 페이지로 이동할 수 없습니다')
    loading.stop()
    return false
  }

  // 2) 인증 필요 페이지면 막기
  const isAuthPage = to.name === 'login' || to.name === 'signup'
  const requiresAuth = !!to.meta.requiresAuth

  if (requiresAuth) {
    // store에 유저 정보 없으면 /me로 검증(토큰 유효성 확인)
    if (isAuthed && (store.userId == null || store.isSurveyCompleted == null)) {
      try {
        await store.fetchMe()
      } catch (e) {
        loading.stop()
        if (to.name !== 'login') return { name: 'login' }
        return true
      }
    }
  }

  // 3) 로그인/회원가입 페이지인데 이미 로그인 상태면 홈으로
  if (isAuthPage) {
    const token = localStorage.getItem('accessToken')
    if (!token) {
      loading.stop()
      return true
    }

    try {
      await store.fetchMe()
    } catch (e) {
      store.clearAuth()
      loading.stop()
      return true
    }

    loading.stop()
    return { name: 'home' }
  }

  // 4) 로그인은 했는데 설문 미완료면 survey로 강제
  if (store.userId && !store.isSurveyCompleted && to.name !== 'survey') {
    loading.stop()
    return { name: 'survey' }
  }

  // 5) 설문 완료 + 로그인 상태인데 egg 상태가 없으면 1회 확인
  if (
    isAuthed &&
    store.isSurveyCompleted &&
    !store.egg &&
    to.name !== 'survey' &&
    to.name !== 'login' &&
    to.name !== 'signup'
  ) {
    try {
      await store.fetchMyEgg()
    } catch (e) {
      loading.stop()
      return { name: 'survey' }
    }
  }

  // 6) egg 페이지 직접 진입 방지(조건 안 맞으면 홈)
  if (to.name === 'eggReward') {
    if (!store.egg) {
      try {
        await store.fetchMyEgg()
      } catch (e) {
        loading.stop()
        return { name: 'home' }
      }
    }
  }

  if (to.name === 'eggHatch') {
    if (!store.egg || !store.egg?.hatchedCharacterId) {
      try {
        await store.fetchMyEgg()
      } catch (e) {
        loading.stop()
        return { name: 'home' }
      }
      if (!store.egg || !store.egg?.hatchedCharacterId) {
        loading.stop()
        return { name: 'home' }
      }
    }
  }

  // 여기서는 stop() 하지 않음
  // -> afterEach에서 화면 렌더 직후 내려서 깜빡임 줄임
  return true
})

router.afterEach(() => {
  const loading = useLoadingStore()
  requestAnimationFrame(() => loading.stop())
})

router.onError(() => {
  const loading = useLoadingStore()
  loading.reset()
})

export default router
