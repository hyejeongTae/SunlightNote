import http from './http'

export const createMonthlySummary = () => http.post('/monthly-summaries')
export const getMonthlySummary = (targetDate) => http.get(`/monthly-summaries/${targetDate}`)

