<script setup>
defineProps({
  data: {
    type: Object,
    required: true
  }
})

const openDetail = (url) => {
    if(url) window.open(url, '_blank')
}
</script>

<template>
  <div class="recommend-card book-card">
    <div class="thumbnail-wrapper" v-if="data.thumbnailUrl">
        <img :src="data.thumbnailUrl" alt="Book Thumbnail" class="thumbnail" />
    </div>
    <div class="info-wrapper">
        <span class="category-badge">책 추천</span>
        <h3 class="title">{{ data.title }}</h3>
        <p class="author">{{ data.author }}</p>
        <p class="summary">{{ data.summary }}</p>
        
        <button v-if="data.detailUrl" @click="openDetail(data.detailUrl)" class="detail-btn">
            자세히 보기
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

.thumbnail-wrapper {
    width: 140px;
    height: 200px;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 8px 16px rgba(0,0,0,0.1);
}

.thumbnail {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.info-wrapper {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 0.5rem;
}

.category-badge {
    background: var(--muted);
    color: var(--muted-foreground);
    padding: 0.25rem 0.75rem;
    border-radius: 9999px;
    font-size: 0.8rem;
    font-weight: 600;
}

.title {
    font-size: 1.25rem;
    font-weight: 700;
    color: var(--foreground);
}

.author {
    font-size: 0.95rem;
    color: var(--muted-foreground);
}

.summary {
    font-size: 0.9rem;
    color: var(--foreground);
    line-height: 1.6;
    margin-top: 0.5rem;
    word-break: keep-all;
}

.detail-btn {
    margin-top: 1rem;
    padding: 0.75rem 2rem;
    background: var(--primary);
    color: white;
    border: none;
    border-radius: 1rem;
    font-weight: 600;
    cursor: pointer;
    transition: transform 0.2s;
}

.detail-btn:hover {
    transform: translateY(-2px);
}
</style>
