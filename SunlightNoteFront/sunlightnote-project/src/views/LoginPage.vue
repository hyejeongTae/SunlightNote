<script setup>
import { login } from '@/api/auth'
import http from '@/api/http'
import { activate } from '@/api/user'
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import logoIcon from '@/assets/logo/imageLogo.png'
import logoText from '@/assets/logo/textLogo.png'

const router = useRouter()
const store = useAppStore()

const email = ref('')
const password = ref('')

const errorMessage = ref('')
const showError = (msg) => {
  errorMessage.value = msg
}
const closeError = () => {
  errorMessage.value = ''
}

const validate = () => {
  if (!email.value.trim() || !password.value.trim()) {
    return '이메일과 비밀번호를 입력해 주세요.'
  }
  // '@' 포함 여부 + 간단 이메일 형식 체크
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailPattern.test(email.value.trim())) {
    return '이메일 형식이 올바르지 않아요. (@ 포함)'
  }
  return ''
}

const handleLogin = async () => {
  const v = validate()
  if (v) {
    showError(v)
    return
  }

  try {
    const res = await login({ email: email.value, password: password.value })
    const token = res.data.accessToken
    localStorage.setItem('accessToken', token)

    // 즉시 axios 기본 헤더에 토큰 설정하여 다음 요청에서 누락되지 않게 함
    http.defaults.headers.common.Authorization = `Bearer ${token}`
    console.log('[login] token set in localStorage and axios default', token)
    console.log('[login] http.defaults.headers.common.Authorization=', http.defaults.headers?.common?.Authorization)

    // 서버에서 세션(쿠키) 기반 인증을 사용할 수도 있으므로 fetchMe는 항상 호출
    try {
      await store.fetchMe()
      console.log('[login] fetchMe() success, store.userId=', store.userId)
    } catch (err) {
      console.warn('[login] fetchMe() failed', err)
    }

    if (!store.isSurveyCompleted) {
      router.push('/survey')
      return
    }

    router.push('/')
  } catch (e) {
    const status = e?.response?.status
    const code = e?.response?.data?.code

    // 비활성화 계정: 백에서 423(LOCKED) + code 내려줌
    if (status === 423 || code === 'ACCOUNT_DEACTIVATED') {
      // 모달 띄우기용 플래그
      store.setAccountDeactivated(true) // store에 액션 만들어둔 경우
      // store.isAccountDeactivated = true (옵션API store면 가능, setup store면 액션 권장)
      return
    }

    if (status === 404) showError('해당 이메일의 계정을 찾을 수 없어요.')
    else if (status === 401) showError('이메일 또는 비밀번호가 올바르지 않아요.')
    else showError('로그인에 실패했어요.')
  }
}

const handleActivate = async () => {
  try {
    await activate({ email: email.value, password: password.value })

    // 모달 닫기
    store.setAccountDeactivated(false)

    // 활성화 후 UX: 바로 로그인 재시도
    await handleLogin()
  } catch (e) {
    const status = e?.response?.status
    const code = e?.response?.data?.code

    if (status === 404 || code === 'USER_NOT_FOUND') showError('해당 이메일의 계정을 찾을 수 없어요.')
    else if (status === 401 || code === 'BAD_CREDENTIALS') showError('비밀번호가 올바르지 않아요.')
    else showError('계정 활성화에 실패했습니다. 비밀번호를 확인해주세요.')
  }
}


const handleCancel = () => {
  store.clearAuth()
  password.value = '' // 비밀번호 초기화
}

</script>

<template>
  <div class="page-container">
    <div class="scroll-area">
      <div class="content-wrapper">
        <div class="logo-section">
          <img :src="logoIcon" alt="Logo Icon" class="logo-icon" />
          <img :src="logoText" alt="Sunlight Note" class="logo-text" />
        </div>

        <!-- 로그인 폼 (항상 표시) -->
        <div class="login-form">
          <form class="login-form" @submit.prevent="handleLogin" novalidate>
            <div class="form-group">
              <label>이메일</label>
              <input v-model="email" type="email" placeholder="이메일을 입력하세요" class="input-field" required />
            </div>

            <div class="form-group">
              <label>비밀번호</label>
              <input v-model="password" type="password" placeholder="비밀번호를 입력하세요" class="input-field" required />
            </div>

            <button type="submit" class="login-button">로그인</button>
          </form>

          <div class="login-container">
            <a href="https://sunlightnote.site/api/oauth/kakao/login" class="kakao-login-btn">
              <img src="@/assets/kakao_login_large_wide.png" alt="카카오 로그인" />
            </a>
          </div>
          

          <div class="signup-link">
            <button @click="router.push('/signup')">
              계정이 없으신가요? <span class="link-text">회원가입</span>
            </button>
          </div>
        </div>

        <!-- 비활성화 안내 모달 -->
        <div v-if="store.isAccountDeactivated" class="modal-overlay">
          <div class="modal-card warning-card-style">
            <div class="warning-icon">
              <span>⚠️</span>
            </div>
            <h3>비활성화된 계정입니다</h3>
            <p>이 계정은 현재 비활성화 상태입니다.<br />다시 활성화하시겠습니까?</p>
            
            <div class="modal-actions">
              <button @click="handleActivate" class="activate-button">예, 활성화합니다</button>
              <button @click="handleCancel" class="secondary-button">아니오</button>
            </div>
          </div>
        </div>

        <!-- 오류 팝업 -->
        <div v-if="errorMessage" class="modal-overlay" @click.self="closeError">
          <div class="modal-card">
            <p class="modal-text">{{ errorMessage }}</p>
            <button class="modal-btn" @click="closeError">확인</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>


<style scoped>
.page-container {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--background) 0%, var(--muted) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
}

.content-wrapper {
  width: 100%;
  max-width: 28rem;
  background-color: rgba(255, 255, 255, 0.5);
  /* Glassmorphism visual aid */
  backdrop-filter: blur(10px);
  padding: 2.5rem;
  border-radius: 1.5rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  /* margin-bottom: 2rem; */
  gap: 1rem;
}

.logo-icon {
  width: 100px;
  height: auto;
  margin-top: -1rem;
  margin-bottom: -2.5rem;
  filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.1));
}

.logo-text {
  width: 300px;
  height: auto;
}

.deactivated-section {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.warning-card {
  background-color: var(--card);
  border-radius: 1rem;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  text-align: center;
  border: 1px solid var(--border);
}

.warning-icon {
  width: 4rem;
  height: 4rem;
  background-color: var(--muted);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1rem;
  font-size: 2rem;
}

.warning-card h3 {
  margin-bottom: 0.5rem;
  font-weight: 600;
}

.warning-card p {
  font-size: 0.875rem;
  color: var(--muted-foreground);
}

.activate-button,
.login-button {
  width: 100%;
  background-color: var(--primary);
  color: var(--primary-foreground);
  border-radius: 0.75rem;
  padding: 1rem;
  font-weight: 600;
  transition: all 200ms ease;
  border: none;
  cursor: pointer;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.activate-button:hover,
.login-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.activate-button:active,
.login-button:active {
  transform: translateY(0);
}

.secondary-button {
  width: 100%;
  background-color: var(--muted);
  color: var(--foreground);
  border-radius: 0.75rem;
  padding: 1rem;
  transition: all 200ms;
  border: none;
  cursor: pointer;
}

.secondary-button:hover {
  opacity: 0.8;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  /* gap: 0.2rem; */
}

.form-group label {
  font-size: 25px;
  font-weight: 500;
  color: var(--foreground);
  margin-left: 0.25rem;
}

.input-field {
  width: 100%;
  background-color: var(--card);
  border-radius: 0.75rem;
  padding: 1rem;
  border: 1px solid var(--border);
  outline: none;
  transition: all 200ms;
  font-size: 1rem;
}

.input-field:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(var(--primary-rgb), 0.1);
  /* Assuming primary has an rgb var or similar fallback */
}

.signup-link {
  text-align: center;
  /* margin-top: 0.5rem; */
}

.signup-link button {
  font-size: 0.875rem;
  color: var(--muted-foreground);
  transition: color 150ms;
  background: none;
  border: none;
  cursor: pointer;
}

.signup-link button:hover {
  color: var(--foreground);
}

.link-text {
  color: var(--primary);
  font-weight: 600;
  margin-left: 0.25rem;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  /* top/right/bottom/left 0 */
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-card {
  width: min(320px, 90vw);
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}

.modal-text {
  margin: 0 0 12px;
  font-size: 14px;
  line-height: 1.4;
}

.modal-btn {
  width: 100%;
  height: 44px;
  border: 0;
  border-radius: 12px;
  background: #b98d77;
  /* 너 버튼색에 맞춰 조정 */
  color: #fff;
  font-weight: 600;
  cursor: pointer;
}
</style>
