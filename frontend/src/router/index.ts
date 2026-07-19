import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import PublicLayout from '@/layout/PublicLayout.vue'
import AdminLayout from '@/layout/AdminLayout.vue'
import LoginView from '@/views/auth/LoginView.vue'
import RegisterView from '@/views/auth/RegisterView.vue'
import HomeView from '@/views/public/HomeView.vue'
import ResourceListView from '@/views/public/ResourceListView.vue'
import ResourceDetailView from '@/views/public/ResourceDetailView.vue'
import RouteListView from '@/views/public/RouteListView.vue'
import RouteDetailView from '@/views/public/RouteDetailView.vue'
import RouteRecommendView from '@/views/public/RouteRecommendView.vue'
import KnowledgeListView from '@/views/public/KnowledgeListView.vue'
import KnowledgeDetailView from '@/views/public/KnowledgeDetailView.vue'
import KnowledgeGraphView from '@/views/public/KnowledgeGraphView.vue'
import AiChatView from '@/views/public/AiChatView.vue'
import SearchView from '@/views/public/SearchView.vue'
import ProfileView from '@/views/public/ProfileView.vue'
import DashboardView from '@/views/admin/DashboardView.vue'
import UserManageView from '@/views/admin/UserManageView.vue'
import CategoryManageView from '@/views/admin/CategoryManageView.vue'
import ResourceTypeManageView from '@/views/admin/ResourceTypeManageView.vue'
import CarouselManageView from '@/views/admin/CarouselManageView.vue'
import NoticeManageView from '@/views/admin/NoticeManageView.vue'
import ResourceManageView from '@/views/admin/ResourceManageView.vue'
import RouteManageView from '@/views/admin/RouteManageView.vue'
import KnowledgeManageView from '@/views/admin/KnowledgeManageView.vue'
import KnowledgeRelationManageView from '@/views/admin/KnowledgeRelationManageView.vue'
import KnowledgeGraphManageView from '@/views/admin/KnowledgeGraphManageView.vue'
import AiChatLogView from '@/views/admin/AiChatLogView.vue'
import AdminProfileView from '@/views/admin/AdminProfileView.vue'
import ForbiddenView from '@/views/error/ForbiddenView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },
    { path: '/403', component: ForbiddenView },
    {
      path: '/',
      component: PublicLayout,
      children: [
        { path: '', name: 'home', component: HomeView },
        { path: 'resources', component: ResourceListView },
        { path: 'resources/:id', component: ResourceDetailView },
        { path: 'routes', component: RouteListView },
        { path: 'routes/:id', component: RouteDetailView },
        { path: 'recommend', component: RouteRecommendView },
        { path: 'knowledge', component: KnowledgeListView },
        { path: 'knowledge/:id', component: KnowledgeDetailView },
        { path: 'knowledge-graph', component: KnowledgeGraphView },
        { path: 'ai', component: AiChatView },
        { path: 'search', component: SearchView },
        { path: 'profile', component: ProfileView, meta: { requiresAuth: true } }
      ]
    },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        { path: '', component: DashboardView },
        { path: 'users', component: UserManageView },
        { path: 'categories', component: CategoryManageView },
        { path: 'resource-types', component: ResourceTypeManageView },
        { path: 'carousels', component: CarouselManageView },
        { path: 'notices', component: NoticeManageView },
        { path: 'resources', component: ResourceManageView },
        { path: 'routes', component: RouteManageView },
        { path: 'knowledge', component: KnowledgeManageView },
        { path: 'knowledge-relations', component: KnowledgeRelationManageView },
        { path: 'knowledge-graph', component: KnowledgeGraphManageView },
        { path: 'ai-chat-logs', component: AiChatLogView },
        { path: 'profile', component: AdminProfileView }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.token) {
    return `/login?redirect=${encodeURIComponent(to.fullPath)}`
  }
  if (to.meta.requiresAdmin && auth.role !== 'ADMIN') {
    return '/403'
  }
  if ((to.path === '/login' || to.path === '/register') && auth.token) {
    return auth.role === 'ADMIN' ? '/admin' : '/'
  }
})

export default router
