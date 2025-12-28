import http from "./http";

// getProfile accepts optional axios config (e.g., { skipAuthRedirect: true })
export const getProfile = (config) => http.get('/user/me', config)
export const updateProfile = (payload) => http.put('/user/update', payload)
export const changePassword = (payload) => http.put('/user/password', payload)
export const deactivate = (payload) => http.put('/user/deactivate', payload)
export const activate = (payload) => http.put('/user/activate', payload)