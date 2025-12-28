<script setup>
import { computed } from 'vue'

const { data } = defineProps({
  data: {
    type: Object,
    required: true
  }
})

const extractYoutubeId = (url) => {
  if (!url) return ''
  // watch?v=xxxx / youtu.be/xxxx / embed/xxxx / shorts/xxxx 대응
  const patterns = [
    /[?&]v=([^&]+)/,
    /youtu\.be\/([^?&]+)/,
    /youtube\.com\/embed\/([^?&]+)/,
    /youtube\.com\/shorts\/([^?&]+)/
  ]
  for (const p of patterns) {
    const m = url.match(p)
    if (m?.[1]) return m[1]
  }
  return ''
}

const recipe = computed(() => {
  const youtubeUrl = data.recipeYoutubeUrl ?? data.youtubeUrl ?? ''
  const videoId = extractYoutubeId(youtubeUrl)

  // 백엔드 썸네일이 없으면(목업/임시) videoId로 자동 생성
  const thumbnailUrl =
    (data.thumbnailUrl ?? '') ||
    (videoId ? `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg` : '')

  return {
    name: data.recipeName ?? data.name ?? '',
    shortDesc: data.recipeShortDesc ?? data.shortDesc ?? '',
    cookTimeMin: data.recipeCookTimeMin ?? data.cookTimeMin ?? null,
    youtubeUrl,
    thumbnailUrl
  }
})

const openYoutube = (url) => {
  if (url) window.open(url, '_blank')
}
</script>

<template>
  <div class="recommend-card recipe-card">
    <div class="icon-wrapper">🍳</div>

    <div class="info-wrapper">
      <span class="category-badge">레시피 추천</span>
      <h3 class="title">{{ recipe.name }}</h3>

      <div v-if="recipe.cookTimeMin != null" class="time-badge">
        ⏱️ 조리시간 {{ recipe.cookTimeMin }}분
      </div>

      <p class="desc">{{ recipe.shortDesc }}</p>

      <!-- 썸네일 + 링크 둘 다 있을 때만 미리보기 -->
      <div
        v-if="recipe.thumbnailUrl && recipe.youtubeUrl"
        class="youtube-preview"
        @click="openYoutube(recipe.youtubeUrl)"
      >
        <img :src="recipe.thumbnailUrl" alt="youtube thumbnail" />
        <div class="play-overlay">▶</div>
      </div>

      <!-- 썸네일이 없거나(혹은 생성 실패) 링크만 있으면 버튼 -->
      <button
        v-else-if="recipe.youtubeUrl"
        @click="openYoutube(recipe.youtubeUrl)"
        class="youtube-btn"
      >
        영상 보러가기
      </button>
    </div>
  </div>
</template>


<style scoped>
.recommend-card {
    background: white;
    border-radius: 1.5rem;
    padding: 2rem;
    box-shadow: 0 4px 20px rgba(0,0,0,0.05);
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 1.5rem;
}

.icon-wrapper {
    font-size: 3rem;
    background: #FCE8E6;
    width: 80px;
    height: 80px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.info-wrapper {
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 0.5rem;
}

.category-badge {
    background: #FCE8E6;
    color: #EA4335;
    padding: 0.25rem 0.75rem;
    border-radius: 9999px;
    font-size: 0.8rem;
    font-weight: 600;
}

.time-badge {
    background: #F8F9FA;
    color: var(--muted-foreground);
    padding: 0.25rem 0.75rem;
    border-radius: 0.5rem;
    font-size: 0.85rem;
    margin-bottom: 0.5rem;
}

.title {
    font-size: 1.4rem;
    font-weight: 700;
    color: var(--foreground);
    margin-top: 0.25rem;
}

.desc {
    font-size: 0.95rem;
    color: var(--foreground);
    line-height: 1.5;
    word-break: keep-all;
    margin-bottom: 1rem;
}

.youtube-btn {
    width: 100%;
    padding: 0.75rem 2rem;
    background: #FF0000;
    color: white;
    border: none;
    border-radius: 1rem;
    font-weight: 600;
    cursor: pointer;
    transition: transform 0.2s;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.5rem;
}

.youtube-btn:hover {
    transform: translateY(-2px);
}

.youtube-preview {
  position: relative;
  width: 100%;
  border-radius: 1rem;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 6px 14px rgba(0,0,0,0.08);
}

.youtube-preview img {
  width: 100%;
  display: block;
}

.play-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 3rem;
  color: white;
  background: rgba(0,0,0,0.25);
}

</style>
