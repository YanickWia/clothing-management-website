import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useNotificationStore = defineStore('notifications', () => {
  const notifications = ref([])

  const addNotification = (message, type = 'info', duration = 3000) => {
    const id = Date.now()
    const notification = {
      id,
      message,
      type, // 'success', 'error', 'info', 'warning'
    }

    notifications.value.push(notification)

    // Auto-remove after duration
    if (duration > 0) {
      setTimeout(() => {
        notifications.value = notifications.value.filter((n) => n.id !== id)
      }, duration)
    }

    return id
  }

  const showSuccess = (message, duration = 3000) => {
    return addNotification(message, 'success', duration)
  }

  const showError = (message, duration = 4000) => {
    return addNotification(message, 'error', duration)
  }

  const showWarning = (message, duration = 3500) => {
    return addNotification(message, 'warning', duration)
  }

  const showInfo = (message, duration = 3000) => {
    return addNotification(message, 'info', duration)
  }

  const removeNotification = (id) => {
    notifications.value = notifications.value.filter((n) => n.id !== id)
  }

  const clearAll = () => {
    notifications.value = []
  }

  return {
    notifications,
    addNotification,
    showSuccess,
    showError,
    showWarning,
    showInfo,
    removeNotification,
    clearAll,
  }
})
