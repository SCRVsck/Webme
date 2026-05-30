import { createRouter, createWebHistory } from "vue-router"
import { useAuthStore } from "../stores/auth"

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/login", name: "login", component: () => import("../views/LoginView.vue"), meta: { requiresGuest: true } },
    { path: "/register", name: "register", component: () => import("../views/RegisterView.vue"), meta: { requiresGuest: true } },
    { path: "/chat", name: "chat", component: () => import("../views/ChatView.vue"), meta: { requiresAuth: true } },
    { path: "/contacts", name: "contacts", component: () => import("../views/ContactsView.vue"), meta: { requiresAuth: true } },
    { path: "/moments", name: "moments", component: () => import("../views/MomentsView.vue"), meta: { requiresAuth: true } },
    { path: "/profile/:id", name: "profile", component: () => import("../views/ProfileView.vue"), meta: { requiresAuth: true } },
    { path: "/settings", name: "settings", component: () => import("../views/SettingsView.vue"), meta: { requiresAuth: true } },
    { path: "/call/:id", name: "call", component: () => import("../views/CallView.vue"), meta: { requiresAuth: true } },
    { path: "/search", name: "search", component: () => import("../views/SearchView.vue"), meta: { requiresAuth: true } },
    { path: "/admin", name: "admin", component: () => import("../views/AdminView.vue"), meta: { requiresAuth: true, requiresAdmin: true } },
    { path: "/", redirect: "/chat" },
    { path: "/:pathMatch(.*)*", redirect: "/login" },
  ],
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) return "/login"
  if (to.meta.requiresGuest && auth.isAuthenticated) return "/chat"
  if (to.meta.requiresAdmin && !auth.isAdmin) return "/chat"
})

export default router
