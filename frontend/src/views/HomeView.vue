<template>
  <div class="page-container">
    <!-- Show login/signup when not authenticated -->
    <div v-if="showLoginPage" class="auth-card">
      <h1>StoreStore</h1>

      <div class="tab-buttons">
        <button
          class="tab-button"
          v-bind:class="{ active: currentTab === TAB_LOGIN }"
          v-on:click="switchToLoginTab()"
        >
          Login
        </button>
        <button
          class="tab-button"
          v-bind:class="{ active: currentTab === TAB_SIGNUP }"
          v-on:click="switchToSignupTab()"
        >
          Sign Up
        </button>
      </div>

      <!-- Login form -->
      <form v-if="currentTab === TAB_LOGIN" v-on:submit.prevent="submitLogin()">
        <div class="form-field">
          <label for="email-login">Email</label>
          <input id="email-login" type="email" v-model="loginEmail" required />
        </div>

        <div class="form-field">
          <label for="password-login">Password</label>
          <input id="password-login" type="password" v-model="loginPassword" required />
        </div>

        <button type="submit" v-bind:disabled="isLoading">
          {{ isLoading ? 'Logging in...' : 'Login' }}
        </button>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
      </form>

      <!-- Signup form -->
      <form v-if="currentTab === TAB_SIGNUP" v-on:submit.prevent="submitSignup()">
        <div v-if="!managerExists" class="form-field">
          <label for="role">Role</label>
          <select id="role" v-model="signupRole" required :disabled="isCheckingManager">
            <option value="">-- Select role --</option>
            <option value="CUSTOMER">Customer</option>
            <option value="MANAGER">Manager</option>
          </select>
        </div>

        <div class="form-field">
          <label for="name">Name</label>
          <input id="name" type="text" v-model="signupName" required />
        </div>

        <div class="form-field">
          <label for="email-signup">Email</label>
          <input id="email-signup" type="email" v-model="signupEmail" required />
        </div>

        <div class="form-field">
          <label for="password-signup">Password</label>
          <input id="password-signup" type="password" v-model="signupPassword" required />
        </div>

        <!-- Address fields - only show for customer role -->
        <div v-if="resolvedSignupRole === 'CUSTOMER'">
          <div class="form-field">
            <label for="street">Street</label>
            <input id="street" type="text" v-model="signupStreet" />
          </div>

          <div class="form-field">
            <label for="city">City</label>
            <input id="city" type="text" v-model="signupCity" />
          </div>

          <div class="form-field">
            <label for="postal-code">Postal Code</label>
            <input id="postal-code" type="text" v-model="signupPostalCode" />
          </div>

          <div class="form-field">
            <label for="country">Country</label>
            <input id="country" type="text" v-model="signupCountry" />
          </div>
        </div>

        <button type="submit" v-bind:disabled="isLoading || (!managerExists && signupRole === '')">
          {{ isLoading ? 'Creating account...' : 'Create Account' }}
        </button>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
      </form>
    </div>

    <!-- Show user info when authenticated -->
    <div v-if="showUserPage" class="user-card">
      <h1>Welcome, {{ userName }}</h1>

      <div class="user-info">
        <p>Email: {{ userEmail }}</p>
        <p>Role: {{ userRole }}</p>
        <p>ID: {{ userId }}</p>
      </div>

      <div>
        <RouterLink v-if="userRole === 'CUSTOMER'" to="/customer/dashboard">
          Go to Customer Dashboard
        </RouterLink>

        <RouterLink v-if="userRole === 'EMPLOYEE'" to="/employee/dashboard">
          Go to Employee Dashboard
        </RouterLink>

        <RouterLink v-if="userRole === 'MANAGER'" to="/manager/dashboard">
          Go to Manager Dashboard
        </RouterLink>
      </div>

      <button class="logout-button" v-on:click="submitLogout()">Logout</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import apiClient from '../api/client'
import './HomeView.css'

const authStore = useAuthStore()
const router = useRouter()

// Constants
const TAB_LOGIN = 'LOGIN'
const TAB_SIGNUP = 'SIGNUP'

// Tab state
const currentTab = ref(TAB_LOGIN)

// Login form state
const loginEmail = ref('')
const loginPassword = ref('')

// Signup form state
const signupRole = ref('')
const signupName = ref('')
const signupEmail = ref('')
const signupPassword = ref('')
const signupStreet = ref('')
const signupCity = ref('')
const signupPostalCode = ref('')
const signupCountry = ref('')

const managerExists = ref(false)
const isCheckingManager = ref(false)

// UI state
const isLoading = ref(false)
const errorMessage = ref('')

// Computed properties
const showLoginPage = computed(() => {
  return authStore.isAuthenticated === false
})

const showUserPage = computed(() => {
  return authStore.isAuthenticated === true
})

const userId = computed(() => {
  return authStore.userId
})

const userName = computed(() => {
  return authStore.userName
})

const userEmail = computed(() => {
  return authStore.userEmail
})

const userRole = computed(() => {
  return authStore.userRole
})

const resolvedSignupRole = computed(() => (managerExists.value ? 'CUSTOMER' : signupRole.value))

// Methods
function switchToLoginTab() {
  currentTab.value = TAB_LOGIN
  clearErrorMessage()
}

function switchToSignupTab() {
  currentTab.value = TAB_SIGNUP
  clearErrorMessage()
  fetchManagerAvailability()
}

const fetchManagerAvailability = async () => {
  isCheckingManager.value = true
  try {
    const response = await apiClient.get('/managers/exists')
    managerExists.value = Boolean(response.data)
    if (managerExists.value) {
      signupRole.value = 'CUSTOMER'
    }
  } catch (error) {
    managerExists.value = false
    console.error('Failed to check manager availability:', error)
  } finally {
    isCheckingManager.value = false
  }
}

onMounted(() => {
  fetchManagerAvailability()
})

async function submitLogin() {
  isLoading.value = true
  errorMessage.value = ''

  try {
    await authStore.login(loginEmail.value, loginPassword.value)
    loginEmail.value = ''
    loginPassword.value = ''
    // Redirect based on role
    if (authStore.userRole === 'CUSTOMER') {
      router.push('/customer/dashboard')
    } else if (authStore.userRole === 'MANAGER') {
      router.push('/manager/dashboard')
    } else if (authStore.userRole === 'EMPLOYEE') {
      router.push('/employee/dashboard')
    }
  } catch (error) {
    errorMessage.value = authStore.error || 'Login failed'
    console.error('Login error:', error)
  } finally {
    isLoading.value = false
  }
}

async function submitSignup() {
  isLoading.value = true
  errorMessage.value = ''

  try {
    const addressData = {
      street: signupStreet.value,
      city: signupCity.value,
      postalCode: signupPostalCode.value,
      country: signupCountry.value,
    }

    const role = resolvedSignupRole.value

    await authStore.signup(
      signupEmail.value,
      signupPassword.value,
      signupName.value,
      role,
      addressData,
    )

    // Clear form
    signupRole.value = managerExists.value ? 'CUSTOMER' : ''
    signupName.value = ''
    signupEmail.value = ''
    signupPassword.value = ''
    signupStreet.value = ''
    signupCity.value = ''
    signupPostalCode.value = ''
    signupCountry.value = ''

    // Redirect based on role
    if (role === 'CUSTOMER') {
      router.push('/customer/dashboard')
    } else if (role === 'MANAGER') {
      router.push('/manager/dashboard')
    } else if (role === 'EMPLOYEE') {
      router.push('/employee/dashboard')
    }
  } catch (error) {
    errorMessage.value = authStore.error || 'Signup failed'
    console.error('Signup error:', error)
  } finally {
    isLoading.value = false
  }
}

function submitLogout() {
  authStore.logout()
}

function clearErrorMessage() {
  errorMessage.value = ''
}
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.auth-card,
.user-card {
  width: min(420px, 92vw);
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border: 1px solid rgba(17, 24, 39, 0.06);
  border-radius: 28px;
  padding: 2rem;
  box-shadow:
    0 20px 50px rgba(15, 23, 42, 0.08),
    0 2px 10px rgba(15, 23, 42, 0.03);
}

h1 {
  margin: 0 0 1.5rem;
  font-size: 2rem;
  font-weight: 700;
  text-align: center;
  letter-spacing: -0.04em;
  color: #111827;
}

.tab-buttons {
  display: flex;
  background: #f3f4f6;
  border-radius: 999px;
  padding: 0.25rem;
  margin-bottom: 1.5rem;
}

.tab-button {
  flex: 1;
  border: none;
  background: transparent;
  padding: 0.62rem 0;
  border-radius: 999px;
  font-size: 0.92rem;
  font-weight: 600;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-button.active {
  background: #ffffff;
  color: #111827;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.08);
}

form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.42rem;
}

.form-field label {
  font-size: 0.86rem;
  font-weight: 600;
  color: #4b5563;
}

.form-field input,
.form-field select {
  width: 100%;
  border: 1px solid #d1d5db;
  border-radius: 16px;
  padding: 0.82rem 0.95rem;
  font-size: 0.96rem;
  color: #111827;
  outline: none;
  background: #ffffff;
  transition:
    border-color 0.18s ease,
    box-shadow 0.18s ease,
    background-color 0.18s ease;
}

.form-field input:focus,
.form-field select:focus {
  border-color: #9ca3af;
  box-shadow: 0 0 0 4px rgba(17, 24, 39, 0.05);
  background: #ffffff;
}

.role-hint {
  margin: -0.2rem 0 0.1rem;
  font-size: 0.8rem;
  line-height: 1.45;
  color: #6b7280;
}

button[type='submit'] {
  margin-top: 0.35rem;
  height: 46px;
  border-radius: 999px;
  border: none;
  background: #0f172a;
  color: #ffffff;
  font-size: 0.94rem;
  font-weight: 600;
  cursor: pointer;
  transition:
    transform 0.18s ease,
    background 0.18s ease,
    opacity 0.18s ease,
    box-shadow 0.18s ease;
}

button[type='submit']:hover:not(:disabled) {
  background: #111827;
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.16);
}

button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.error-message {
  border-radius: 14px;
  padding: 0.78rem 0.9rem;
  background: #fff5f5;
  border: 1px solid #f3d0d0;
  color: #b91c1c;
  font-size: 0.9rem;
}

.user-card {
  text-align: center;
}

.user-info {
  margin: 1rem 0 1.25rem;
  color: #4b5563;
  font-size: 0.95rem;
  line-height: 1.6;
}

.logout-button {
  margin-top: 1rem;
  height: 44px;
  padding: 0 1.2rem;
  border-radius: 999px;
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #111827;
  font-size: 0.92rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.18s ease;
}

.logout-button:hover {
  background: #f9fafb;
  transform: translateY(-1px);
}

@media (max-width: 640px) {
  .page-container {
    padding: 1rem;
  }

  .auth-card,
  .user-card {
    padding: 1.35rem;
    border-radius: 22px;
  }

  h1 {
    font-size: 1.75rem;
  }
}
</style>
