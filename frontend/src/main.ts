import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHashHistory } from 'vue-router'
import App from './App.vue'
import DashboardView from './DashboardView.vue'
import RecordsView from './RecordsView.vue'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/drawer/style/css'
import './style.css'
import './workbench.css'

const production = () => import('./production/ProductionView.vue')

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: DashboardView },
    { path: '/members', name: 'members', component: production },
    { path: '/plots', name: 'plots', component: production },
    { path: '/plans', name: 'plans', component: production },
    { path: '/batches', name: 'batches', component: RecordsView, props: { page: 'batches' } },
    { path: '/receipts', name: 'receipts', component: RecordsView, props: { page: 'receipts' } },
    { path: '/inventory', name: 'inventory', component: RecordsView, props: { page: 'inventory' } },
    { path: '/sales', name: 'sales', component: RecordsView, props: { page: 'sales' } },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

createApp(App).use(createPinia()).use(router).mount('#app')
