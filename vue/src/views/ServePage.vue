<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="服务预约" subtitle="预约你的新发型吧" />

      <main class="p-6">
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <!-- 左侧：店铺和服务选择 -->
          <div class="lg:col-span-2 space-y-6">
            <!-- 店铺选择 -->
            <div class="bg-white rounded-lg shadow p-6">
              <h3 class="text-lg font-medium text-gray-900 mb-4">选择店铺</h3>
              <select v-model="selectedStore" class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500" @change="loadStoreData">
                <option value="">请选择店铺</option>
                <option v-for="store in stores" :key="store.storeId" :value="store.storeId">
                  {{ store.storeName }}
                </option>
              </select>
            </div>

            <!-- 店铺信息 -->
            <div v-if="currentStore" class="bg-white rounded-lg shadow p-6">
              <h3 class="text-lg font-medium text-gray-900 mb-4">店铺信息</h3>
              <div class="flex items-center space-x-4">
                <div class="w-16 h-16 bg-gray-200 rounded-lg flex items-center justify-center overflow-hidden">
                  <img 
                    v-if="currentStore.avatarUrl"
                    :src="currentStore.avatarUrl"
                    class="w-full h-full object-cover"
                    alt="店铺头像"
                  />
                  <BuildingStorefrontIcon v-else class="w-8 h-8 text-gray-400" />
                </div>
                <div>
                  <h4 class="font-semibold text-gray-900">{{ currentStore.storeName }}</h4>
                  <div class="flex items-center mt-1">
                    <span class="text-yellow-400">★</span>
                    <p class="text-sm text-gray-600">{{ currentStore.storeAddress }}</p>
                  </div>
                </div>
              </div>
            </div>
            <div class="bg-white rounded-lg shadow p-6 flex">
            <!-- 服务选择 -->
              <div v-if="currentStore" class="bg-white rounded-lg shadow p-6 w-1/2">
                <h3 class="text-lg font-medium text-gray-900 mb-4">选择服务</h3>
                <div class="space-y-3">
                  <label 
                    v-for="service in services" 
                    :key="service.serveId"
                    class="flex items-center p-4 border rounded cursor-pointer hover:bg-gray-50 transition-colors"
                    :class="{ 'border-primary-500 bg-primary-50': selectedService.serveId === service.serveId }"
                  >
                    <input
                      type="radio"
                      :value="service"
                      v-model="selectedService"
                      class="h-4 w-4 text-primary-600 focus:ring-primary-500 border-gray-300 rounded"
                      @change="loadEmployees"
                    />
                    <div class="ml-4 flex-1">
                      <div class="flex justify-between items-center">
                        <span class="font-medium">{{ service.serveName }}</span>
                        <span class="text-primary-600 font-semibold">¥{{ service.servePrice }}</span>
                      </div>
                      <p class="text-sm text-gray-500">{{ service.serveTime }}分钟</p>
                    </div>
                  </label>
                </div>
              </div>

              <!-- 日期选择 -->
              <div v-if="currentStore" class="bg-white rounded-lg shadow p-6 w-1/2">
                <h3 class="text-lg font-medium text-gray-900 mb-4">选择日期</h3>
                <div class="flex items-center space-x-4">
                  <input
                    type="date"
                    v-model="selectedDate"
                    :min="today"
                    class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                    @change="loadEmployees"
                  />
                </div>
              </div>
            </div>

            <!-- 理发师选择 -->
            <div v-if="employees.length > 0" class="bg-white rounded-lg shadow p-6">
              <h3 class="text-lg font-medium text-gray-900 mb-4">选择理发师</h3>
              <div class="grid grid-cols-2 md:grid-cols-3 gap-4">
                <label 
                  v-for="employee in employees" 
                  :key="employee.workId"
                  class="flex flex-col items-center p-4 border rounded-lg cursor-pointer hover:bg-gray-50 transition-colors"
                  :class="{ 'border-primary-500 bg-primary-50': selectedEmployee.workId === employee.workId }"
                >
                  <input
                    type="radio"
                    :value="employee"
                    v-model="selectedEmployee"
                    class="sr-only"
                    @change="loadAvailableTimes"
                  />
                  <div class="w-16 h-16 bg-gray-200 rounded-full mb-3 overflow-hidden">
                    <img 
                      v-if="employee.avatarUrl"
                      :src="employee.avatarUrl"
                      class="w-full h-full object-cover"
                      alt="员工头像"
                    />
                    <UserIcon v-else class="w-8 h-8 text-gray-400" />
                  </div>
                  <span class="font-medium text-center">{{ employee.workName }}</span>
                  <span class="text-sm text-gray-500">{{ employee.workGender === 'm' ? '男' : '女' }}</span>
                </label>
              </div>
            </div>
          </div>

          <!-- 右侧：预约信息 -->
          <div class="space-y-6">
            <!-- 预约时间 -->
            <div v-if="selectedEmployee" class="bg-white rounded-lg shadow p-6">
              <h3 class="text-lg font-medium text-gray-900 mb-4">选择时间</h3>
              <div class="time-selection">
                <div class="flex flex-wrap gap-3 mt-3">
                  <label 
                    v-for="time in realTimes" 
                    :key="time.time"
                    class="relative flex items-center justify-center cursor-pointer w-24 h-12 mx-1 my-1 rounded-lg border-2 transition-all duration-200"
                    :class="{
                      'border-blue-500 bg-blue-100 text-blue-700': selectedTime === time.time,
                      'border-gray-200 hover:border-blue-300 hover:bg-blue-50': selectedTime !== time.time && time.available,
                      'border-gray-100 bg-gray-50 text-gray-400 hover:cursor-not-allowed': !time.available
                    }"
                  >
                    <input
                      type="radio"
                      :value="time.time"
                      v-model="selectedTime"
                      :disabled="!time.available"
                      class="absolute opacity-0 w-0 h-0"
                    >
                    <span class="font-medium text-sm">{{ time.time }}</span>
                  </label>

                </div>
              </div>
            </div>

            <!-- 预约总结 -->
            <div v-if="canBook" class="bg-white rounded-lg shadow p-6">
              <h3 class="text-lg font-medium text-gray-900 mb-4">预约信息</h3>
              <div class="space-y-3 text-sm">
                <div class="flex justify-between">
                  <span class="text-gray-600">店铺：</span>
                  <span>{{ currentStore?.storeName }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">服务：</span>
                  <span>{{ selectedService?.serveName }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">理发师：</span>
                  <span>{{ selectedEmployee?.workName }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">时间：</span>
                  <span>{{ selectedDate }} {{ selectedTime }}</span>
                </div>
                <div class="flex justify-between border-t pt-3">
                  <span class="font-medium">价格：</span>
                  <span class="text-primary-600 font-semibold text-lg">¥{{ totalPrice }}</span>
                </div>
              </div>

              <div class="mt-6 space-y-3">
                <button
                  @click="bookService"
                  :disabled="booking"
                  class="w-full px-4 py-3 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                >
                  {{ booking ? '预约中...' : '确定预约' }}
                </button>
                <button
                  @click="resetForm"
                  class="w-full px-4 py-3 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50 transition-colors"
                >
                  重置
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { BuildingStorefrontIcon, UserIcon } from '@heroicons/vue/24/outline'
import Sidebar from '../components/Sidebar.vue'
import PageHeader from '../components/PageHeader.vue'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const authStore = useAuthStore()

const stores = ref([])
const selectedStore = ref('')
const currentStore = ref(null)
const services = ref([])
const employees = ref([])
const selectedService = ref('')
const selectedEmployee = ref('')
const selectedDate = ref('')
const selectedTime = ref('')
const booking = ref(false)
const today = new Date().toISOString().split('T')[0]
const employeeAvatars = ref({}) // 存储员工头像的Map
const storeAvatars = ref({}) // 存储店铺头像的Map

const selectedServiceNames = computed(() => {
  const sel_serve=services.value.find(s=>s.serveId === selectedService.value  )
  return sel_serve?.serveName
})

const selectedEmployeeName = computed(() => {
  const emp = employees.value.find(e => e.workId === selectedEmployee.value)
  return emp?.workName || ''
})

const totalPrice = computed(() => {
  const sel_serve=services.value.find(s=>s.serveId === selectedService.value.serveId)
  return sel_serve?.servePrice ||0
})

const canBook = computed(() => {
  return selectedStore.value && 
         selectedService.value && 
         selectedEmployee.value && 
         selectedDate.value && 
         selectedTime.value
})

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

// 获取员工头像
const getEmployeeAvatar = async (workId) => {
  if (employeeAvatars.value[workId]) return employeeAvatars.value[workId]
  
  try {
    const response = await api.get(`/emp/avatar/get/${workId}`)
    if (response.code) {
      employeeAvatars.value[workId] = response.data
      return response.data
    }
  } catch (error) {
    console.error('获取员工头像失败:', error)
  }
  return null
}

const loadStoreData = async () => {
  if (!selectedStore.value) return
  try {
    const [storeRes, servicesRes] = await Promise.all([
      api.get(`/store/getStore/${selectedStore.value}`),
      api.get(`/store/getServe/${selectedStore.value}`)
    ])
    
    // 获取店铺头像
    const avatarUrl = await getStoreAvatar(selectedStore.value)
    currentStore.value = {
      ...storeRes.data,
      avatarUrl
    }
    services.value = servicesRes.data
  } catch (error) {
    console.error('Failed to load store data:', error)
  }
}

const loadEmployees = async () => {
  if (!selectedStore.value || !selectedService.value || !selectedDate.value) return
  
  try {
    const response = await api.get('/emp/get', {
        storeId: selectedStore.value,
        serveId: selectedService.value.serveId,
        date: selectedDate.value
    })
    
    if (response.code === 1) {
      // 获取所有员工的头像
      const employeesWithAvatars = await Promise.all(response.data.map(async employee => {
        const avatarUrl = await getEmployeeAvatar(employee.workId)
        return {
          ...employee,
          avatarUrl
        }
      }))
      employees.value = employeesWithAvatars
    } else {
      alert('获取理发师信息失败：' + response.msg)
    }
  } catch (error) {
    console.error('Failed to load employees:', error)
    alert('获取理发师信息失败，请重试')
  }
}
//=============获取可用时间数组==================
const realTimes=ref([])
const loadAvailableTimes = () => {
  const times = []//{'12:00':true},...
  const startHour = 8;
  const endHour = 22;

  for (let hour = startHour; hour <= endHour; hour++) {
    times.push({time:`${hour.toString().padStart(2, '0')}:00`,available:true});
    times.push({time:`${hour.toString().padStart(2, '0')}:30`,available:true});
  }

  // 禁用时间段
  if (selectedEmployee && selectedEmployee.value.busyTimeList) {
    times.forEach(time=>{
      const theTime=new Date(`${selectedDate.value} ${time.time}:00`)
      const buzyTime=selectedEmployee.value.busyTimeList
      buzyTime.forEach(buzy=>{
        buzy.beginTime=new Date(`${buzy.beginTime}`)
        buzy.endTime=new Date(`${buzy.endTime}`)
      }) 
      time.available=!buzyTime.some(buzy=>{
        return buzy.beginTime <=theTime && buzy.endTime>=theTime
      })
    })
  }
  else {
    times.forEach(time=>{
      time.available=false
    })
  }
  realTimes.value=times
  console.log(realTimes.value)
}

const bookService = async () => {
  if (!canBook.value) return
  
  booking.value = true
  try {
    const bookingData = {
      storeId: selectedStore.value,
      userId: authStore.user.userId,
      serveId: selectedService.value.serveId,
      workId: selectedEmployee.value.workId,
      orderPrice: totalPrice.value,
      beginTime: `${selectedDate.value} ${selectedTime.value}`
    }
    
    const response = await api.post('/user/addOrd', bookingData)
    
    if (response.code === 1) {
      alert('预约成功！')
      resetForm()
    } else {
      alert('预约失败：' + response.msg)
    }
  } catch (error) {
    console.error('Booking failed:', error)
    alert('预约失败，请重试')
  } finally {
    booking.value = false
  }
}

const resetForm = () => {
  selectedService.value = ''
  selectedEmployee.value = ''
  selectedDate.value = ''
  selectedTime.value = ''
  employees.value = []
}

watch(selectedService, () => {
  selectedEmployee.value = ''
  selectedTime.value = ''
  employees.value = []
})

onMounted(async () => {
  try {
    const response = await api.get('/store/getAll')
    stores.value = response.data
    
    if (route.query.store) {
      selectedStore.value = route.query.store
      await loadStoreData()
    }
  } catch (error) {
    console.error('Failed to load stores:', error)
  }
})
</script>

