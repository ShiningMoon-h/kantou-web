import { createRouter, createWebHistory } from "vue-router"
import { useAuthStore } from "../stores/auth"

const routes = [
  {
    path: "/",
    redirect: "/login",
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
  },
  {
    path: "/home",
    name: "Home",
    component: () => import("../views/HomePage.vue"),
    meta: { requiresAuth: true, role: [0,1,2] },
  },
  {
    path: "/store",
    name: "Store",
    component: () => import("../views/StorePage.vue"),
    meta: { requiresAuth: true, role: [2] },
  },
  {
    path: "/service",
    name: "Service",
    component: () => import("../views/ServePage.vue"),
    meta: { requiresAuth: true, role: [2] },
  },
  {
    path: "/comment",
    name: "Comment",
    component: () => import("../views/CommentPage.vue"),
    meta: { requiresAuth: true, role: [2] },
  },
  {
    path: "/my",
    name: "My",
    component: () => import("../views/MyPage.vue"),
    meta: { requiresAuth: true, role: [0,1,2] },
  },
  {
    path: "/emp",
    name: "empHome",
    component: () => import("../views/emp/empHomePage.vue"),
    meta: { requiresAuth: true, role: [0,1] },
  },
  {
    path: "/boss/employee",
    name: "ManageEmployee",
    component: () => import("../views/emp/bossEmpPage.vue"),
    meta: { requiresAuth: true, role: [0] },
  },
  {
    path: "/boss/member",
    name: "ManageMember",
    component: () => import("../views/emp/bossMemPage.vue"),
    meta: { requiresAuth: true, role: [0] },
  },
  {
    path: "/boss/service",
    name: "ManageService",
    component: () => import("../views/emp/bossServePage.vue"),
    meta: { requiresAuth: true, role: [0] },
  },
  {
    path: "/boss/store",
    name: "ManageStore",
    component: () => import("../views/emp/bossStorePage.vue"),
    meta: { requiresAuth: true, role: [0] },
  },
  {
    path: "/emp/comment",
    name: "ManageComment",
    component: () => import("../views/emp/empCommentPage.vue"),
    meta: { requiresAuth: true, role: [0,1] },
  },
  {
    path: "/emp/order/:beginTime?",//？设置参数可选
    name: "ManageOrder",
    component: () => import("../views/emp/empOrdersPage.vue"),
    meta: { requiresAuth: true, role: [0,1] },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next("/login")
  } else if (to.meta.role !== undefined && !to.meta.role.includes(authStore.user?.type)) {
    console.log("用户类型错误")
    next("/home")
  } else {
    next()//允许导航
  }
})

export default router
