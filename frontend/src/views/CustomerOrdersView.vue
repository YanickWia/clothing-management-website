<template>
  <div>
    <Header />

    <main class="customer-orders-page">
      <section class="orders-hero">
        <div>
          <p class="eyebrow">My Orders</p>
          <h2>Order History</h2>
          <p class="subtitle">Track your orders and view item details.</p>
        </div>
      </section>

      <section class="orders-panel">
        <div v-if="isLoading" class="state-card">Loading orders...</div>

        <div v-else-if="errorMessage" class="state-card error-message">
          {{ errorMessage }}
        </div>

        <div v-else-if="orders.length === 0" class="state-card empty-state">
          You have no orders yet.
        </div>

        <div v-else class="orders-layout">
          <div class="table-wrapper">
            <table class="orders-table">
              <thead>
                <tr>
                  <th>Order ID</th>
                  <th>Status</th>
                  <th>Delivery Date</th>
                  <th>Action</th>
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
                  <td>
                    <span class="status-text">{{ formatStatus(order.status) }}</span>
                  </td>
                  <td>{{ formatDate(order.deliveryDate) }}</td>
                  <td>
                    <button
                      class="cancel-order-btn"
                      :disabled="!canCancel(order)"
                      @click.stop="cancelOrder(order)"
                    >
                      Cancel Order
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <aside class="order-details" v-if="selectedOrder">
            <div class="details-header">
              <div>
                <p class="detail-eyebrow">Selected Order</p>
                <h3>Order #{{ selectedOrder.id }}</h3>
              </div>
              <span class="status-pill" :class="`status-${selectedOrder.status.toLowerCase()}`">
                {{ formatStatus(selectedOrder.status) }}
              </span>
            </div>

            <div class="details-grid">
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
              <h4>Order Items</h4>
              <div v-if="selectedOrder.orderItems?.length" class="items-list">
                <div v-for="item in selectedOrder.orderItems" :key="item.id" class="item-row">
                  <div>
                    <p class="item-name">{{ item.productName || 'Product' }}</p>
                    <p class="item-meta">Qty {{ item.quantity }}</p>
                  </div>
                  <p class="item-price">${{ Number(item.priceAtPurchase).toFixed(2) }}</p>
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
import { useAuthStore } from '../stores/auth'
import { useNotificationStore } from '../stores/notifications'

const authStore = useAuthStore()
const notificationStore = useNotificationStore()

const orders = ref([])
const isLoading = ref(false)
const errorMessage = ref('')

// Order Details
const selectedOrder = ref(null)
const DATE_ONLY_REGEX = /^\d{4}-\d{2}-\d{2}$/
const MONTH_NAMES = [
  'Jan',
  'Feb',
  'Mar',
  'Apr',
  'May',
  'Jun',
  'Jul',
  'Aug',
  'Sep',
  'Oct',
  'Nov',
  'Dec',
]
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
  if (Number.isNaN(date.getTime())) {
    return '—'
  }
  return date.toLocaleString('en-US', { timeZone: 'America/New_York' })
}

const formatDate = (value) => {
  if (!value) {
    return '—'
  }
  if (typeof value === 'string' && DATE_ONLY_REGEX.test(value)) {
    const [year, month, day] = value.split('-').map(Number)
    return `${MONTH_NAMES[month - 1]} ${day}, ${year}`
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return '—'
  }
  return date.toLocaleDateString('en-US', { timeZone: 'America/New_York' })
}

const getDateOnlyKey = (value) => {
  if (!value) {
    return null
  }
  if (typeof value === 'string' && DATE_ONLY_REGEX.test(value)) {
    return value
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return null
  }
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: 'America/New_York',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(date)
}

const canCancel = (order) => {
  const status = normalizeStatus(order.status)
  if (!order.deliveryDate || status === 'DELIVERED' || status === 'CANCELLED') {
    return false
  }
  const deliveryKey = getDateOnlyKey(order.deliveryDate)
  if (!deliveryKey) {
    return false
  }
  const todayKey = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'America/New_York',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(new Date())
  return deliveryKey > todayKey
}

const cancelOrder = async (order) => {
  try {
    await apiClient.put(`/orders/${order.id}/cancel`)
    order.status = 'CANCELLED'
    notificationStore.showSuccess('Order cancelled successfully.')
  } catch (error) {
    const message =
      error.response?.data?.message || 'Order cannot be cancelled within 24 hours of delivery.'
    notificationStore.showError(message)
  }
}

onMounted(async () => {
  await fetchOrders()
})

async function fetchOrders() {
  if (!authStore.userId) {
    errorMessage.value = 'You must be logged in to view your orders.'
    return
  }

  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await apiClient.get(`/orders/customer/${authStore.userId}`)
    orders.value = response.data.map((order) => ({
      ...order,
      status: normalizeStatus(order.status),
    }))
    selectedOrder.value = orders.value[0] || null
  } catch (error) {
    console.error('Failed to fetch orders:', error)
    errorMessage.value = error.response?.data?.message || 'Failed to load orders.'
    notificationStore.showError(errorMessage.value)
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.customer-orders-page {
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

.orders-hero h2 {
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

.cancel-order-btn {
  padding: 0.45rem 0.9rem;
  border-radius: 999px;
  border: 1px solid #f1a7a7;
  background: #fff5f5;
  color: #b91c1c;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.cancel-order-btn:hover:not(:disabled) {
  background: #fee2e2;
  transform: translateY(-1px);
}

.cancel-order-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  transform: none;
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

.details-header h3 {
  margin: 0;
  font-size: 1.3rem;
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

.items-section h4 {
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
