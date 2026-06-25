import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/customer',
      name: 'customer',
      component: () => import('../views/customer/CustomerList.vue')
    },
    {
      path: '/agent',
      name: 'agent',
      component: () => import('../views/agent/AgentWorkspace.vue')
    },
    {
      path: '/auto-fix',
      name: 'auto-fix',
      component: () => import('../views/auto-fix/AutoFixWorkspace.vue')
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('../views/settings/AiSettings.vue')
    },
    {
      path: '/phases',
      name: 'phases',
      component: () => import('../views/phases/PhaseVisualization.vue')
    }
  ]
})

export default router
