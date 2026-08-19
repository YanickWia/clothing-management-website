<script setup>
import { useRouter } from 'vue-router'
import Header from '../components/Header.vue'

const router = useRouter()

function goToProducts() {
  router.push({ name: 'manager-products' })
}

function goToOrders() {
  router.push({ name: 'manager-orders' })
}

function goToEmployees() {
  router.push({ name: 'manager-employees' })
}

function goToAccount() {
  router.push({ name: 'my-account' })
}
</script>

<template>
  <div>
    <Header />

    <main class="dashboard-page">
      <section class="dashboard-hero">
        <div>
          <p class="eyebrow">Manager Workspace</p>
          <h2>Manager Dashboard</h2>
          <p class="dashboard-subtitle">
            Manage catalogue, orders, employees, and your account from one place.
          </p>
        </div>
      </section>

      <section class="dashboard-grid">
        <button class="dashboard-card" @click="goToProducts">
          <div class="card-icon">📦</div>
          <div class="card-content">
            <h3>Manage Products</h3>
            <p>Update inventory, create products, and edit catalogue items.</p>
          </div>
        </button>

        <button class="dashboard-card" @click="goToOrders">
          <div class="card-icon">📋</div>
          <div class="card-content">
            <h3>Manage Orders</h3>
            <p>Review customer orders and keep deliveries moving smoothly.</p>
          </div>
        </button>

        <button class="dashboard-card" @click="goToEmployees">
          <div class="card-icon">👥</div>
          <div class="card-content">
            <h3>Manage Employees</h3>
            <p>Create employee accounts and manage current staff access.</p>
          </div>
        </button>

        <button class="dashboard-card" @click="goToAccount">
          <div class="card-icon">👤</div>
          <div class="card-content">
            <h3>My Profile</h3>
            <p>View and update your account information.</p>
          </div>
        </button>
      </section>
    </main>
  </div>
</template>

<style scoped>
.dashboard-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 2rem 0 3rem;
}

.dashboard-hero,
.dashboard-grid {
  width: min(1200px, calc(100% - 2rem));
  margin: 0 auto;
}

.dashboard-hero {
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

.dashboard-hero h2 {
  margin: 0;
  font-size: clamp(2rem, 3vw, 2.5rem);
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #111827;
}

.dashboard-subtitle {
  margin: 0.65rem 0 0;
  font-size: 1rem;
  color: #6b7280;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.25rem;
}

.dashboard-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: flex-start;
  min-height: 220px;
  padding: 1.4rem;
  border: 1px solid rgba(17, 24, 39, 0.06);
  border-radius: 22px;
  background: #ffffff;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05);
  cursor: pointer;
  text-align: left;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.dashboard-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 36px rgba(15, 23, 42, 0.08);
  border-color: rgba(17, 24, 39, 0.1);
}

.card-icon {
  width: 54px;
  height: 54px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  background: #f3f4f6;
  font-size: 1.6rem;
  margin-bottom: 1rem;
}

.card-content h3 {
  margin: 0;
  font-size: 1.08rem;
  font-weight: 650;
  letter-spacing: -0.02em;
  color: #111827;
}

.card-content p {
  margin: 0.7rem 0 0;
  font-size: 0.93rem;
  line-height: 1.55;
  color: #6b7280;
}

@media (max-width: 640px) {
  .dashboard-page {
    padding-top: 1.25rem;
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .dashboard-card {
    min-height: 190px;
  }
}
</style>
