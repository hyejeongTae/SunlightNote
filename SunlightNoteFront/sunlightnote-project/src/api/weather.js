import http from './http'

export const getCurrentWeather = (lat, lon) => http.get('/weather/current', { params: { lat, lon } })
