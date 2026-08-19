<template>
  <div>
    <Header />

    <main class="employees-page">
      <section class="employees-hero">
        <div>
          <p class="eyebrow">Team Management</p>
          <h2>Employee Accounts</h2>
          <p class="employees-subtitle">
            Create employee accounts and manage current staff access.
          </p>
        </div>
      </section>

      <section class="employees-layout">
        <div class="panel create-panel">
          <div class="panel-header">
            <div>
              <p class="panel-eyebrow">New Employee</p>
              <h3>Create Employee</h3>
            </div>
          </div>

          <form @submit.prevent="submitEmployee" class="employee-form">
            <div class="form-field">
              <label for="name">Name</label>
              <input id="name" v-model="formData.name" type="text" required />
            </div>

            <div class="form-field">
              <label for="email">Email</label>
              <input id="email" v-model="formData.email" type="email" required />
            </div>

            <div class="form-field">
              <label for="password">Password</label>
              <input id="password" v-model="formData.password" type="password" required />
            </div>

            <div v-if="formError" class="form-error">
              {{ formError }}
            </div>

            <div class="form-actions">
              <button type="button" class="secondary-btn" @click="resetForm">Clear</button>
              <button type="submit" :disabled="isSubmitting" class="primary-btn">
                {{ isSubmitting ? 'Creating...' : 'Create Employee' }}
              </button>
            </div>
          </form>
        </div>

        <div class="panel list-panel">
          <div class="list-header">
            <div>
              <p class="panel-eyebrow">Directory</p>
              <h3>Current Employees</h3>
            </div>

            <button class="secondary-btn" @click="fetchEmployees" :disabled="isLoading">
              {{ isLoading ? 'Refreshing...' : 'Refresh' }}
            </button>
          </div>

          <div v-if="isLoading" class="state-card">Loading employees...</div>

          <div v-else-if="errorMessage" class="state-card error-message">
            {{ errorMessage }}
          </div>

          <div v-else-if="employees.length" class="employee-list">
            <article v-for="employee in employees" :key="employee.id" class="employee-card">
              <div class="employee-main">
                <div class="employee-avatar">
                  {{ employee.name?.charAt(0)?.toUpperCase() || 'E' }}
                </div>

                <div class="employee-info">
                  <h4>{{ employee.name }}</h4>
                  <p>{{ employee.email }}</p>
                  <span class="employee-id">Employee ID: {{ employee.id }}</span>
                </div>
              </div>

              <div class="employee-actions">
                <button class="danger-btn" @click="deleteEmployee(employee)">Delete</button>
              </div>
            </article>
          </div>

          <div v-else class="state-card empty-state">No employees found.</div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Header from '../components/Header.vue'
import apiClient from '../api/client'
import { useNotificationStore } from '../stores/notifications'

const employees = ref([])
const isLoading = ref(false)
const errorMessage = ref('')

const formData = ref({
  name: '',
  email: '',
  password: '',
})

const isSubmitting = ref(false)
const formError = ref('')
const notificationStore = useNotificationStore()

onMounted(async () => {
  await fetchEmployees()
})

const fetchEmployees = async () => {
  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await apiClient.get('/employees')
    employees.value = response.data
  } catch (error) {
    errorMessage.value = error.response?.data?.message || 'Failed to load employees'
    console.error('Error fetching employees:', error)
  } finally {
    isLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    name: '',
    email: '',
    password: '',
  }
  formError.value = ''
}

const submitEmployee = async () => {
  isSubmitting.value = true
  formError.value = ''

  try {
    await apiClient.post('/employees', formData.value)
    notificationStore.showSuccess('Employee created successfully!')
    resetForm()
    await fetchEmployees()
  } catch (error) {
    formError.value = error.response?.data?.message || 'Failed to create employee'
    console.error('Error creating employee:', error)
  } finally {
    isSubmitting.value = false
  }
}

const deleteEmployee = async (employee) => {
  if (!confirm(`Delete employee ${employee.name} (ID ${employee.id})?`)) {
    return
  }

  try {
    await apiClient.delete(`/employees/${employee.id}`)
    notificationStore.showSuccess('Employee deleted successfully!')
    await fetchEmployees()
  } catch (error) {
    notificationStore.showError('Failed to delete employee')
    console.error('Error deleting employee:', error)
  }
}
</script>

<style scoped>
.employees-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 2rem 0 3rem;
}

.employees-hero,
.employees-layout {
  width: min(1200px, calc(100% - 2rem));
  margin: 0 auto;
}

.employees-hero {
  margin-bottom: 1.75rem;
}

.eyebrow {
  margin: 0 0 0.4rem;
  font-size: 0.82rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #6b7280;
}

.employees-hero h2 {
  margin: 0;
  font-size: clamp(2rem, 3vw, 2.5rem);
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #111827;
}

.employees-subtitle {
  margin: 0.65rem 0 0;
  font-size: 1rem;
  color: #6b7280;
}

.employees-layout {
  display: grid;
  grid-template-columns: 360px minmax(0, 1fr);
  gap: 1.25rem;
  align-items: start;
}

.panel {
  background: #ffffff;
  border: 1px solid rgba(17, 24, 39, 0.06);
  border-radius: 24px;
  padding: 1.4rem;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05);
}

.panel-header,
.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.2rem;
}

.panel-eyebrow {
  margin: 0 0 0.35rem;
  font-size: 0.78rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #6b7280;
}

.panel h3 {
  margin: 0;
  font-size: 1.3rem;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: #111827;
}

.employee-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
}

.form-field label {
  font-size: 0.88rem;
  font-weight: 600;
  color: #374151;
}

.form-field input {
  width: 100%;
  border: 1px solid #d1d5db;
  border-radius: 14px;
  background: #ffffff;
  padding: 0.8rem 0.95rem;
  font-size: 0.95rem;
  color: #111827;
  outline: none;
  transition:
    border-color 0.18s ease,
    box-shadow 0.18s ease;
}

.form-field input:focus {
  border-color: #9ca3af;
  box-shadow: 0 0 0 4px rgba(17, 24, 39, 0.05);
}

.form-error {
  border-radius: 14px;
  padding: 0.85rem 1rem;
  background: #fff5f5;
  color: #b91c1c;
  font-size: 0.92rem;
  border: 1px solid #f3d0d0;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.8rem;
  margin-top: 0.25rem;
}

.primary-btn,
.secondary-btn,
.danger-btn {
  height: 42px;
  padding: 0 1.1rem;
  border-radius: 999px;
  font-size: 0.92rem;
  font-weight: 600;
  cursor: pointer;
  transition:
    transform 0.18s ease,
    background-color 0.18s ease,
    border-color 0.18s ease,
    opacity 0.18s ease;
}

.primary-btn:hover:not(:disabled),
.secondary-btn:hover:not(:disabled),
.danger-btn:hover:not(:disabled) {
  transform: translateY(-1px);
}

.primary-btn {
  border: none;
  background: #111827;
  color: #ffffff;
}

.primary-btn:disabled,
.secondary-btn:disabled,
.danger-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.secondary-btn {
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #111827;
}

.secondary-btn:hover:not(:disabled) {
  background: #f9fafb;
}

.danger-btn {
  border: 1px solid #f3d0d0;
  background: #fff5f5;
  color: #b91c1c;
}

.danger-btn:hover:not(:disabled) {
  background: #feecec;
}

.employee-list {
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}

.employee-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem 1.05rem;
  border-radius: 18px;
  background: #fbfbfc;
  border: 1px solid #eef1f4;
  transition:
    transform 0.18s ease,
    border-color 0.18s ease,
    box-shadow 0.18s ease;
}

.employee-card:hover {
  transform: translateY(-2px);
  border-color: #e5e7eb;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.05);
}

.employee-main {
  display: flex;
  align-items: center;
  gap: 0.95rem;
  min-width: 0;
}

.employee-avatar {
  width: 46px;
  height: 46px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  background: #f3f4f6;
  color: #111827;
  font-size: 1rem;
  font-weight: 700;
  flex-shrink: 0;
}

.employee-info {
  min-width: 0;
}

.employee-info h4 {
  margin: 0;
  font-size: 1rem;
  font-weight: 650;
  letter-spacing: -0.01em;
  color: #111827;
}

.employee-info p {
  margin: 0.2rem 0 0;
  font-size: 0.93rem;
  color: #4b5563;
  overflow-wrap: anywhere;
}

.employee-id {
  display: inline-block;
  margin-top: 0.35rem;
  font-size: 0.8rem;
  color: #6b7280;
}

.employee-actions {
  flex-shrink: 0;
}

.state-card {
  padding: 1rem 1.1rem;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid rgba(17, 24, 39, 0.06);
  color: #374151;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
}

.error-message {
  color: #b91c1c;
}

.empty-state {
  text-align: center;
}

@media (max-width: 900px) {
  .employees-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .employees-page {
    padding-top: 1.25rem;
  }

  .panel {
    padding: 1.1rem;
    border-radius: 20px;
  }

  .list-header,
  .panel-header,
  .employee-card {
    flex-direction: column;
    align-items: stretch;
  }

  .employee-actions {
    width: 100%;
  }

  .danger-btn,
  .primary-btn,
  .secondary-btn {
    width: 100%;
  }

  .form-actions {
    flex-direction: column;
  }
}
</style>
