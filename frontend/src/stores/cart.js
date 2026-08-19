import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useAuthStore } from './auth'
import apiClient from '../api/client'

export const useCartStore = defineStore('cart', () => {
  const authStore = useAuthStore()
  const cartData = ref(null) // Stores full cart response: { id, items: [...] }

  //The frontend is looking for "items" but the backend returns "cartItems", so we need to modify
  //The statement underneath to return cartData.value?.cartItems instead of cartData.value?.items
  const items = computed(() => cartData.value?.cartItems || [])
  const cartId = computed(() => cartData.value?.id)
  const itemCount = computed(() => items.value.length)

  /**
   * Fetch cart from backend for the current user
   */
  const fetchCart = async () => {
    if (!authStore.user?.id) {
      console.warn('No authenticated user to fetch cart for')
      return
    }

    try {
      const response = await apiClient.get(`/customers/${authStore.user.id}/cart`)
      cartData.value = response.data
      return response.data
    } catch (error) {
      console.error('Failed to fetch cart:', error)
      throw error
    }
  }

  /**
   * Add item to cart at the backend
   * @param {number} productId - ID of the product to add
   * @param {number} quantity - Quantity to add (default 1)
   */
  const addItem = async (productId, quantity = 1) => {
    if (!authStore.user?.id) {
      throw new Error('No authenticated user')
    }

    try {
      const response = await apiClient.post(`/customers/${authStore.user.id}/cart/items`, {
        productId,
        quantity,
      })
      cartData.value = response.data
      return response.data
    } catch (error) {
      console.error('Failed to add item to cart:', error)
      throw error
    }
  }

  /**
   * Remove a specific cart item by its ID
   * @param {number} itemId - ID of the cart item to remove
   */
  const removeItem = async (itemId) => {
    if (!authStore.user?.id) {
      throw new Error('No authenticated user')
    }

    try {
      const response = await apiClient.delete(
        `/customers/${authStore.user.id}/cart/items/${itemId}`,
      )
      cartData.value = response.data
      return response.data
    } catch (error) {
      console.error('Failed to remove item from cart:', error)
      throw error
    }
  }

  /**
   * Update quantity of a cart item
   * @param {number} itemId - ID of the cart item
   * @param {number} quantity - New quantity
   */
  const updateQuantity = async (itemId, quantity) => {
    if (!authStore.user?.id) {
      throw new Error('No authenticated user')
    }

    try {
      const response = await apiClient.patch(
        `/customers/${authStore.user.id}/cart/items/${itemId}`,
        {
          quantity,
        },
      )
      cartData.value = response.data
      return response.data
    } catch (error) {
      console.error('Failed to update cart item quantity:', error)
      throw error
    }
  }

  /**
   * Clear all items from the cart
   */
  const clearCart = async () => {
    if (!authStore.user?.id) {
      throw new Error('No authenticated user')
    }

    try {
      const response = await apiClient.delete(`/customers/${authStore.user.id}/cart/items`)
      cartData.value = response.data
      return response.data
    } catch (error) {
      console.error('Failed to clear cart:', error)
      throw error
    }
  }

  return {
    cartData,
    items,
    cartId,
    itemCount,
    fetchCart,
    addItem,
    removeItem,
    updateQuantity,
    clearCart,
  }
})
