<template>
  <div>
    <Header />

    <main class="products-page">
      <section class="products-hero">
        <div>
          <p class="eyebrow">Catalogue</p>
          <h2>Products</h2>
          <p class="products-subtitle">Browse available items and add them to your cart.</p>
        </div>
      </section>

      <section class="products-container">
        <div v-if="isLoading" class="state-card">Loading products...</div>

        <div v-else-if="errorMessage" class="state-card error-message">
          {{ errorMessage }}
        </div>

        <div v-else-if="products.length > 0" class="products-grid">
          <article v-for="product in products" :key="product.id" class="product-card">
            <div class="product-card-top">
              <div class="product-meta">
                <span class="category">{{ product.category }}</span>
              </div>

              <div class="product-header">
                <h3>{{ product.name }}</h3>
                <p class="description">
                  {{ product.description }}
                </p>
              </div>
            </div>

            <div class="product-details">
              <div v-if="product.color" class="detail-row">
                <span class="detail-label">Color</span>
                <span class="detail-value">{{ product.color }}</span>
              </div>

              <div v-if="product.size" class="detail-row">
                <span class="detail-label">Size</span>
                <span class="detail-value">{{ product.size }}</span>
              </div>

              <div class="detail-row">
                <span class="detail-label">Stock</span>
                <span
                  class="detail-value stock-value"
                  :class="{
                    'low-stock': product.availableQuantity < 5,
                    'out-of-stock': product.availableQuantity === 0,
                  }"
                >
                  {{
                    product.availableQuantity === 0
                      ? 'Out of stock'
                      : `${product.availableQuantity} available`
                  }}
                </span>
              </div>
            </div>

            <div class="product-footer">
              <div class="price-block">
                <span class="price-label">Price</span>
                <span class="price">${{ product.price.toFixed(2) }}</span>
              </div>

              <button
                @click="addToCart(product.id)"
                :disabled="product.availableQuantity === 0 || isAddingToCart"
                class="add-to-cart-btn"
              >
                {{ isAddingToCart ? 'Adding...' : 'Add to Cart' }}
              </button>
            </div>
          </article>
        </div>

        <div v-else class="state-card no-products">No products available</div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Header from '../components/Header.vue'
import apiClient from '../api/client'
import { useCartStore } from '../stores/cart'
import { useNotificationStore } from '../stores/notifications'

const products = ref([])
const isLoading = ref(true)
const isAddingToCart = ref(false)
const errorMessage = ref('')

const cartStore = useCartStore()
const notificationStore = useNotificationStore()

onMounted(async () => {
  await fetchProducts()
})

const fetchProducts = async () => {
  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await apiClient.get('/products')
    products.value = response.data
  } catch (error) {
    errorMessage.value = 'Failed to load products. Please try again later.'
    console.error('Error fetching products:', error)
  } finally {
    isLoading.value = false
  }
}

const addToCart = async (productId) => {
  isAddingToCart.value = true

  try {
    await cartStore.addItem(productId, 1)
    notificationStore.showSuccess('Item added to cart!')
  } catch (error) {
    notificationStore.showError('Failed to add item to cart')
    console.error('Error adding to cart:', error)
  } finally {
    isAddingToCart.value = false
  }
}
</script>

<style scoped>
.products-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding: 2rem 0 3rem;
}

.products-hero,
.products-container {
  width: min(1200px, calc(100% - 2rem));
  margin: 0 auto;
}

.products-hero {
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

.products-hero h2 {
  margin: 0;
  font-size: clamp(2rem, 3vw, 2.5rem);
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #111827;
}

.products-subtitle {
  margin: 0.65rem 0 0;
  font-size: 1rem;
  color: #6b7280;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 1.25rem;
}

.product-card {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 340px;
  padding: 1.25rem;
  border-radius: 20px;
  background: #ffffff;
  border: 1px solid rgba(17, 24, 39, 0.06);
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 36px rgba(15, 23, 42, 0.08);
  border-color: rgba(17, 24, 39, 0.1);
}

.product-card-top {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.product-meta {
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

.category {
  display: inline-flex;
  align-items: center;
  padding: 0.32rem 0.7rem;
  border-radius: 999px;
  background: #f3f4f6;
  color: #4b5563;
  font-size: 0.76rem;
  font-weight: 600;
  letter-spacing: 0.01em;
}

.product-header h3 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 650;
  letter-spacing: -0.02em;
  color: #111827;
}

.description {
  margin: 0.7rem 0 0;
  font-size: 0.93rem;
  line-height: 1.55;
  color: #6b7280;
}

.product-details {
  margin-top: 1.25rem;
  padding-top: 1rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.detail-label {
  font-size: 0.83rem;
  font-weight: 500;
  color: #6b7280;
}

.detail-value {
  font-size: 0.88rem;
  font-weight: 600;
  color: #111827;
  text-align: right;
}

.stock-value {
  color: #374151;
}

.low-stock {
  color: #b45309;
}

.out-of-stock {
  color: #b91c1c;
}

.product-footer {
  margin-top: 1.4rem;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
}

.price-block {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.price-label {
  font-size: 0.78rem;
  font-weight: 500;
  color: #6b7280;
}

.price {
  font-size: 1.35rem;
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #111827;
}

.add-to-cart-btn {
  border: none;
  border-radius: 999px;
  background: #111827;
  color: #ffffff;
  height: 40px;
  padding: 0 1rem;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition:
    transform 0.18s ease,
    background-color 0.18s ease,
    opacity 0.18s ease;
}

.add-to-cart-btn:hover:not(:disabled) {
  background: #1f2937;
  transform: translateY(-1px);
}

.add-to-cart-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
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

.no-products {
  text-align: center;
}

@media (max-width: 640px) {
  .products-page {
    padding-top: 1.25rem;
  }

  .products-grid {
    grid-template-columns: 1fr;
  }

  .product-footer {
    flex-direction: column;
    align-items: stretch;
  }

  .add-to-cart-btn {
    width: 100%;
  }
}
</style>
