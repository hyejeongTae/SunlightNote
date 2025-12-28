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
  <div class="recommend-card cafe-card">
    <div class="icon-wrapper">
        ☕
    </div>
    <KakaoMiniMap :lat="data.cafeLat" :lng="data.cafeLng" />
    <div class="info-wrapper">
        <span class="category-badge">카페 추천</span>
        <h3 class="title">{{ data.cafeName }}</h3>
        <p class="region">{{ data.cafeRegion }}</p>
        
        <div class="detail-box">
            <div class="detail-item">
                <span class="label">대표 메뉴</span>
                <span class="value">{{ data.signatureMenu }}</span>
            </div>
            <div class="detail-item">
                <span class="label">특징</span>
                <span class="value highlight">{{ data.cafeHighlight }}</span>
            </div>
            <div class="detail-item address">
                <span class="label">주소</span>
                <span class="value">{{ data.cafeAddress }}</span>
            </div>
        </div>

        <button v-if="data.cafeUrl" @click="openMap(data.cafeUrl)" class="map-btn">
            지도 보기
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
    background: #E8F4FD;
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
    background: #E8F4FD;
    color: #4A90E2;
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
    color: #4A90E2;
    font-weight: 500;
}

.address .value {
    font-size: 0.85rem;
    color: var(--muted-foreground);
}

.map-btn {
    margin-top: 1rem;
    padding: 0.75rem 2rem;
    background: #4A90E2;
    color: white;
    border: none;
    border-radius: 1rem;
    font-weight: 600;
    cursor: pointer;
    transition: transform 0.2s;
    width: 100%;
}

.map-btn:hover {
    transform: translateY(-2px);
}
</style>
