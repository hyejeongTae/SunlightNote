import http from "./http";

export const login = (payload) => http.post("/user/login", payload);
export const signup = (payload) => http.post("/user/signup", payload);