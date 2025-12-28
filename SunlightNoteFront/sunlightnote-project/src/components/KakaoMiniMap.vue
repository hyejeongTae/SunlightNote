<script setup>
import { onMounted, ref, watch } from 'vue'

const props = defineProps({
  lat: { type: [Number, String], required: true },
  lng: { type: [Number, String], required: true },
  level: { type: Number, default: 4 } // 줌 레벨
})

const mapEl = ref(null)
let map = null
let marker = null

const initMap = async () => {
  const lat = Number(props.lat)
  const lng = Number(props.lng)
  if (!Number.isFinite(lat) || !Number.isFinite(lng)) return

  // SDK 로드
  if (!window.kakao?.maps) return
  window.kakao.maps.load(() => {
    const center = new window.kakao.maps.LatLng(lat, lng)
    map = new window.kakao.maps.Map(mapEl.value, {
      center,
      level: props.level
    })
    marker = new window.kakao.maps.Marker({ position: center })
    marker.setMap(map)
  })
}

const updateCenter = () => {
  if (!map || !window.kakao?.maps) return
  const center = new window.kakao.maps.LatLng(Number(props.lat), Number(props.lng))
  map.setCenter(center)
  if (marker) marker.setPosition(center)
}

onMounted(initMap)

watch(() => [props.lat, props.lng], () => {
  // 이미 지도 있으면 중심만 갱신
  updateCenter()
})
</script>

<template>
  <div class="mini-map" ref="mapEl"></div>
</template>

<style scoped>
.mini-map {
  width: 100%;
  height: 160px;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 6px 14px rgba(0,0,0,0.06);
}
</style>
