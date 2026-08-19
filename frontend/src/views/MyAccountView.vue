<template>
  <div>
    <Header />

    <main :class="['account-container', { 'staff-account': isStaffRole }]">
      <h2>My Account</h2>

      <!-- Loading state -->
      <div v-if="isLoading" class="loading">Loading your account...</div>

      <!-- Error state -->
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>

      <div v-if="!isLoading && account">
        <!-- ===================== -->
        <!-- PROFILE SECTION       -->
        <!-- ===================== -->
        <section class="account-section">
          <div class="section-header">
            <h3>Profile</h3>
            <button @click="toggleEditProfile" class="btn-edit">
              {{ showEditProfile ? 'Cancel' : 'Edit' }}
            </button>
          </div>

          <!-- View mode -->
          <div v-if="!showEditProfile" class="info-grid">
            <div class="info-row">
              <span class="info-label">Name</span>
              <span class="info-value">{{ account.name }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">Email</span>
              <span class="info-value">{{ account.email }}</span>
            </div>
            <div v-if="isCustomer" class="info-row">
              <span class="info-label">Loyalty Points</span>
              <span class="info-value loyalty-points">
                {{
                  account.loyaltyPoints !== null
                    ? account.loyaltyPoints + ' pts'
                    : 'No loyalty account'
                }}
              </span>
            </div>
          </div>

          <!-- Edit mode -->
          <form v-if="showEditProfile" @submit.prevent="submitProfileUpdate" class="edit-form">
            <div class="form-field">
              <label for="edit-name">Name</label>
              <input id="edit-name" type="text" v-model="profileForm.name" required />
            </div>
            <div class="form-field">
              <label for="edit-email">Email</label>
              <input id="edit-email" type="email" v-model="profileForm.email" required />
            </div>
            <div class="form-field">
              <label for="edit-password">
                {{ isStaffRole ? 'Password' : 'New Password' }}
                <span v-if="!isStaffRole" class="optional">(leave blank to keep current)</span>
              </label>
              <input
                id="edit-password"
                type="password"
                v-model="profileForm.password"
                :required="isStaffRole"
              />
            </div>
            <div v-if="profileError" class="error-message">{{ profileError }}</div>
            <div class="form-actions">
              <button type="submit" :disabled="isSubmittingProfile">
                {{ isSubmittingProfile ? 'Saving...' : 'Save Changes' }}
              </button>
            </div>
          </form>
        </section>

        <section v-if="isCustomer" class="account-section">
          <div class="section-header">
            <h3>Loyalty Program</h3>
          </div>
          <div class="info-grid">
            <div class="info-row">
              <span class="info-label">Status</span>
              <span class="info-value">
                {{ account.loyaltyPoints !== null ? 'Active' : 'Not enrolled' }}
              </span>
            </div>
            <div v-if="account.loyaltyPoints !== null" class="info-row">
              <span class="info-label">Points</span>
              <span class="info-value loyalty-points">{{ account.loyaltyPoints }} pts</span>
            </div>
          </div>
          <div class="form-actions">
            <button
              v-if="account.loyaltyPoints === null"
              type="button"
              :disabled="isUpdatingLoyalty"
              @click="createLoyaltyAccount"
            >
              {{ isUpdatingLoyalty ? 'Signing up...' : 'Sign up for loyalty' }}
            </button>
            <button
              v-else
              type="button"
              class="btn-delete"
              :disabled="isUpdatingLoyalty"
              @click="deleteLoyaltyAccount"
            >
              {{ isUpdatingLoyalty ? 'Removing...' : 'Remove loyalty account' }}
            </button>
          </div>
        </section>

        <!-- ===================== -->
        <!-- ADDRESS SECTION       -->
        <!-- ===================== -->
        <section v-if="isCustomer" class="account-section">
          <div class="section-header">
            <h3>Address</h3>
            <button @click="toggleEditAddress" class="btn-edit">
              {{ showEditAddress ? 'Cancel' : 'Edit' }}
            </button>
          </div>

          <!-- View mode -->
          <div v-if="!showEditAddress" class="info-grid">
            <div v-if="account.address">
              <div class="info-row">
                <span class="info-label">Street</span>
                <span class="info-value">{{ account.address.street }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">City</span>
                <span class="info-value">{{ account.address.city }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Postal Code</span>
                <span class="info-value">{{ account.address.postalCode }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Country</span>
                <span class="info-value">{{ account.address.country }}</span>
              </div>
            </div>
            <div v-else class="no-data">No address on file.</div>
          </div>

          <!-- Edit mode -->
          <form v-if="showEditAddress" @submit.prevent="submitAddressUpdate" class="edit-form">
            <div class="form-field">
              <label for="edit-street">Street</label>
              <input id="edit-street" type="text" v-model="addressForm.street" required />
            </div>
            <div class="form-field">
              <label for="edit-city">City</label>
              <input id="edit-city" type="text" v-model="addressForm.city" required />
            </div>
            <div class="form-field">
              <label for="edit-postal">Postal Code</label>
              <input id="edit-postal" type="text" v-model="addressForm.postalCode" required />
            </div>
            <div class="form-field">
              <label for="edit-country">Country</label>
              <input id="edit-country" type="text" v-model="addressForm.country" required />
            </div>
            <div v-if="addressError" class="error-message">{{ addressError }}</div>
            <div class="form-actions">
              <button type="submit" :disabled="isSubmittingAddress">
                {{ isSubmittingAddress ? 'Saving...' : 'Save Address' }}
              </button>
            </div>
          </form>
        </section>

        <!-- ===================== -->
        <!-- DANGER ZONE           -->
        <!-- ===================== -->
        <section v-if="isCustomer" class="account-section danger-zone">
          <div class="section-header">
            <h3>Danger Zone</h3>
          </div>
          <p>Deleting your account is permanent and cannot be undone.</p>
          <button @click="deleteAccount" class="btn-delete">Delete My Account</button>
        </section>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import Header from '../components/Header.vue'
import apiClient from '../api/client'
import { useAuthStore } from '../stores/auth'
import { useNotificationStore } from '../stores/notifications'

const router = useRouter()
const authStore = useAuthStore()
const notificationStore = useNotificationStore()

// ---- Account data ----
const account = ref(null)
const isLoading = ref(true)
const errorMessage = ref('')

// ---- Profile edit ----
const showEditProfile = ref(false)
const isSubmittingProfile = ref(false)
const profileError = ref('')
const profileForm = ref({ name: '', email: '', password: '' })

// ---- Address edit ----
const showEditAddress = ref(false)
const isSubmittingAddress = ref(false)
const addressError = ref('')
const addressForm = ref({ street: '', city: '', postalCode: '', country: '' })
const isUpdatingLoyalty = ref(false)

const isCustomer = computed(() => authStore.userRole === 'CUSTOMER')
const isStaffRole = computed(() => ['EMPLOYEE', 'MANAGER'].includes(authStore.userRole))

const accountEndpoint = computed(() => {
  if (authStore.userRole === 'CUSTOMER') return 'customers'
  if (authStore.userRole === 'EMPLOYEE') return 'employees'
  if (authStore.userRole === 'MANAGER') return 'managers'
  return ''
})

// ---- Lifecycle ----
onMounted(async () => {
  await fetchAccount()
})

// ---- Fetch customer profile ----
const fetchAccount = async () => {
  isLoading.value = true
  errorMessage.value = ''
  try {
    if (!accountEndpoint.value) {
      throw new Error('Unsupported account role')
    }
    const response = await apiClient.get(`/${accountEndpoint.value}/${authStore.userId}`)
    account.value = response.data
    // Pre-fill forms with current data
    profileForm.value = {
      name: account.value.name,
      email: account.value.email,
      password: '',
    }
    if (isCustomer.value && account.value.address) {
      addressForm.value = {
        street: account.value.address.street,
        city: account.value.address.city,
        postalCode: account.value.address.postalCode,
        country: account.value.address.country,
      }
    }
  } catch (error) {
    errorMessage.value = 'Failed to load account information.'
    console.error('Error fetching account:', error)
  } finally {
    isLoading.value = false
  }
}

// ---- Profile edit ----
const toggleEditProfile = () => {
  showEditProfile.value = !showEditProfile.value
  profileError.value = ''
  // Reset form to current data if cancelling
  if (!showEditProfile.value) {
    profileForm.value = { name: account.value.name, email: account.value.email, password: '' }
  }
}

const submitProfileUpdate = async () => {
  isSubmittingProfile.value = true
  profileError.value = ''
  try {
    if (isStaffRole.value && !profileForm.value.password) {
      profileError.value = 'Password is required for staff accounts.'
      return
    }
    const payload = {
      name: profileForm.value.name,
      email: profileForm.value.email,
    }
    // Only include password if the user actually typed something
    if (profileForm.value.password) {
      payload.password = profileForm.value.password
    }
    await apiClient.put(`/${accountEndpoint.value}/${authStore.userId}`, payload)
    notificationStore.showSuccess('Profile updated successfully!')
    showEditProfile.value = false
    authStore.user.name = profileForm.value.name
    authStore.user.email = profileForm.value.email
    localStorage.setItem('user', JSON.stringify(authStore.user))
    await fetchAccount()
  } catch (error) {
    profileError.value = error.response?.data?.message || 'Failed to update profile.'
    console.error('Error updating profile:', error)
  } finally {
    isSubmittingProfile.value = false
  }
}

// ---- Address edit ----
const toggleEditAddress = () => {
  showEditAddress.value = !showEditAddress.value
  addressError.value = ''
  if (!showEditAddress.value && account.value.address) {
    addressForm.value = {
      street: account.value.address.street,
      city: account.value.address.city,
      postalCode: account.value.address.postalCode,
      country: account.value.address.country,
    }
  }
}

const submitAddressUpdate = async () => {
  isSubmittingAddress.value = true
  addressError.value = ''
  try {
    await apiClient.put(`/customers/${authStore.userId}/address`, addressForm.value)
    notificationStore.showSuccess('Address updated successfully!')
    showEditAddress.value = false
    await fetchAccount()
  } catch (error) {
    addressError.value = error.response?.data?.message || 'Failed to update address.'
    console.error('Error updating address:', error)
  } finally {
    isSubmittingAddress.value = false
  }
}

// ---- Delete account ----
const deleteAccount = async () => {
  if (!confirm('Are you sure you want to delete your account? This cannot be undone.')) return
  try {
    await apiClient.delete(`/customers/${authStore.userId}`)
    authStore.logout()
    router.push({ name: 'home' })
  } catch (error) {
    notificationStore.showError('Failed to delete account.')
    console.error('Error deleting account:', error)
  }
}

const createLoyaltyAccount = async () => {
  isUpdatingLoyalty.value = true
  try {
    await apiClient.post(`/customers/${authStore.userId}/loyaltyAccount`)
    notificationStore.showSuccess('Loyalty account created!')
    await fetchAccount()
  } catch (error) {
    notificationStore.showError(
      error.response?.data?.message || 'Failed to create loyalty account.',
    )
    console.error('Error creating loyalty account:', error)
  } finally {
    isUpdatingLoyalty.value = false
  }
}

const deleteLoyaltyAccount = async () => {
  if (!confirm('Remove your loyalty account? You will lose any unused points.')) {
    return
  }
  isUpdatingLoyalty.value = true
  try {
    await apiClient.delete(`/customers/${authStore.userId}/loyaltyAccount`)
    notificationStore.showSuccess('Loyalty account removed.')
    await fetchAccount()
  } catch (error) {
    notificationStore.showError(
      error.response?.data?.message || 'Failed to remove loyalty account.',
    )
    console.error('Error deleting loyalty account:', error)
  } finally {
    isUpdatingLoyalty.value = false
  }
}
</script>

<style scoped>
.account-container {
  padding: 1.5rem;
  max-width: 800px;
  margin: 0 auto;
}

.staff-account {
  background: #fafafa;
  border: 1px solid #e6e6e6;
  border-radius: 12px;
  margin-top: 1.5rem;
}

.account-section {
  border: 1px solid #ddd;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.section-header h3 {
  margin: 0;
  font-size: 1.15rem;
  letter-spacing: 0.2px;
}

/* Info rows */
.info-grid {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.info-row {
  display: flex;
  gap: 1rem;
}

.info-label {
  font-weight: bold;
  min-width: 120px;
  color: #555;
}

.info-value {
  color: #222;
}

.loyalty-points {
  font-weight: bold;
  color: #2a7a2a;
}

/* Forms */
.edit-form {
  margin-top: 1rem;
}

.form-field {
  margin-bottom: 1rem;
}

.form-field label {
  display: block;
  font-weight: bold;
  margin-bottom: 0.4rem;
  font-size: 0.9rem;
}

.optional {
  font-weight: normal;
  color: #888;
  font-size: 0.8rem;
}

.form-field input {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid #ccc;
  font-size: 0.95rem;
  box-sizing: border-box;
}

.form-actions {
  margin-top: 1rem;
}

.form-actions button {
  padding: 0.6rem 1.5rem;
  cursor: pointer;
  border: 1px solid #333;
  background: #333;
  color: white;
  font-size: 0.95rem;
}

.form-actions button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Buttons */
.btn-edit {
  padding: 0.4rem 1rem;
  cursor: pointer;
  border: 1px solid #ccc;
  background: white;
  font-size: 0.9rem;
  color: black;
}

/* Danger zone */
.danger-zone {
  border-color: #f8d7da;
}

.danger-zone h3 {
  color: #721c24;
}

.danger-zone p {
  font-size: 0.9rem;
  color: #555;
  margin-bottom: 1rem;
}

.btn-delete {
  padding: 0.5rem 1.2rem;
  cursor: pointer;
  border: 1px solid #dc3545;
  background: white;
  color: #dc3545;
  font-size: 0.9rem;
}

.btn-delete:hover {
  background: #dc3545;
  color: white;
}

/* Misc */
.loading {
  text-align: center;
  padding: 1rem;
  color: #666;
}

.error-message {
  color: red;
  padding: 0.5rem;
  margin-bottom: 0.5rem;
}

.no-data {
  color: #888;
  font-style: italic;
}
</style>
