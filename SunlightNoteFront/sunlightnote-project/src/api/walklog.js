import http from './http'

// date: 'YYYY-MM-DD' (서버에서 userId는 SecurityUtil로 추출)
export const startWalk = ({ date }) =>
    http.post('/walk-logs/start', { date })

export const endWalk = (walkLogId) =>
    http.put(`/walk-logs/${walkLogId}/end`)

export const getWalkLog = (walkLogId) =>
    http.get(`/walk-logs/${walkLogId}`)

export const getWalkLogsByDailyLogId = (dailyLogId) =>
    http.get(`/daily-logs/${dailyLogId}/walk-logs`)

export const getWalkSummary = (dailyLogId) =>
    http.get(`/daily-logs/${dailyLogId}/walk-summary`)

export const deleteWalkLog = (walkLogId) =>
    http.delete(`/walk-logs/${walkLogId}`)
