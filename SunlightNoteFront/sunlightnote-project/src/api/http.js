import axios from 'axios'
import router from '@/router'
import { useAppStore } from '@/stores/app'

const http = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
    timeout: 15000,
    withCredentials: true,
})

// 요청 인터셉터
http.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('accessToken')
        console.log('[http] url=', config.url, 'token?', !!token)

        if (token) {
            config.headers = config.headers ?? {}
            config.headers['Authorization'] = `Bearer ${token}`
            console.log('[http] set Authorization')
        }
        return config
    },
    (error) => Promise.reject(error)
)


// 응답 인터셉터
http.interceptors.response.use(
    (res) => res,
    (error) => {
        const status = error?.response?.status
        // Allow callers to suppress automatic redirect on auth failure by
        // setting `skipAuthRedirect` on the request config (used for
        // silent /me checks after OAuth cookie redirects).
        if ((status === 401 || status === 403) && !error.config?.skipAuthRedirect) {
            // 토큰이 거절된 상황 → 인증상태 정리 + 로그인 페이지로 이동
            const store = useAppStore()
            store.clearAuth()
            router.replace({ name: 'login' })
        }
        return Promise.reject(error)
    }
)

export default http

