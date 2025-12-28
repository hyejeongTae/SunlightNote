import http from './http'

export const getMeals = () => http.get('/meals')
export const getMeal = (id) => http.get(`/meals/${id}`)
export const createMeal = (payload) => http.post('/meals', payload)
export const updateMeal = (id, payload) => http.put(`/meals/${id}`, payload)
export const deleteMeal = (id) => http.delete(`/meals/${id}`)
