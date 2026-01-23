<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="店铺" subtitle="看看有什么店铺">
        <template #actions>
          <div class="flex items-center space-x-4">
            <div class="relative">
              <input
                type="text"
                v-model="searchQuery"
                placeholder="搜索店铺..."
                class="pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
              />
              <MagnifyingGlassIcon class="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
            </div>
          </div>
        </template>
      </PageHeader>

      <main class="p-6">
        <!-- 店铺网格 -->
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div 
            v-for="store in filteredStores" 
            :key="store.storeId"
            class="bg-white rounded-lg shadow hover:shadow-md transition-shadow cursor-pointer"
            @click="goToService(store.storeId)"
          >
            <div class="p-6">
              <div class="flex items-center space-x-4 mb-4">
                <div class="w-16 h-16 bg-gray-200 rounded-lg flex items-center justify-center overflow-hidden">
                  <img 
                    v-if="store.avatarUrl"
                    :src="store.avatarUrl"
                    class="w-full h-full object-cover"
                    alt="店铺头像"
                  />
                  <BuildingStorefrontIcon v-else class="w-8 h-8 text-gray-400" />
                </div>
              </div>
              <div class="flex-1">
                  <h3 class="font-semibold text-gray-900 text-lg">{{ store.storeName }}</h3>

                </div>
              <div class="flex items-center justify-between mb-4">
                <div class="flex items-center">
                  <span class="text-yellow-400">★</span>
                  <p class="text-sm text-gray-600">{{ store.storeAddress }}</p>
                </div>
              </div> 
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="filteredStores.length === 0" class="text-center py-12">
          <BuildingStorefrontIcon class="w-16 h-16 text-gray-300 mx-auto mb-4" />
          <p class="text-gray-500 text-lg">暂无店铺信息</p>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { BuildingStorefrontIcon, MagnifyingGlassIcon } from '@heroicons/vue/24/outline'
import Sidebar from '../components/Sidebar.vue'
import PageHeader from '../components/PageHeader.vue'
import api from '../utils/api'

const router = useRouter()
const stores = ref([])
const searchQuery = ref('')
const storeAvatars = ref({}) // 存储店铺头像的Map

// 获取店铺头像
const getStoreAvatar = async (storeId) => {
  if (storeAvatars.value[storeId]) return storeAvatars.value[storeId]
  
  try {
    const response = await api.get(`/store/avatar/get/${storeId}`)
    if (response.code) {
      storeAvatars.value[storeId] = response.data
      return response.data
    }
  } catch (error) {
    console.error('获取店铺头像失败:', error)
  }
  return null
}

onMounted(async () => {
  try {
    const response = await api.get('/store/getAll')
    // 获取所有店铺的头像
    const storesWithAvatars = await Promise.all(response.data.map(async store => {
      const avatarUrl = await getStoreAvatar(store.storeId)
      return {
        ...store,
        avatarUrl
      }
    }))
    stores.value = storesWithAvatars
  } catch (error) {
    console.error('Failed to load stores:', error)
  }
})

const filteredStores = computed(() => {
  return stores.value.filter(store => 
    store.storeName.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
    store.storeAddress.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

const goToService = (storeId) => {
  router.push(`/service?store=${storeId}`)
}
</script>
