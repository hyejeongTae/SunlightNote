<script setup>
import KakaoMiniMap from '@/components/KakaoMiniMap.vue'
defineProps({
  data: {
    type: Object,
    required: true
  }
})

const openMap = (url) => {
    if(url) window.open(url, '_blank')
}
</script>

<template>
  <div class="recommend-card trail-card">
    <div class="icon-wrapper">
        🌳
    </div>
    <KakaoMiniMap :lat="data.trailLat" :lng="data.trailLng" />
    <div class="info-wrapper">
        <span class="category-badge">산책로 추천</span>
        <h3 class="title">{{ data.trailName }}</h3>
        <p class="region">{{ data.trailRegion }}</p>
        
        <div class="detail-box">
            <div class="detail-item">
                <span class="label">추천 포인트</span>
                <span class="value highlight">{{ data.trailHighlight }}</span>
            </div>
            <div class="detail-item address">
                <span class="label">주소</span>
                <span class="value">{{ data.trailAddress }}</span>
            </div>
        </div>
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
    background: #E6F4EA;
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
    background: #E6F4EA;
    color: #34A853;
    padding: 0.25rem 0.75rem;
    border-radius: 9999px;
    font-size: 0.8rem;
    font-weight: 600;
}

.title {
    font-size: 1.4rem;
    font-weight: 700;
    color: var(--foreground);
}

.region {
    font-size: 1rem;
    color: var(--muted-foreground);
    margin-bottom: 1rem;
}

.detail-box {
    width: 100%;
    background: #F8F9FA;
    border-radius: 1rem;
    padding: 1.5rem;
    display: flex;
    flex-direction: column;
    gap: 1rem;
    text-align: left;
}

.detail-item {
    display: flex;
    flex-direction: column;
    gap: 0.25rem;
}

.label {
    font-size: 0.8rem;
    color: var(--muted-foreground);
    font-weight: 600;
}

.value {
    font-size: 0.95rem;
    color: var(--foreground);
    word-break: keep-all;
    line-height: 1.4;
}

.highlight {
    color: #34A853;
    font-weight: 500;
}

.address .value {
    font-size: 0.85rem;
    color: var(--muted-foreground);
}
</style>
