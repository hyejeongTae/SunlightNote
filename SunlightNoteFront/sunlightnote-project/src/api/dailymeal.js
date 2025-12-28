import http from './http'

export const createDailyMeal = (payload) => http.post('/daily-meals', payload)
export const getDailyMeal = (id) => http.get(`/daily-meals/${id}`)
export const getDailyMealsByDailyLogId = (dailyLogId) => http.get('/daily-meals', { params: { dailyLogId } })
export const updateDailyMeal = (id, payload) => http.put(`/daily-meals/${id}`, payload)
export const deleteDailyMeal = (id) => http.delete(`/daily-meals/${id}`)
export const addFoodToMeal = (dailyMealId, payload) => http.post(`/daily-meals/${dailyMealId}/foods`, payload)
export const updateFood = (foodId, payload) => http.put(`/daily-meals/foods/${foodId}`, payload)
export const deleteFood = (foodId) => http.delete(`/daily-meals/foods/${foodId}`)

export const uploadDailyMealImage = (id, file) => {
    const formData = new FormData()
    formData.append('file', file)

    return http.post(`/daily-meals/${id}/image`, formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

export const deleteDailyMealImage = (id) => http.delete(`/daily-meals/${id}/image`)