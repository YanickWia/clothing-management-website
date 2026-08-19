import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import apiClient from '../api/client'

export const useAuthStore = defineStore('auth', () => {
  //defining all the "data" that we are going to store essentially
  const user = ref(null)
  const isLoading = ref(false)
  const error = ref(null)

  const storedUser = localStorage.getItem('user')
  if (storedUser) {
    user.value = JSON.parse(storedUser)
  }

  const isAuthenticated = computed(() => user.value !== null)
  const userId = computed(() => user.value?.id || null)
  const userRole = computed(() => user.value?.role || null)
  const userName = computed(() => user.value?.name || null)
  const userEmail = computed(() => user.value?.email || null)

  // Defining the functions that can be called on thsi store
  const login = async (email, password) => {
    isLoading.value = true
    error.value = null
    try {
      const response = await apiClient.post('/auth/login', {
        email,
        password,
      })

      const { id, email: returnedEmail, name, role } = response.data

      // Store user data
      user.value = {
        id,
        email: returnedEmail,
        name,
        role,
      }

      // Persist to localStorage
      localStorage.setItem('user', JSON.stringify(user.value))

      return user.value
    } catch (err) {
      error.value = err.response?.data?.message || 'Login failed'
      user.value = null
      localStorage.removeItem('user')
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const signup = async (email, password, name, role, addressData = {}) => {
    isLoading.value = true
    error.value = null
    try {
      // Different endpoints for different roles
      let endpoint = ''
      let payload = { email, password, name }

      if (role === 'CUSTOMER') {
        endpoint = '/customers'
        payload = {
          ...payload,
          street: addressData.street || '',
          city: addressData.city || '',
          postalCode: addressData.postalCode || '',
          country: addressData.country || '',
        }
      } else if (role === 'EMPLOYEE') {
        endpoint = '/employees'
      } else if (role === 'MANAGER') {
        endpoint = '/managers'
      }

      const response = await apiClient.post(endpoint, payload)

      const { id, email: returnedEmail, name: returnedName } = response.data

      console.log('Signup response data:', response.data)
      console.log('Extracted user:', { id, returnedEmail, returnedName, role })

      // Store user data
      user.value = {
        id,
        email: returnedEmail,
        name: returnedName,
        role,
      }

      // Persist to localStorage
      localStorage.setItem('user', JSON.stringify(user.value))

      console.log('User stored in auth:', user.value)

      return user.value
    } catch (err) {
      error.value = err.response?.data?.message || 'Signup failed'
      user.value = null
      localStorage.removeItem('user')
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const logout = () => {
    user.value = null
    localStorage.removeItem('user')
    error.value = null
  }

  const clearError = () => {
    error.value = null
  }

  return {
    // State
    user,
    isLoading,
    error,

    // Computed
    isAuthenticated,
    userId,
    userRole,
    userName,
    userEmail,

    // Actions
    login,
    signup,
    logout,
    clearError,
  }
})
