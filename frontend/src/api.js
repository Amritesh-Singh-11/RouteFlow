import axios from 'axios'
export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://127.0.0.1:8080/api' })
api.interceptors.request.use((config) => { const token = localStorage.getItem('routeflow_token'); if (token) config.headers.Authorization = `Bearer ${token}`; return config })
api.interceptors.response.use((response) => response, (error) => {
	if (error.response?.status === 401) {
		localStorage.removeItem('routeflow_token')
		localStorage.removeItem('routeflow_role')
		if (window.location.pathname !== '/login' && window.location.pathname !== '/register') window.location.assign('/login')
	}
	return Promise.reject(error)
})
