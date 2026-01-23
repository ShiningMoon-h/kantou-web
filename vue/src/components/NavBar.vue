<template>
  <nav class="navbar">
    <div class="flex justify-around w-full">
      <router-link 
        v-for="item in navItems" 
        :key="item.name"
        :to="item.path"
        class="navbar-item"
        :class="{ active: $route.path === item.path }"
      >
        <component :is="item.icon" class="w-5 h-5 mb-1" />
        <span>{{ item.label }}</span>
      </router-link>
    </div>
  </nav>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { 
  HomeIcon, 
  BuildingStorefrontIcon, 
  WrenchScrewdriverIcon, 
  ChatBubbleLeftRightIcon, 
  UserIcon 
} from '@heroicons/vue/24/outline'

const authStore = useAuthStore()

const navItems = ref([])

const updateNavItems = () => {
  const baseItems = [
    { name: 'home', path: '/home', label: '主页', icon: HomeIcon },
    { name: 'store', path: '/store', label: '店铺', icon: BuildingStorefrontIcon },
    { name: 'service', path: '/service', label: '服务', icon: WrenchScrewdriverIcon },
    { name: 'comment', path: '/comment', label: '评论', icon: ChatBubbleLeftRightIcon },
    { name: 'my', path: '/my', label: '我的', icon: UserIcon }
  ]

  if (authStore.user?.type === 0) {
    navItems.value = [
      { name: 'boss', path: '/boss', label: '管理', icon: HomeIcon },
      ...baseItems.slice(1)
    ]
  } else {
    navItems.value = baseItems
  }
}

updateNavItems()

</script>
