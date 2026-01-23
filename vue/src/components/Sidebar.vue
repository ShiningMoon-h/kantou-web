<template>
  <div class="w-64 bg-white shadow-lg h-screen fixed left-0 top-0 z-10">
    <!-- Logo区域 -->
    <div class="p-6 border-b border-gray-200">
      <div class="flex items-center space-x-3">
        <div class="w-10 h-10 bg-primary-600 rounded-lg flex items-center justify-center">
          <ScissorsIcon class="w-6 h-6 text-white" />
        </div>
        <div>
          <h1 class="text-lg font-bold text-gray-900">智剪</h1>
          <p class="text-sm text-gray-500">管理系统</p>
        </div>
      </div>
    </div>

    <!-- 用户信息 -->
    <div class="p-4 border-b border-gray-200">
      <div class="flex items-center space-x-3">
        <div class="w-10 h-10 bg-gray-300 rounded-full flex items-center justify-center overflow-hidden">
          <img 
            v-if="avatarUrl"
            :src="avatarUrl"
            class="w-full h-full object-cover"
            alt="用户头像"
          />
          <UserIcon v-else class="w-6 h-6 text-gray-600" />
        </div>
        <div>
          <p class="font-medium text-gray-900">{{ authStore.user?.userName }}</p>
          <p class="text-sm text-gray-500">{{ getUserTypeText(authStore.user?.type) }}</p>
        </div>
      </div>
    </div>

    <!-- 导航菜单 -->
    <nav class="p-4">
      <ul class="space-y-2">
        <li v-for="item in menuItems" :key="item.name">
          <router-link
            :to="item.path"
            class="flex items-center space-x-3 px-3 py-2 rounded-lg text-gray-700 hover:bg-gray-100 transition-colors"
            :class="{ 'bg-primary-50 text-primary-700 border-r-2 border-primary-600': $route.path === item.path }"
          >
            <component :is="item.icon" class="w-5 h-5" />
            <span>{{ item.label }}</span>
          </router-link>
        </li>
      </ul>
    </nav>

    <!-- 退出按钮 -->
    <div class="absolute bottom-4 left-4 right-4">
      <button
        @click="handleLogout"
        class="w-full flex items-center space-x-3 px-3 py-2 rounded-lg text-gray-700 hover:bg-red-50 hover:text-red-600 transition-colors"
      >
        <ArrowRightOnRectangleIcon class="w-5 h-5" />
        <span>退出登录</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import api from '../utils/api'
import {
  HomeIcon,
  BuildingStorefrontIcon,
  WrenchScrewdriverIcon,
  ChatBubbleLeftRightIcon,
  UserIcon,
  UsersIcon,
  CogIcon,
  ClipboardDocumentListIcon,
  ScissorsIcon,
  ArrowRightOnRectangleIcon
} from '@heroicons/vue/24/outline'

const authStore = useAuthStore()
const router = useRouter()
const avatarUrl = ref('')
const props = defineProps({
  show: Boolean,
  userName: String,
})
onMounted(async () => {
  try {
    const type = authStore.user.type==2?'user':'emp'
    const response = await api.get(`/${type}/avatar/get/${authStore.user.userId}`)
    if (response.code) {
      avatarUrl.value = response.data
    }
  } catch (error) {
    console.error('获取头像失败:', error)
  }
})

const getUserTypeText = (type) => {
  const types = { 0: '老板', 1: '员工', 2: '用户' }
  return types[type] || '未知'
}

const menuItems = computed(() => {
  const userTypeVal = authStore.user?.type
  
  if (userTypeVal === 0) { // 老板
    return [
      { name: 'dashboard', path: '/emp', label: '管理中心', icon: HomeIcon },
      { name: 'stores', path: '/boss/store', label: '店铺管理', icon: BuildingStorefrontIcon },
      { name: 'services', path: '/boss/service', label: '服务管理', icon: WrenchScrewdriverIcon },
      { name: 'employees', path: '/boss/employee', label: '员工管理', icon: UsersIcon },
      { name: 'members', path: '/boss/member', label: '会员管理', icon: UserIcon },
      { name: 'orders', path: '/emp/order', label: '订单管理', icon: ClipboardDocumentListIcon },
      { name: 'comments', path: '/emp/comment', label: '评论管理', icon: ChatBubbleLeftRightIcon },
      { name: 'my', path: '/my', label: '个人中心', icon: UserIcon },
    ]
  } else if (userTypeVal === 1) { // 员工
    return [
      { name: 'home', path: '/emp', label: '工作台', icon: HomeIcon },
      { name: 'service', path: '/emp/order', label: '订单管理', icon: WrenchScrewdriverIcon },
      { name: 'comments', path: '/emp/comment', label: '评论管理', icon: ChatBubbleLeftRightIcon },
      { name: 'my', path: '/my', label: '个人中心', icon: UserIcon },
    ]
  } else { // 用户
    return [
      { name: 'home', path: '/home', label: '首页', icon: HomeIcon },
      { name: 'store', path: '/store', label: '店铺', icon: BuildingStorefrontIcon },
      { name: 'service', path: '/service', label: '预约', icon: WrenchScrewdriverIcon },
      { name: 'comment', path: '/comment', label: '评论', icon: ChatBubbleLeftRightIcon },
      { name: 'my', path: '/my', label: '我的', icon: UserIcon },
    ]
  }
})

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}
</script>
