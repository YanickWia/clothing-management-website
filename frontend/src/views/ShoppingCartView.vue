<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import Header from '../components/Header.vue'
import apiClient from '../api/client'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import { useNotificationStore } from '../stores/notifications'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const notificationStore = useNotificationStore()
const isLoading = ref(true)
const isUpdatingQuantity = ref(false)
const showCheckoutPage = ref(false)
const isCheckoutLoading = ref(false)
const isPlacingOrder = ref(false)
const deliveryDate = ref('')
const useLoyaltyPoints = ref(false)
const loyaltyPoints = ref(null)
const loyaltyPointsToRedeem = ref(null)

const cartItems = computed(() => cartStore.items)
const cartTotal = computed(() =>
  cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0),
)
const maxRedeemablePoints = computed(() => Math.floor(Number(loyaltyPoints.value || 0) / 100) * 100)
const hasLoyaltyAccount = computed(
  () => loyaltyPoints.value !== null && loyaltyPoints.value !== undefined,
)
const canRedeemPoints = computed(
  () =>
    useLoyaltyPoints.value &&
    Number(loyaltyPointsToRedeem.value || 0) >= 100 &&
    Number(loyaltyPointsToRedeem.value || 0) <= maxRedeemablePoints.value,
)
const discountAmount = computed(() => {
  if (!canRedeemPoints.value) {
    return 0
  }
  const discount = (Number(loyaltyPointsToRedeem.value) / 100) * 10
  return Math.min(cartTotal.value, discount)
})
const finalTotal = computed(() => cartTotal.value - discountAmount.value)
const showPointsWarning = computed(() => useLoyaltyPoints.value && maxRedeemablePoints.value < 100)
const loyaltyPointsLabel = computed(() => {
  if (loyaltyPoints.value === null || loyaltyPoints.value === undefined) {
    return 'Not available'
  }
  return `${loyaltyPoints.value} pts`
})
const redeemOptions = computed(() => {
  const options = []
  for (let points = 100; points <= maxRedeemablePoints.value; points += 100) {
    options.push(points)
  }
  return options
})

watch(
  () => useLoyaltyPoints.value,
  (enabled) => {
    if (!enabled) {
      loyaltyPointsToRedeem.value = null
      return
    }
    if (maxRedeemablePoints.value >= 100) {
      loyaltyPointsToRedeem.value = 100
    } else {
      loyaltyPointsToRedeem.value = null
    }
  },
)

watch(
  () => maxRedeemablePoints.value,
  (maxPoints) => {
    if (!useLoyaltyPoints.value) {
      return
    }
    if (maxPoints < 100) {
      loyaltyPointsToRedeem.value = null
      return
    }
    if (!loyaltyPointsToRedeem.value || loyaltyPointsToRedeem.value > maxPoints) {
      loyaltyPointsToRedeem.value = 100
    }
  },
)

onMounted(async () => {
  await fetchCart()
})

const fetchCart = async () => {
  isLoading.value = true
  try {
    await cartStore.fetchCart()
  } catch (error) {
    console.error('Failed to fetch cart:', error)
    notificationStore.showError('Failed to load cart.')
  } finally {
    isLoading.value = false
  }
}

const incrementQuantity = async (item) => {
  if (item.quantity >= item.availableQuantity) {
    notificationStore.showError('Requested quantity exceeds available stock.')
    return
  }

  await updateQuantity(item, item.quantity + 1)
}

const decrementQuantity = async (item) => {
  const nextQuantity = item.quantity - 1
  if (nextQuantity <= 0) {
    await removeCartItem(item.id)
    return
  }

  await updateQuantity(item, nextQuantity)
}

const updateQuantity = async (item, nextQuantity) => {
  if (isUpdatingQuantity.value) {
    return
  }

  isUpdatingQuantity.value = true
  try {
    await cartStore.updateQuantity(item.id, nextQuantity)
  } catch (error) {
    console.error('Failed to update quantity:', error)
    notificationStore.showError(error.response?.data?.message || 'Failed to update quantity.')
  } finally {
    isUpdatingQuantity.value = false
  }
}

const removeCartItem = async (id) => {
  try {
    await cartStore.removeItem(id)
  } catch (error) {
    console.error('Failed to remove item:', error)
    notificationStore.showError('Failed to remove item from cart.')
  }
}

const openCheckoutPage = async () => {
  showCheckoutPage.value = true
  await fetchCustomerDetails()
}

const closeCheckoutPage = () => {
  showCheckoutPage.value = false
}

const resetCheckoutFields = () => {
  deliveryDate.value = ''
  useLoyaltyPoints.value = false
  loyaltyPointsToRedeem.value = null
}

const fetchCustomerDetails = async () => {
  if (!authStore.userId) {
    return
  }

  isCheckoutLoading.value = true
  try {
    const response = await apiClient.get(`/customers/${authStore.userId}`)
    const customer = response.data
    loyaltyPoints.value = customer?.loyaltyPoints ?? null
  } catch (error) {
    console.error('Failed to fetch customer details:', error)
    loyaltyPoints.value = null
    notificationStore.showError('Unable to load your account details.')
  } finally {
    isCheckoutLoading.value = false
  }
}

const placeOrder = async () => {
  if (!authStore.userId) {
    notificationStore.showError('You must be signed in to place an order.')
    return
  }

  if (cartItems.value.length === 0) {
    notificationStore.showError('Your cart is empty.')
    return
  }

  if (!deliveryDate.value) {
    notificationStore.showError('Please select a delivery date.')
    return
  }

  isPlacingOrder.value = true

  try {
    await apiClient.post('/orders', {
      customerID: authStore.userId,
      deliveryDate: deliveryDate.value,
      loyaltyPointsToRedeem: canRedeemPoints.value ? loyaltyPointsToRedeem.value : null,
    })

    notificationStore.showSuccess('Order placed successfully.')

    await cartStore.clearCart()
    closeCheckoutPage()
    resetCheckoutFields()

    await cartStore.fetchCart()
    router.push({ name: 'customer-orders' })
  } catch (error) {
    console.error('Failed to place order:', error)
    notificationStore.showError(error.response?.data?.message || 'Failed to place order.')
  } finally {
    isPlacingOrder.value = false
  }
}

const total = () => {
  return cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
}
</script>

<template>
  <div>
    <Header />

    <main class="cart-page">
      <section class="cart-hero">
        <div>
          <p class="eyebrow">Shopping</p>
          <h2>Your Cart</h2>
        </div>
      </section>

      <section class="cart-panel">
        <div v-if="isLoading" class="state-card">Loading cart...</div>

        <div v-else-if="cartItems.length === 0" class="state-card empty-state">
          Your cart is empty.
        </div>

        <div v-else class="cart-items">
          <div v-for="item in cartItems" :key="item.id" class="cart-card">
            <div class="cart-card-header">
              <h3>{{ item.productName }}</h3>
              <span class="item-price">${{ Number(item.price).toFixed(2) }}</span>
            </div>

            <p v-if="item.description">{{ item.description }}</p>
            <p v-if="item.color || item.size">
              <span v-if="item.color">Color: {{ item.color }}</span>
              <span v-if="item.color && item.size"> | </span>
              <span v-if="item.size">Size: {{ item.size }}</span>
            </p>

            <!-- ✅ FIXED QUANTITY ROW -->
            <div class="quantity-row">
              <div class="quantity-group">
                <span class="quantity-label">Quantity</span>

                <div class="quantity-controls">
                  <button
                    class="quantity-button"
                    @click="decrementQuantity(item)"
                    :disabled="isUpdatingQuantity || item.quantity <= 1"
                  >
                    <span aria-hidden="true">&#8595;</span>
                    <span class="sr-only">Decrease quantity</span>
                  </button>

                  <span class="quantity-value">{{ item.quantity }}</span>

                  <button
                    class="quantity-button"
                    @click="incrementQuantity(item)"
                    :disabled="isUpdatingQuantity || item.quantity >= item.availableQuantity"
                  >
                    <span aria-hidden="true">&#8593;</span>
                    <span class="sr-only">Increase quantity</span>
                  </button>
                </div>

                <span
                  v-if="item.availableQuantity !== null && item.availableQuantity !== undefined"
                  class="quantity-limit"
                >
                  {{ item.availableQuantity }} available
                </span>
              </div>

              <button
                class="remove-button"
                :disabled="isUpdatingQuantity"
                @click="removeCartItem(item.id)"
              >
                Remove
              </button>
            </div>
          </div>
        </div>

        <div v-if="cartItems.length" class="checkout-bar">
          <p class="cart-total">Total: ${{ total().toFixed(2) }}</p>
          <button class="checkout-button" @click="openCheckoutPage">Checkout</button>
        </div>
      </section>
    </main>

    <div v-if="showCheckoutPage" class="checkout-page-overlay">
      <div class="checkout-page">
        <div class="checkout-header">
          <h3>Checkout</h3>
          <button class="close-button" @click="closeCheckoutPage">x</button>
        </div>

        <div v-if="isCheckoutLoading" class="checkout-loading">Loading your details...</div>
        <div v-else class="checkout-content">
          <label class="checkout-field">
            Delivery date
            <input type="date" v-model="deliveryDate" />
          </label>
          <label class="checkout-field checkbox-field">
            <input type="checkbox" v-model="useLoyaltyPoints" :disabled="!hasLoyaltyAccount" />
            Use loyalty points ({{ loyaltyPointsLabel }})
          </label>
          <div
            v-if="useLoyaltyPoints && hasLoyaltyAccount && redeemOptions.length"
            class="checkout-field"
          >
            <label for="redeem-points">Points to redeem</label>
            <select id="redeem-points" v-model.number="loyaltyPointsToRedeem">
              <option v-for="points in redeemOptions" :key="points" :value="points">
                {{ points }} pts (${{ (points / 100) * 10 }})
              </option>
            </select>
          </div>
          <p v-if="showPointsWarning" class="inline-warning">
            You need at least 100 points to redeem a discount.
          </p>
          <p class="checkout-subtitle">Order summary</p>
          <div class="checkout-row">
            <span>Cart total</span>
            <span>${{ cartTotal.toFixed(2) }}</span>
          </div>
          <div v-if="canRedeemPoints" class="checkout-row">
            <span>Loyalty discount</span>
            <span>-${{ discountAmount.toFixed(2) }}</span>
          </div>
          <div class="checkout-row total-row">
            <span>Total</span>
            <span>${{ finalTotal.toFixed(2) }}</span>
          </div>
          <div class="checkout-actions">
            <button class="cancel-button" @click="closeCheckoutPage">Cancel</button>
            <button
              class="place-order-button"
              :disabled="isPlacingOrder || isCheckoutLoading"
              @click="placeOrder"
            >
              {{ isPlacingOrder ? 'Placing...' : 'Place Order' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 2rem 0 3rem;
}

.cart-hero,
.cart-panel {
  width: min(1100px, calc(100% - 2rem));
  margin: 0 auto;
}

.cart-hero {
  margin-bottom: 1.5rem;
}

.cart-hero h2 {
  font-size: 2rem;
  font-weight: 700;
}

.cart-panel {
  background: #ffffff;
  border-radius: 20px;
  padding: 1.5rem;
}

.cart-items {
  display: grid;
  gap: 1rem;
}

.cart-card {
  padding: 1rem;
  border-radius: 14px;
  border: 1px solid #e5e7eb;
}

.cart-card-header {
  display: flex;
  justify-content: space-between;
}

.quantity-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.75rem;
}

.quantity-group {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.quantity-controls {
  display: flex;
  align-items: center;
  background: #f3f4f6;
  border-radius: 999px;
  padding: 0.25rem;
}

.quantity-button {
  width: 30px;
  height: 30px;
  border: 1px solid #d1d5db;
  background: #ffffff;
  border-radius: 999px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #111827;
  font-weight: 700;
  font-size: 0.9rem;
  line-height: 1;
}

.quantity-button span[aria-hidden='true'] {
  display: block;
  line-height: 1;
}

.quantity-value {
  padding: 0 0.5rem;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  border: 0;
  white-space: nowrap;
}

.remove-button {
  border-radius: 999px;
  border: 1px solid #f3d0d0;
  background: #fff5f5;
  padding: 0.4rem 0.8rem;
  color: #b91c1c;
}

.checkout-bar {
  display: flex;
  justify-content: space-between;
  margin-top: 1.5rem;
}

.checkout-button {
  background: black;
  color: white;
  border-radius: 999px;
  padding: 0.6rem 1.2rem;
}

.checkout-page-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(15, 23, 42, 0.55);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.checkout-page {
  background: #ffffff;
  padding: 1.5rem;
  border: 1px solid #e5e7eb;
  width: 480px;
  max-width: 92%;
  border-radius: 18px;
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.2);
}

.checkout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.checkout-header h3 {
  margin: 0;
  font-size: 1.25rem;
  color: #111827;
}

.close-button {
  border: none;
  background: transparent;
  color: #111827;
  width: 28px;
  height: 28px;
  line-height: 1;
  cursor: pointer;
  padding: 0;
  font-size: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-button:focus {
  outline: none;
}

.checkout-loading {
  padding: 1rem 0;
}

.checkout-content {
  display: grid;
  gap: 0.75rem;
}

.checkout-field {
  display: block;
  font-size: 0.9rem;
  color: #111827;
}

.checkout-field input {
  width: 100%;
  margin-top: 0.4rem;
  padding: 0.6rem 0.7rem;
  border-radius: 10px;
  border: 1px solid #d1d5db;
}

.checkbox-field {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.checkout-subtitle {
  font-weight: 600;
  margin-top: 0.5rem;
}

.checkout-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.95rem;
}

.total-row {
  font-weight: 600;
}

.inline-warning {
  color: #b45309;
  font-size: 0.85rem;
  margin: 0.4rem 0 0.6rem;
}

.checkout-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.85rem;
  margin-top: 0.5rem;
}

.place-order-button {
  padding: 0.65rem 1.1rem;
  background: #111827;
  color: #ffffff;
  border: none;
  border-radius: 999px;
  cursor: pointer;
  font-weight: 600;
}

.place-order-button:disabled {
  opacity: 0.755;
  cursor: not-allowed;
}

.cancel-button {
  padding: 0.65rem 1.1rem;
  background: #ffffff;
  border: 1px solid #d1d5db;
  color: #111827;
  cursor: pointer;
  border-radius: 999px;
  font-weight: 600;
}
</style>
