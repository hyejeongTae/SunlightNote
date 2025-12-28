import http from './http'

export const getTodayRecommendation = ({ lat = null, lng = null } = {}) => http.get('/recommend/today', { params: { lat, lng } })
export const getAllTodayRecommendations = ({ lat = null, lng = null } = {}) => http.get('/recommend/today/all', { params: { lat, lng } })
export const getRecommendationsByDate = (date) => http.get('/recommend/date', { params: { date } })
export const getRecommendationByDailyLogId = (dailyLogId, { lat = null, lng = null } = {}) =>
    http.get(`/recommend/daily-logs/${dailyLogId}`, { params: { lat, lng } })
