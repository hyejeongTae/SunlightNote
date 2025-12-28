<script setup>
import { RouterView } from 'vue-router'
import { useRouter } from 'vue-router'
import { onMounted, ref } from 'vue'
import { useAppStore } from '@/stores/app'
import bgm from '@/assets/5a.m.Snowy Weather.mp3'
import LoadingOverlay from '@/components/LoadingOverlay.vue'
import { useLoadingStore } from '@/stores/loading'

const loadingStore = useLoadingStore()

const router = useRouter()
const store = useAppStore()
const bgmAudio = ref(null)

//onMounted(() => {
  // 초기 페이지를 로그인페이지로 설정
//  router.push('/login')
//})

onMounted(() => {
  if (bgmAudio.value) {
    store.setBgmAudio(bgmAudio.value)
  }
})
</script>

<template>
  <div class="app-container">
    <RouterView />

    <LoadingOverlay v-if="loadingStore.isLoading" />

    <!-- 배경음악 오디오 -->
    <audio ref="bgmAudio" :src="bgm" loop />
  </div>
</template>

<style>
/* ===== 바깥 영역 (레터박스 배경) ===== */
html, body {
  height: 100%;
  margin: 0;
}

body {
  background: #0b0f14;          /* 앱 바깥 여백 색 */
  display: grid;
  place-items: center;
}

/* ===== 실제 앱 프레임 ===== */
.app-container {
  /* 고정 비율 */
  /* aspect-ratio: 9 / 16; */

  /* 최대 크기 제한 (여기서 앱 사이즈 결정) */
  width: min(420px, 100vw);
  min-height: 100dvh;
  margin: 0 auto;

  /* 내부 스크롤은 각 페이지에서 처리 */
  overflow: hidden;

  background-color: var(--background);
  /* border-radius: 24px; */

  /* 데스크탑에서 앱처럼 보이게 */
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.35);
}

.ad.banner {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  width: min(420px, 100vw);
  z-index: 1000;
}
</style>
