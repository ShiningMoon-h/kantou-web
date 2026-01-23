<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="服务管理" subtitle="管理所有服务项目和价格">
        <template #actions>
          <button
            @click="showAddModal = true"
            class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
          >
            添加服务
          </button>
        </template>
      </PageHeader>

      <main class="p-6">
        <div class="bg-white rounded-lg shadow">
          <div class="p-6">
            <!-- 搜索 -->
            <div class="flex items-center justify-between mb-6">
              <div class="relative">
                <input
                  type="text"
                  v-model="searchQuery"
                  placeholder="搜索服务..."
                  class="pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                />
                <MagnifyingGlassIcon class="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
              </div>
            </div>

            <!-- 服务表格 -->
            <div class="overflow-x-auto">
              <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-gray-50">
                  <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      服务信息
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      价格
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      时长
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      操作
                    </th>
                  </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                  <tr v-for="service in filteredServices" :key="service.serveId">
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="flex items-center">
                        <div class="w-10 h-10 bg-primary-100 rounded-lg flex items-center justify-center flex-shrink-0">
                          <WrenchScrewdriverIcon class="w-5 h-5 text-primary-600" /> <!-- ==================服务图标================== -->
                        </div>
                        <div class="ml-4">
                          <div class="text-sm font-medium text-gray-900">{{ service.serveName }}</div>
                        </div>
                      </div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="text-sm font-medium text-gray-900">¥{{ service.servePrice }}</div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="text-sm text-gray-900">{{ service.serveTime }}分钟</div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium space-x-2">
                      <button
                        @click="showEditModal=true;serviceForm=service"
                        class="text-primary-600 hover:text-primary-900"
                      >
                        编辑
                      </button>
                      <button
                        @click="deleteService(service.serveId)"
                        class="text-red-600 hover:text-red-900"
                      >
                        删除
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </main>

      <!-- 添加/编辑服务模态框 -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showAddModal ? '添加服务' : '编辑服务' }}
            </h3>
            <form class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">服务名称</label>
                <input
                  type="text"
                  v-model="serviceForm.serveName"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
              <div class="grid grid-cols-2 gap-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">价格（元）</label>
                  <input
                    type="number"
                    v-model="serviceForm.servePrice"
                    required
                    min="0"
                    step="0.01"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">时长（分钟）</label>
                  <input
                    type="number"
                    v-model="serviceForm.serveTime"
                    required
                    min="1"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </div>
              </div>
              <div class="flex justify-end space-x-3 pt-4">
                <button
                  type="button"
                  @click="closeModal"
                  class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
                >
                  取消
                </button>
                <button
                  type="submit"
                  @click="showAddModal?addService():editService()"
                  class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
                >
                  保存
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { MagnifyingGlassIcon, WrenchScrewdriverIcon } from '@heroicons/vue/24/outline'
import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'
import { useAuthStore } from '../../stores/auth'

const services = ref([])
const searchQuery = ref('')
const showAddModal = ref(false)
const showEditModal = ref(false)
const authStore = useAuthStore()
const storeId=authStore.user.storeId

const serviceForm = ref({
  storeId: storeId,
  serveName: '',
  servePrice: 0,
  serveTime: 30
})

const filteredServices = computed(() => {
  let filtered = services.value
  if (searchQuery.value) {
    filtered = filtered.filter(service => 
      service.serveName.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }
  return filtered
})
const addService = async () => {
  try {
    const response = await api.post('/store/addServe', serviceForm.value)
    showAddModal.value = false
    if(response.code === 1)
    {
      loadServices()
    }
    else
    {
      console.error('Failed to add service:', response.msg)
    }
  } catch (error) {
    console.error('Add service error:', error)
  }
}

const editService = async () => {
  try {
    const response = await api.put('/store/updateServe', serviceForm.value)
    showEditModal.value = false
    if(response.code === 1)
    {
      loadServices()
    }
    else
    {
      console.error('Failed to edit service:', response.msg)
    }
  } catch (error) {
    console.error('Edit service error:', error)
  }
}

const toggleServiceStatus = async (service) => {
  try {
    await api.put(`/services/${service.id}/toggle`)
    service.isActive = !service.isActive
  } catch (error) {
    console.error('Failed to toggle service status:', error)
  }
}

const deleteService = async (serviceId) => {
  if (confirm('确定要删除这个服务吗？')) {
    try {
      const delInfo=ref({
        storeId: storeId,
        serveId: serviceId
      })
      const response = await api.delete(`/store/deleteServe`, delInfo.value)
      if(response.code === 1)
      {
        loadServices()
      }
      else
      {
        console.error('Failed to delete service:', response.msg)
      }
    } catch (error) {
      console.error('Failed to delete service:', error)
    }
  }
}

const closeModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  serviceForm.value = {
    id: null,
    name: '',
    description: '',
    price: 0,
    duration: 30
  }
}
const loadServices = async () => {
  try {
    const servicesRes = await api.get(`/store/getServe/${storeId}`)
    if(servicesRes.code === 1)
    {
      services.value = servicesRes.data
    }
    else
    {
      console.error('Failed to load services:', servicesRes.msg)
    }
  } catch (error) {
    console.error('Load services error', error)
  }
}
onMounted(loadServices)
</script>
