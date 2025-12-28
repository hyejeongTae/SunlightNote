import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useLoadingStore = defineStore('loading', () => {
    const isLoading = ref(false)
    let counter = 0

    const start = () => {
        counter += 1
        isLoading.value = true
    }

    const stop = () => {
        counter = Math.max(0, counter - 1)
        if (counter === 0) isLoading.value = false
    }

    const reset = () => {
        counter = 0
        isLoading.value = false
    }

    return { isLoading, start, stop, reset }
})
