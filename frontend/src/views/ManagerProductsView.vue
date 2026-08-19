<template>
  <div>
    <Header />

    <main class="products-page">
      <section class="products-hero">
        <div>
          <p class="eyebrow">Catalogue Management</p>
          <h2>Product Catalogue</h2>
          <p class="products-subtitle">Add, edit, and manage products in your store.</p>
        </div>
      </section>

      <section class="products-container">
        <div v-if="isLoading" class="state-card">Loading products...</div>

        <div v-else-if="errorMessage" class="state-card error-message">
          {{ errorMessage }}
        </div>

        <div v-else class="products-grid">
          <article class="product-card add-card" @click="toggleAddForm">
            <div class="add-card-inner">
              <div class="add-icon">+</div>
              <h3>Add New Product</h3>
              <p>Create a new item for the catalogue.</p>
            </div>
          </article>

          <article v-for="product in products" :key="product.id" class="product-card">
            <div class="product-card-top">
              <div class="product-meta">
                <span class="category">{{ product.category }}</span>
              </div>

              <div class="product-header">
                <h3>{{ product.name }}</h3>
                <p class="description">{{ product.description }}</p>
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
                <span class="detail-value">{{ product.availableQuantity }} available</span>
              </div>
            </div>

            <div class="product-footer">
              <div class="price-block">
                <span class="price-label">Price</span>
                <span class="price">${{ product.price.toFixed(2) }}</span>
              </div>

              <div class="actions">
                <button @click="editProduct(product)" class="action-btn edit-btn">Edit</button>
                <button @click="deleteProduct(product.id)" class="action-btn delete-btn">
                  Delete
                </button>
              </div>
            </div>
          </article>
        </div>
      </section>

      <div v-if="showForm" class="modal-overlay" @click="toggleAddForm">
        <div class="modal-content" @click.stop>
          <h3>{{ editingProduct ? 'Edit Product' : 'Add New Product' }}</h3>

          <form @submit.prevent="submitForm" class="product-form">
            <div class="form-grid">
              <div class="form-field full-width">
                <label for="name">Product Name</label>
                <input id="name" v-model="formData.name" type="text" required />
              </div>

              <div class="form-field full-width">
                <label for="description">Description</label>
                <textarea id="description" v-model="formData.description" rows="4"></textarea>
              </div>

              <div class="form-field">
                <label for="price">Price</label>
                <input
                  id="price"
                  v-model.number="formData.price"
                  type="number"
                  step="0.01"
                  required
                />
              </div>

              <div class="form-field">
                <label for="quantity">Available Quantity</label>
                <input
                  id="quantity"
                  v-model.number="formData.availableQuantity"
                  type="number"
                  required
                />
              </div>

              <div class="form-field">
                <label for="color">Color</label>
                <input id="color" v-model="formData.color" type="text" />
              </div>

              <div class="form-field">
                <label for="size">Size</label>
                <input id="size" v-model="formData.size" type="text" />
              </div>

              <div class="form-field full-width">
                <label for="category">Category</label>
                <input id="category" v-model="formData.category" type="text" required />
              </div>
            </div>

            <div v-if="formError" class="form-error">
              {{ formError }}
            </div>

            <div class="form-actions">
              <button type="button" @click="toggleAddForm" class="secondary-btn">Cancel</button>
              <button type="submit" :disabled="isSubmitting" class="primary-btn">
                {{ isSubmitting ? 'Saving...' : editingProduct ? 'Update' : 'Create' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Header from '../components/Header.vue'
import apiClient from '../api/client'
import { useNotificationStore } from '../stores/notifications'

const products = ref([])
const isLoading = ref(true)
const errorMessage = ref('')

const showForm = ref(false)
const isSubmitting = ref(false)
const formError = ref('')
const editingProduct = ref(null)

const formData = ref({
  name: '',
  description: '',
  price: 0,
  availableQuantity: 0,
  color: '',
  size: '',
  category: '',
})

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
    errorMessage.value = 'Failed to load products'
    console.error('Error fetching products:', error)
  } finally {
    isLoading.value = false
  }
}

const toggleAddForm = () => {
  showForm.value = !showForm.value
  if (!showForm.value) {
    resetForm()
  }
}

const resetForm = () => {
  formData.value = {
    name: '',
    description: '',
    price: 0,
    availableQuantity: 0,
    color: '',
    size: '',
    category: '',
  }
  editingProduct.value = null
  formError.value = ''
}

const editProduct = (product) => {
  editingProduct.value = product
  formData.value = {
    name: product.name,
    description: product.description,
    price: product.price,
    availableQuantity: product.availableQuantity,
    color: product.color,
    size: product.size,
    category: product.category,
  }
  showForm.value = true
}

const submitForm = async () => {
  isSubmitting.value = true
  formError.value = ''

  try {
    if (editingProduct.value) {
      await apiClient.put(`/products/${editingProduct.value.id}`, formData.value)
      notificationStore.showSuccess('Product updated successfully!')
    } else {
      await apiClient.post('/products', formData.value)
      notificationStore.showSuccess('Product created successfully!')
    }

    toggleAddForm()
    await fetchProducts()
  } catch (error) {
    formError.value = error.response?.data?.message || 'Failed to save product'
    console.error('Error saving product:', error)
  } finally {
    isSubmitting.value = false
  }
}

const deleteProduct = async (productId) => {
  if (!confirm('Are you sure you want to delete this product?')) {
    return
  }

  try {
    await apiClient.delete(`/products/${productId}`)
    notificationStore.showSuccess('Product deleted successfully!')
    await fetchProducts()
  } catch (error) {
    const errorMessage = error.response?.data?.message || 'Failed to delete product'
    notificationStore.showError(errorMessage)
    console.error('Error deleting product:', error)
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

.add-card {
  cursor: pointer;
  border: 1px dashed rgba(17, 24, 39, 0.14);
  background: rgba(255, 255, 255, 0.72);
  justify-content: center;
  align-items: center;
  text-align: center;
}

.add-card:hover {
  border-color: rgba(17, 24, 39, 0.22);
}

.add-card-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.add-icon {
  width: 56px;
  height: 56px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  margin-bottom: 1rem;
  background: #f3f4f6;
  color: #111827;
  font-size: 1.8rem;
  font-weight: 500;
}

.add-card h3 {
  margin: 0;
  font-size: 1.08rem;
  font-weight: 650;
  color: #111827;
}

.add-card p {
  margin: 0.6rem 0 0;
  max-width: 220px;
  font-size: 0.92rem;
  line-height: 1.5;
  color: #6b7280;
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

.actions {
  display: flex;
  gap: 0.55rem;
}

.action-btn {
  height: 38px;
  padding: 0 0.95rem;
  border-radius: 999px;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition:
    transform 0.18s ease,
    background-color 0.18s ease,
    border-color 0.18s ease;
}

.action-btn:hover {
  transform: translateY(-1px);
}

.edit-btn {
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #111827;
}

.edit-btn:hover {
  background: #f9fafb;
}

.delete-btn {
  border: 1px solid #f3d0d0;
  background: #fff5f5;
  color: #b91c1c;
}

.delete-btn:hover {
  background: #feecec;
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

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.18);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  display: flex;
  align-items: flex-start;
  justify-content: center;
  z-index: 1000;
  padding: 2rem 1rem;
  overflow-y: auto;
}

.modal-content {
  width: min(680px, 100%);
  background: #ffffff;
  border: 1px solid rgba(17, 24, 39, 0.06);
  border-radius: 24px;
  padding: 1.5rem;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.16);
}

.modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.4rem;
}

.modal-eyebrow {
  margin: 0 0 0.35rem;
  font-size: 0.78rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #6b7280;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.45rem;
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #111827;
}

.modal-close {
  width: 38px;
  height: 38px;
  border: 1px solid #e5e7eb;
  border-radius: 999px;
  background: #ffffff;
  color: #6b7280;
  font-size: 1.2rem;
  cursor: pointer;
}

.product-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
}

.full-width {
  grid-column: 1 / -1;
}

.form-field label {
  font-size: 0.88rem;
  font-weight: 600;
  color: #374151;
}

.form-field input,
.form-field textarea {
  width: 100%;
  border: 1px solid #d1d5db;
  border-radius: 14px;
  background: #ffffff;
  padding: 0.78rem 0.95rem;
  font-size: 0.95rem;
  color: #111827;
  outline: none;
  transition:
    border-color 0.18s ease,
    box-shadow 0.18s ease;
}

.form-field input:focus,
.form-field textarea:focus {
  border-color: #9ca3af;
  box-shadow: 0 0 0 4px rgba(17, 24, 39, 0.05);
}

.form-field textarea {
  resize: vertical;
  min-height: 110px;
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
  margin-top: 0.5rem;
}

.primary-btn,
.secondary-btn {
  height: 42px;
  padding: 0 1.1rem;
  border-radius: 999px;
  font-size: 0.92rem;
  font-weight: 600;
  cursor: pointer;
}

.primary-btn {
  border: none;
  background: #111827;
  color: #ffffff;
}

.primary-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.secondary-btn {
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #111827;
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

  .actions {
    width: 100%;
  }

  .action-btn {
    flex: 1;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-direction: column;
  }

  .primary-btn,
  .secondary-btn {
    width: 100%;
  }
}
</style>
