import http from './http'

const pad2 = (n) => String(n).padStart(2, '0')

export const getWeeklyShort = (year, month, day) =>
    http.get(`/weekly-summary/${year}/${pad2(month)}/${pad2(day)}/short`)

export const getWeeklyAnalysis = (year, month, day) =>
    http.get(`/weekly-summary/${year}/${pad2(month)}/${pad2(day)}/analysis`)
