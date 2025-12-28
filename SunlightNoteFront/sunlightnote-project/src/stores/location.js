import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useLocationStore = defineStore('location', () => {
    const lat = ref(null)
    const lng = ref(null)

    const fetchLocation = () => {
        return new Promise((resolve, reject) => {
            navigator.geolocation.getCurrentPosition(
                (pos) => {
                    lat.value = pos.coords.latitude
                    lng.value = pos.coords.longitude
                    resolve()
                },
                reject
            )
        })
    }

    return { lat, lng, fetchLocation }
})