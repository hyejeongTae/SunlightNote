import http from './http'

export const getMyEgg = () => http.get('/egg')
export const checkEgg = () => http.post('/egg')
export const giveEggBySurvey = ({ mealCount, sleepCount, walkCount, waterCount }) =>
    http.post('/egg/survey', {
        mealCount,
        sleepCount,
        walkCount,
        waterCount
    })