<template>
  <div v-if="show" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
    <div class="relative top-20 mx-auto p-5 border w-[600px] shadow-lg rounded-md bg-white">
      <div class="mt-3">
        <div class="flex justify-between items-center mb-4">
          <h3 class="text-lg font-medium text-gray-900">
            管理服务权限
          </h3>
          <button @click="close" class="text-gray-400 hover:text-gray-500">
            <span class="sr-only">关闭</span>
            <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- 服务列表 -->
        <div class="max-h-[400px] overflow-y-auto">
          <div v-for="service in services" :key="service.serveId" class="flex items-center justify-between py-3 border-b last:border-b-0">
            <div class="flex items-center space-x-3">
              <div class="w-10 h-10 bg-primary-100 rounded-lg flex items-center justify-center flex-shrink-0">
                <WrenchScrewdriverIcon class="w-5 h-5 text-primary-600" />
              </div>
              <div>
                <div class="text-sm font-medium text-gray-900">{{ service.serveName }}</div>
                <div class="text-sm text-gray-500">¥{{ service.servePrice }} · {{ service.serveTime }}分钟</div>
              </div>
            </div>
            <div class="flex items-center space-x-2">
              <span 
                class="px-2 py-1 text-xs rounded-full"
                :class="service.isAuthorized ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'"
              >
                {{ service.isAuthorized ? '已授权' : '未授权' }}
              </span>
              
              <button

                @click="addService(service.serveId)"
                class="text-primary-600 hover:text-primary-900 text-sm"
              >
                授权服务
              </button>
              <button

                @click="delService(service.serveId)"
                class="text-red-600 hover:text-red-900 text-sm"
              >
                取消授权
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
//debug: show完全没用，因为控制显示的是close的emit机制，这里的vif也不能控制mount，外面的vif才能控制子模块的mount
import { ref, onMounted } from 'vue'
import { WrenchScrewdriverIcon } from '@heroicons/vue/24/outline'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'
const authStore = useAuthStore()
const storeId=authStore.user.storeId

const props = defineProps({
  show: Boolean,
  employeeId: Number
})

const emit = defineEmits(['close'])

const services = ref([])

const loadServices = async () => {
  try {
    // TODO: 替换为实际的API接口
    console.log(props)
    const [storeServicesRes, empServicesRes] = await Promise.all([
      api.get(`/store/getServe/${storeId}`),
      api.get(`/serve/getEmpServes/${props.employeeId}`)
    ]);
    if (storeServicesRes.code == 1 && empServicesRes.code == 1) {
      const empServiceIds = new Set(
        empServicesRes.data.map(empServe => empServe.serveId)
      );
      services.value = storeServicesRes.data.map(serve => ({
      ...serve,
      isAuthorized: empServiceIds.has(serve.serveId)
    }));
    } else {
      console.error('Failed to load services:', response.msg)
    }
  } catch (error) {
    console.error('Load services error:', error)
  }
}

const addService = async (serveId) => {
  try {
    const response = await api.post('/store/manageServe/add', {
      workId : props.employeeId,
      serveId: serveId,
      storeId: storeId,
    })
    if (response.code === 1) {
      await loadServices()
    } else {
      console.error('Failed to open service:', response.msg)
    }
  } catch (error) {
    console.error('Open service error:', error)
  }
}

const delService = async (serveId) => {
  try {
    const response = await api.delete('/store/manageServe/delete', {
      workId : props.employeeId,
      serveId: serveId,
      storeId: storeId,
    })
    if (response.code === 1) {
      await loadServices()
    } else {
      console.error('Failed to close service:', response.msg)
    }
  } catch (error) {
    console.error('Close service error:', error)
  }
}

const close = () => {
  emit('close')
}

onMounted(loadServices)
</script> 
