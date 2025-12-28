import http from './http'

export const getUserCharacters = () => http.get('/user-characters')
export const getUserCharacter = (characterId) => http.get(`/user-characters/${characterId}`)
export const getMainCharacter = () => http.get('/user-characters/main')
export const setMainCharacter = (characterId) => http.post('/user-characters/main', null, { params: { characterId } })