import axios from 'axios'
import { useAuthStore } from '../stores/auth'
import { useNotificationStore } from '../stores/notifications'

// Create axios instance with base URL
const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
})

// Request interceptor: Add requesterId to all requests
apiClient.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()

    // Add requesterId as query parameter for GET/PUT/DELETE/PATCH requests
    if (['GET', 'PUT', 'DELETE', 'PATCH'].includes(config.method.toUpperCase())) {
      if (!config.params) {
        config.params = {}
      }
      if (authStore.userId) {
        config.params.requesterId = authStore.userId
        console.log(
          `[${config.method.toUpperCase()}] ${config.url} - Added requesterId: ${authStore.userId}`,
        )
      }
    }

    // Add requesterId as query parameter for POST requests (except signup endpoints)
    if (config.method.toUpperCase() === 'POST') {
      if (!config.params) {
        config.params = {}
      }

      // Check if this is a signup endpoint (exact path, no sub-resources)
      const isSignupEndpoint =
        config.url.endsWith('/managers') ||
        config.url.endsWith('/customers') ||
        config.url.includes('/auth/login') ||
        config.url.includes('/auth/signup')

      // Add requesterId for authenticated users, except for signup endpoints
      if (authStore.userId && !isSignupEndpoint) {
        config.params.requesterId = authStore.userId
        console.log(`[POST] ${config.url} - Added requesterId: ${authStore.userId}`)
      }
    }

    return config
  },
  (error) => {
    return Promise.reject(error)
  },
)

// Response interceptor: Handle global auth errors
// Components handle their own 4xx/5xx errors with try-catch
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const authStore = useAuthStore()
    const notificationStore = useNotificationStore()

    console.error('API Error:', {
      status: error.response?.status,
      message: error.response?.data?.message,
      url: error.config?.url,
      method: error.config?.method,
      params: error.config?.params,
    })

    if (error.response?.status === 401) {
      authStore.logout()
      notificationStore.showError('Your session has expired. Please log in again.', 4000)

      // Redirect to home page after brief delay
      setTimeout(() => {
        window.location.href = '/'
      }, 1500)
    }

    return Promise.reject(error)
  },
)

export default apiClient
