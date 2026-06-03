import { createRouter, createWebHistory } from 'vue-router'

import ChatView from '../views/ChatView.vue'
import RecommendView from '../views/RecommendView.vue'
import SearchView from '../views/SearchView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/search' },
    { path: '/search', name: 'search', component: SearchView },
    { path: '/recommend', name: 'recommend', component: RecommendView },
    { path: '/chat', name: 'chat', component: ChatView }
  ]
})

export default router
