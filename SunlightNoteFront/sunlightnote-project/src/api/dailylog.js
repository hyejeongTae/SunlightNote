import http from './http'

export const getDailyLog = (date) => http.get('/daily-logs', { params: { date } })
export const createDailyLog = (payload) => http.post('/daily-logs', payload)
export const updateDailyLog = (dailyLogId, payload) => http.put(`/daily-logs/${dailyLogId}`, payload)
export const deleteDailyLog = (dailyLogId) => http.delete(`/daily-logs/${dailyLogId}`)