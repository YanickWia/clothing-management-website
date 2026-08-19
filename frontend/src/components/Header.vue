<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()

const userName = computed(() => authStore.userName)
const userRole = computed(() => authStore.userRole)
const cartItemCount = computed(() => cartStore.itemCount)
const isAuthenticated = computed(() => authStore.isAuthenticated)
const isCustomer = computed(() => authStore.userRole === 'CUSTOMER')
const isManager = computed(() => authStore.userRole === 'MANAGER')
const isEmployee = computed(() => authStore.userRole === 'EMPLOYEE')

// Fetch cart when component mounts (only for customers)
onMounted(async () => {
  if (isCustomer.value) {
    try {
      await cartStore.fetchCart()
    } catch (error) {
      console.warn('Could not fetch cart on mount:', error)
      // Don't block UI if cart fetch fails
    }
  }
})

function logout() {
  authStore.logout()
  router.push({ name: 'home' })
}

function goToCart() {
  router.push({ name: 'cart' })
}

function goToOrders() {
  router.push({ name: 'customer-orders' })
}

function goToProducts() {
  router.push({ name: 'customer-dashboard' })
}

function goToAccount() {
  router.push({ name: 'my-account' })
}

function goDashboard() {
  if (isManager.value) {
    router.push({ name: 'manager-dashboard' })
  } else if (isEmployee.value) {
    router.push({ name: 'employee-dashboard' })
  } else if (isCustomer.value) {
    router.push({ name: 'customer-dashboard' })
  }
}
</script>

<template>
  <header class="header">
    <div class="header-left">
      <h1 class="brand">StoreStore</h1>
    </div>

    <div class="header-center">
      <!-- Navigation for authenticated employees and managers -->
      <nav v-if="isAuthenticated && (isManager || isEmployee)" class="nav-menu">
        <button @click="goDashboard" class="nav-link">Dashboard</button>
      </nav>
    </div>

    <div class="header-right">
      <!-- Cart Icon (only for customers) -->
      <div v-if="isCustomer" class="customer-nav">
        <button class="nav-link" @click="goToProducts">Product Catalogue</button>
        <button class="cart-button" @click="goToCart">Cart ({{ cartItemCount }})</button>
        <button class="nav-link" @click="goToOrders">My Orders</button>
        <button class="nav-link" @click="goToAccount">Manage Profile</button>
      </div>

      <!-- User Menu -->
      <div class="user-menu">
        <span class="user-name">{{ userName }}</span>
        <button class="logout-button" @click="logout">Logout</button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.header {
  background: #ffffff;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e5e7eb;
  gap: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.header-left,
.header-center,
.header-right,
.nav-menu,
.customer-nav,
.user-menu {
  display: flex;
  align-items: center;
}

.brand {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 700;
  letter-spacing: 0.02em;
  color: #1f2937;
  white-space: nowrap;
  line-height: 1;
}

.header-center {
  flex: 1;
  justify-content: center;
}

.nav-menu {
  gap: 1rem;
}

.header-right {
  gap: 1.25rem;
}

.customer-nav {
  gap: 1rem;
}

.nav-link,
.cart-button,
.logout-button {
  appearance: none;
  -webkit-appearance: none;
  border: 1px solid #d1d5db;
  height: 36px;
  padding: 0 1rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 0.95rem;
  font-weight: 500;
  line-height: 1;
  border-radius: 6px;
  cursor: pointer;
  box-sizing: border-box;
  margin: 0;
}

.nav-link {
  background: transparent;
  color: #374151;
  transition: all 0.2s ease;
}

.nav-link:hover {
  background: #f3f4f6;
  border-color: #9ca3af;
}

.cart-button {
  padding: 0 1.1rem;
  border: none;
  background: #2563eb;
  color: #ffffff;
  transition: background 0.2s ease;
}

.cart-button:hover {
  background: #1d4ed8;
}

.user-menu {
  gap: 0.85rem;
  padding-left: 1.25rem;
  border-left: 1px solid #e5e7eb;
  height: 36px;
}

.user-name {
  display: inline-flex;
  align-items: center;
  height: 36px;
  margin: 0;
  padding: 0;
  font-size: 0.95rem;
  font-weight: 500;
  color: #374151;
  line-height: 1;
  white-space: nowrap;
}

.logout-button {
  background: #f3f4f6;
  color: #374151;
  transition: all 0.2s ease;
}

.logout-button:hover {
  background: #e5e7eb;
  border-color: #9ca3af;
}
</style>
