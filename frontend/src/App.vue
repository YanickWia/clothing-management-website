<script setup>
import { RouterView } from 'vue-router'
import { useNotificationStore } from './stores/notifications'
import './styles/notifications.css'

const notificationStore = useNotificationStore()
</script>

<template>
  <div>
    <!-- Toast Notifications -->
    <div class="notifications-container">
      <div
        v-for="notif in notificationStore.notifications"
        :key="notif.id"
        :class="['toast', `toast-${notif.type}`]"
      >
        {{ notif.message }}
      </div>
    </div>

    <!-- Main App -->
    <RouterView />
  </div>
</template>
