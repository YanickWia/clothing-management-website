<template>
  <div>
    <Header />

    <main class="manager-orders-dashboard">
      <section class="orders-hero">
        <div>
          <p class="eyebrow">Order Oversight</p>
          <h1>Manager Orders Dashboard</h1>
          <p class="subtitle">View every order in the system at a glance.</p>
        </div>
      </section>

      <section class="orders-panel">
        <div v-if="isLoading" class="state-card">Loading orders...</div>

        <div v-else-if="errorMessage" class="state-card error-message">
          {{ errorMessage }}
        </div>

        <div v-else-if="orders.length === 0" class="state-card empty-state">No orders found.</div>

        <div v-else class="orders-layout">
          <div class="table-wrapper">
            <table class="orders-table">
              <thead>
                <tr>
                  <th>Order ID</th>
                  <th>Customer ID</th>
                  <th>Status</th>
                  <th>Order Date</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="order in orders"
                  :key="order.id"
                  @click="selectedOrder = order"
                  :class="{ active: selectedOrder?.id === order.id }"
                >
                  <td>
                    <span class="order-id">#{{ order.id }}</span>
                  </td>
                  <td>{{ order.customerID }}</td>
                  <td>
                    <span class="status-text">{{ formatStatus(order.status) }}</span>
                  </td>
                  <td>{{ formatDateTime(order.orderDate) }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <aside class="order-details" v-if="selectedOrder">
            <div class="details-header">
              <div>
                <p class="detail-eyebrow">Selected Order</p>
                <h2>Order #{{ selectedOrder.id }}</h2>
              </div>
              <span class="status-pill" :class="`status-${selectedOrder.status.toLowerCase()}`">
                {{ formatStatus(selectedOrder.status) }}
              </span>
            </div>

            <div class="details-grid">
              <div>
                <p class="detail-label">Customer ID</p>
                <p class="detail-value">{{ selectedOrder.customerID }}</p>
              </div>
              <div>
                <p class="detail-label">Order Date</p>
                <p class="detail-value">{{ formatDateTime(selectedOrder.orderDate) }}</p>
              </div>
              <div>
                <p class="detail-label">Delivery Date</p>
                <p class="detail-value">{{ formatDate(selectedOrder.deliveryDate) }}</p>
              </div>
            </div>

            <div class="items-section">
              <h3>Order Items</h3>
              <div v-if="selectedOrder.orderItems?.length" class="items-list">
                <div v-for="item in selectedOrder.orderItems" :key="item.id" class="item-row">
                  <div>
                    <p class="item-name">{{ item.productName || 'Product' }}</p>
                    <p class="item-meta">Qty {{ item.quantity }}</p>
                  </div>
                  <p class="item-price">${{ item.priceAtPurchase.toFixed(2) }}</p>
                </div>
              </div>
              <p v-else class="empty-items">No items on this order.</p>
            </div>
          </aside>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Header from '../components/Header.vue'
import apiClient from '../api/client'

const orders = ref([])
const selectedOrder = ref(null)
const isLoading = ref(false)
const errorMessage = ref('')

const normalizeStatus = (status) => {
  if (!status) {
    return 'PENDING'
  }
  const statusStr = status.toString().toUpperCase()
  return ['PENDING', 'PREPARED', 'DELIVERED', 'CANCELLED'].includes(statusStr)
    ? statusStr
    : 'PENDING'
}

const formatStatus = (status) => {
  if (!status) {
    return 'Pending'
  }
  return status
    .toString()
    .toLowerCase()
    .replace(/\b\w/g, (c) => c.toUpperCase())
}

const formatDateTime = (value) => {
  if (!value) {
    return '—'
  }
  const date = new Date(value)
  return date.toLocaleString()
}

const formatDate = (value) => {
  if (!value) {
    return '—'
  }
  const date = new Date(value)
  return date.toLocaleDateString()
}

const fetchOrders = async () => {
  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await apiClient.get('/orders/all')
    orders.value = response.data.map((order) => ({
      ...order,
      status: normalizeStatus(order.status),
    }))
    selectedOrder.value = orders.value[0] || null
  } catch (error) {
    errorMessage.value = error.response?.data?.message || 'Failed to load orders.'
  } finally {
    isLoading.value = false
  }
}

onMounted(async () => {
  fetchOrders()
})
</script>

<style scoped>
.manager-orders-dashboard {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 2rem 0 3rem;
}

.orders-hero,
.orders-panel {
  width: min(1100px, calc(100% - 2rem));
  margin: 0 auto;
}

.orders-hero {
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

.orders-hero h1 {
  margin: 0;
  font-size: clamp(2rem, 3vw, 2.5rem);
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #111827;
}

.subtitle {
  margin: 0.65rem 0 0;
  font-size: 1rem;
  color: #6b7280;
}

.orders-panel {
  background: #ffffff;
  border-radius: 20px;
  border: 1px solid rgba(17, 24, 39, 0.08);
  box-shadow: 0 16px 30px rgba(15, 23, 42, 0.08);
  padding: 1.5rem;
}

.state-card {
  padding: 1.5rem;
  border-radius: 14px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  color: #4b5563;
  font-weight: 500;
}

.error-message {
  background: #fff5f5;
  border-color: #f3d0d0;
  color: #b91c1c;
}

.empty-state {
  text-align: center;
}

.orders-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(0, 0.8fr);
  gap: 1.5rem;
  align-items: start;
}

.table-wrapper {
  overflow-x: auto;
}

.orders-table {
  width: 100%;
  border-collapse: collapse;
}

.orders-table th,
.orders-table td {
  text-align: left;
  padding: 0.85rem 1rem;
}

.orders-table thead {
  background: #f3f4f6;
  color: #374151;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.orders-table tbody tr {
  border-top: 1px solid #e5e7eb;
  transition: background 0.2s ease;
}

.orders-table tbody tr:hover {
  background: #f9fafb;
}

.orders-table tbody tr.active {
  background: #eef2ff;
}

.order-id {
  font-weight: 600;
  color: #111827;
}

.status-text {
  font-weight: 600;
  color: #111827;
}

.order-details {
  border: 1px solid #e5e7eb;
  border-radius: 18px;
  padding: 1.25rem;
  background: #f9fafb;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.6);
}

.details-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.25rem;
}

.detail-eyebrow {
  margin: 0 0 0.3rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-size: 0.72rem;
  color: #6b7280;
}

.details-header h2 {
  margin: 0;
  font-size: 1.4rem;
  color: #111827;
}

.status-pill {
  padding: 0.4rem 0.9rem;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  background: #e5e7eb;
  color: #374151;
}

.status-pill.status-pending {
  background: #fef3c7;
  color: #92400e;
}

.status-pill.status-prepared {
  background: #e0f2fe;
  color: #0369a1;
}

.status-pill.status-delivered {
  background: #dcfce7;
  color: #166534;
}

.status-pill.status-cancelled {
  background: #fee2e2;
  color: #b91c1c;
}

.details-grid {
  display: grid;
  gap: 0.85rem;
  margin-bottom: 1.25rem;
}

.detail-label {
  margin: 0;
  font-size: 0.82rem;
  color: #6b7280;
}

.detail-value {
  margin: 0.15rem 0 0;
  font-weight: 600;
  color: #111827;
}

.items-section h3 {
  margin: 0 0 0.75rem;
  font-size: 1rem;
  color: #111827;
}

.items-list {
  display: grid;
  gap: 0.75rem;
}

.item-row {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.75rem;
  border-radius: 12px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
}

.item-name {
  margin: 0;
  font-weight: 600;
  color: #111827;
}

.item-meta {
  margin: 0.2rem 0 0;
  font-size: 0.85rem;
  color: #6b7280;
}

.item-price {
  margin: 0;
  font-weight: 600;
  color: #111827;
}

.empty-items {
  margin: 0;
  color: #6b7280;
}

@media (max-width: 720px) {
  .orders-layout {
    grid-template-columns: 1fr;
  }

  .orders-panel {
    padding: 1rem;
  }

  .orders-table th,
  .orders-table td {
    padding: 0.7rem 0.6rem;
  }
}
</style>
