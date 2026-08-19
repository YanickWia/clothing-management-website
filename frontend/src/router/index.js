import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import ProductsView from '../views/ProductsView.vue'
import ManagerDashboard from '../views/ManagerDashboard.vue'
import ManagerProductsView from '../views/ManagerProductsView.vue'
import ManagerOrdersDashboard from '../views/ManagerOrdersDashboard.vue'
import ManagerEmployeesView from '../views/ManagerEmployeesView.vue'
import EmployeeDashboard from '../views/EmployeeDashboard.vue'
import EmployeeOrdersDashboard from '../views/EmployeeOrdersDashboard.vue'
import MyAccountView from '../views/MyAccountView.vue'
import CustomerOrdersView from '../views/CustomerOrdersView.vue'
import { useAuthStore } from '../stores/auth'
import ShoppingCartView from '@/views/ShoppingCartView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/customer/dashboard',
      name: 'customer-dashboard',
      component: ProductsView,
      meta: { requiresAuth: true, role: ['CUSTOMER', 'EMPLOYEE'] },
    },
    {
      path: '/manager/dashboard',
      name: 'manager-dashboard',
      component: ManagerDashboard,
      meta: { requiresAuth: true, role: 'MANAGER' },
    },
    {
      path: '/employee/dashboard',
      name: 'employee-dashboard',
      component: EmployeeDashboard,
      meta: { requiresAuth: true, role: 'EMPLOYEE' },
    },
    {
      path: '/manager/products',
      name: 'manager-products',
      component: ManagerProductsView,
      meta: { requiresAuth: true, role: 'MANAGER' },
    },
    {
      path: '/manager/orders',
      name: 'manager-orders',
      component: ManagerOrdersDashboard,
      meta: { requiresAuth: true, role: 'MANAGER' },
    },
    {
      path: '/manager/employees',
      name: 'manager-employees',
      component: ManagerEmployeesView,
      meta: { requiresAuth: true, role: 'MANAGER' },
    },
    {
      path: '/employee/orders',
      name: 'employee-orders',
      component: EmployeeOrdersDashboard,
      meta: { requiresAuth: true, role: 'EMPLOYEE' },
    },
    {
      path: '/customer/account',
      name: 'my-account',
      component: MyAccountView,
      meta: { requiresAuth: true, role: ['CUSTOMER', 'EMPLOYEE', 'MANAGER'] },
    },
      //Add router identifier for customer orders page
    {
      path: '/customer/orders',
      name: 'customer-orders',
      component: CustomerOrdersView,
      meta: { requiresAuth: true, role: 'CUSTOMER' },
    },

    {
      path: '/customer/cart',
      name: 'cart',
      component: ShoppingCartView,
      meta: { requiresAuth: true, role: ['CUSTOMER', 'EMPLOYEE', 'MANAGER'] },
    },
  ],
})

// Route guard to protect routes where we need to be authenticated to get in.
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth) {
    if (!authStore.isAuthenticated) {
      // If you aren't logged in, go to home rout
      next({ name: 'home' })
    } else if (to.meta.role) {
      const allowedRoles = Array.isArray(to.meta.role) ? to.meta.role : [to.meta.role]
      if (!allowedRoles.includes(authStore.userRole)) {
        // If your role doesn't allow access, go back...
        next({ name: 'home' })
        return
      }
      next()
    } else {
      // If your good, you may proceed
      next()
    }
  } else {
    next()
  }
})

export default router
