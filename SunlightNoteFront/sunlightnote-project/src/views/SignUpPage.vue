<script setup>
import { signup } from '@/api/auth'
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import logoIcon from '@/assets/logo/imageLogo.png'
import logoText from '@/assets/logo/textLogo.png'

const router = useRouter()

const email = ref('')
const password = ref('')
const nickname = ref('')
const gender = ref('')
const birthdate = ref('')

const errorMessage = ref('')
const showError = (msg) => { errorMessage.value = msg }
const closeError = () => { errorMessage.value = '' }

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const emailDuplicateError = ref('')

watch(email, async (newEmail) => {
  emailDuplicateError.value = ''
})


const validateSignup = () => {
  if (!email.value.trim()) return '이메일을 입력해 주세요.'
  if (!emailPattern.test(email.value.trim())) return '이메일 형식이 올바르지 않아요. (@ 포함)'
  if (emailDuplicateError.value) return emailDuplicateError.value
  if (!password.value.trim()) return '비밀번호를 입력해 주세요.'
  if (password.value.trim().length < 8) return '비밀번호는 8자 이상으로 입력해 주세요.'
  if (!nickname.value.trim()) return '닉네임을 입력해 주세요.'
  if (!birthdate.value) return '생년월일을 선택해 주세요.'
  if (!gender.value) return '성별을 선택해 주세요.'
  return ''
}

const handleSubmit = async () => {
  emailDuplicateError.value = '' //재시도시 이전 중복 에러가 남아있지 않도록 초기화
  const v = validateSignup()
  if (v) return showError(v)

  try {
    await signup({
      email: email.value.trim(),
      password: password.value,
      nickname: nickname.value.trim(),
      gender: gender.value,
      birthdate: birthdate.value
    })
    emailDuplicateError.value = ''
    alert('회원가입이 완료되었습니다!')
    router.push('/login')
  } catch (e) {
    // 백엔드가 에러메시지 내려주면 그걸 보여주기
    const msg =
      e?.response?.data?.message ||
      e?.response?.data?.error ||
      '회원가입에 실패했습니다.'

    if (msg === '이미 사용중인 이메일입니다.') {
      emailDuplicateError.value = msg       
      return showError(validateSignup()) 
    }
    showError(msg)
  }
}
</script>

<template>
  <div class="page-container">
    <div class="scroll-area" ref="scrollAreaRef">
      <div class="content-wrapper">
        <!-- 로고 영역 -->
        <div class="logo-section">
          <img :src="logoIcon" alt="Logo Icon" class="logo-icon" />
          <img :src="logoText" alt="Sunlight Note" class="logo-text" />
        </div>

        <!-- 회원가입 폼 -->
        <div class="form-section">
          <!-- 프로필 이미지 -->
          <!-- <div class="profile-image-section">
            <div class="profile-circle">
              <span class="profile-icon">👤</span>
            </div>
          </div> -->

          <div class="form-group">
            <label>이메일</label>
            <input v-model="email" type="email" placeholder="이메일을 입력하세요" class="input-field" />
          </div>
          <div class="form-group">
            <label>비밀번호</label>
            <input v-model="password" type="password" placeholder="비밀번호를 입력하세요" class="input-field" />
          </div>
          <div class="form-group">
            <label>닉네임</label>
            <input v-model="nickname" type="text" placeholder="닉네임을 입력하세요" class="input-field" />
          </div>
          <div class="form-group">
            <label>생년월일</label>
            <div class="row-group">
              <input v-model="birthdate" type="date" class="input-field" />
              <select v-model="gender" class="input-field select-field">
                <option value="">성별</option>
                <option value="male">남성</option>
                <option value="female">여성</option>
                <option value="none">선택 안 함</option>
              </select>
            </div>
          </div>
          
          <button @click="handleSubmit" class="submit-button">
            가입하기
          </button>
        </div>

        <!-- 오류 팝업(모달) -->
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
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
  padding-top: 45px;
}

.content-wrapper {
  width: 100%;
  max-width: 28rem;
  background-color: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
  padding: 2.5rem;
  border-radius: 1.5rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 2rem;
  gap: 1rem;
}

.logo-icon {
  width: 100px;
  height: auto;
  margin-bottom: -2.5rem;
  filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.1));
}

.logo-text {
  width: 300px;
  height: auto;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.profile-image-section {
  display: flex;
  justify-content: center;
  margin-bottom: 0.5rem;
}

.profile-circle {
  width: 6rem;
  height: 6rem;
  border-radius: 50%;
  background-color: var(--card);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed var(--border);
  cursor: pointer;
  transition: all 200ms;
}

.profile-circle:hover {
  border-color: var(--primary);
  background-color: var(--background);
}

.profile-icon {
  font-size: 3rem;
  color: var(--muted-foreground);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  font-size: 25px;
  font-weight: 500;
  color: var(--foreground);
  margin-left: 0.25rem;
}

.row-group {
    display: flex;
    gap: 0.5rem;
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
}

.select-field {
    width: 40%;
}

.submit-button {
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
  margin-top: 0.5rem;
}

.submit-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.submit-button:active {
  transform: translateY(0);
}

.toggle-section {
  margin-top: 2rem;
  text-align: center;
}

.toggle-button {
  font-size: 0.875rem;
  color: var(--muted-foreground);
  transition: color 150ms;
  background: none;
  border: none;
  cursor: pointer;
}

.toggle-button:hover {
  color: var(--primary);
  font-weight: 500;
}

/* --- modal --- */
.modal-overlay {
  position: fixed;
  inset: 0;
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
  background: var(--primary);
  color: var(--primary-foreground);
  font-weight: 600;
  cursor: pointer;
}
</style>
