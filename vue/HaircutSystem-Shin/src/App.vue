<template>
  <div id="app" class="min-h-screen bg-gray-50">
    <router-view />
  </div>
</template>

<script setup>
import { useAuthStore } from './stores/auth'
import { onMounted } from 'vue'

const authStore = useAuthStore()

authStore.checkAuth()

onMounted(() => {
  // authStore.checkAuth() // Moved to top level to avoid conditional hook call
})
</script>
