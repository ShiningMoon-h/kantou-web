<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="订单管理" subtitle="管理所有预约订单">
        <template #actions>
          <div class="flex items-center space-x-4">
            <select v-model="filterStatus" class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500">
              <option value="3">全部订单</option>
              <option value="1">未完成</option>
              <option value="0">已完成</option>
            </select>
            <input
              type="date"
              v-model="filterDate"

              class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            />
          </div>
        </template>
      </PageHeader>

      <main class="p-6 ">
        <!-- 统计卡片 -->
        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 mb-6 ">
          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-2 bg-blue-100 rounded-lg">
                <ClipboardDocumentListIcon class="w-6 h-6 text-blue-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">总订单</p>
                <p class="text-2xl font-bold text-gray-900">{{ orderStats.total }}</p>
              </div>
            </div>
          </div>
          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-2 bg-yellow-100 rounded-lg">
                <ClockIcon class="w-6 h-6 text-yellow-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">未完成</p>
                <p class="text-2xl font-bold text-gray-900">{{ orderStats.pending }}</p>
              </div>
            </div>
          </div>

          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-2 bg-green-100 rounded-lg">
                <CheckCircleIcon class="w-6 h-6 text-green-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">已完成</p>
                <p class="text-2xl font-bold text-gray-900">{{ orderStats.completed }}</p>
              </div>
            </div>
          </div>
          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-2 bg-purple-100 rounded-lg">
                <CurrencyDollarIcon class="w-6 h-6 text-purple-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">总金额</p>
                <p class="text-2xl font-bold text-gray-900">￥{{ totalPrice }}</p>
              </div>
            </div>
          </div>

        </div>

        <div class="bg-white rounded-lg shadow">
          <div class="p-6">
            <!-- 订单表格 -->
            <div class="overflow-x-auto">
              <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-gray-50">
                  <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      订单信息
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      订单金额
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      服务详情
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      预约时间
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      订单类型
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      订单操作
                    </th>
                  </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                  <tr v-for="order in filteredOrders" :key="order.id">
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="text-sm font-medium text-gray-900">订单编号：#{{ order.orderId }}</div>
                      <div class="text-sm text-gray-500">店铺号：{{ order.storeId }}</div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="text-sm font-medium text-gray-900">￥{{ order.orderPrice }}</div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="text-sm text-gray-900">{{ order.serveName }}</div>
                      <div class="text-sm text-gray-500">发型师：{{ order.workName }}</div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="text-sm text-gray-900">{{ order.beginTime }}</div>
                      <div class="text-sm text-gray-500">{{ order.endTime }}</div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <span 
                        class="px-2 py-1 text-xs rounded-full"
                        :class="getStatusClass(order.isPreorder)"
                      >
                        {{ getStatusText(order.isPreorder) }}
                      </span>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                      <div class="flex space-x-2">
                        <button
                          v-if="order.isPreorder == 1"
                          @click="finishOrder(order)"
                          class="text-green-600 hover:text-green-900"
                        >
                          完成订单
                        </button>
                        <button
                          v-else
                          @click="cancelOrder(order)" 
                          class="text-red-600 hover:text-red-900"
                        >
                          取消完成
                        </button>
                        <button
                          @click="changeOrder(order)"
                          class="text-blue-600 hover:text-blue-900"
                        >
                          修改
                        </button>
                        <button
                          @click="delOrder(order.orderId)"
                          class="text-red-600 hover:text-red-900"
                        >
                          删除
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <!-- 空状态 -->
            <div v-if="filteredOrders.length === 0" class="text-center py-12">
              <ClipboardDocumentListIcon class="w-16 h-16 text-gray-300 mx-auto mb-4" />
              <p class="text-gray-500 text-lg">暂无订单</p>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
  <EditOrderModal 
    :show="showEditModal"
    :order="selectedOrder"
    @close="showEditModal = false"
    @saved="handleOrderSaved"
  />
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()

import { 
  ClipboardDocumentListIcon, 
  ClockIcon, 
  CheckCircleIcon,
  CurrencyDollarIcon 
} from '@heroicons/vue/24/outline'

import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'
import EditOrderModal from '../../components/EditOrderModal.vue'

import { useAuthStore } from '../../stores/auth'
const authStore = useAuthStore()
const storeId = authStore.user.storeId

const props = defineProps({
  beginTime: {
    type: String,
    default: ''
  }
})

const orders = ref([])
const orderStats = ref({
  total: 0,
  pending: 0,
  completed: 0,
})
const allOrders = ref([])
const finishOrders = ref([])
const pendingOrders = ref([])

const filterStatus = ref('3')
const filterDate = ref(route.params.beginTime || props.beginTime || '')

const filteredOrders = computed(() => {
  let filtered = orders.value
  
  if (filterDate.value) {
    const filterDateStr = new Date(filterDate.value).toISOString().split('T')[0]
    filtered = filtered.filter(order => {
      const orderDate = new Date(order.beginTime).toISOString().split('T')[0]
      return orderDate === filterDateStr
    })
  }

  return filtered
})
const totalPrice = computed(() => {
  return filteredOrders.value.reduce((sum, order) => sum + order.orderPrice, 0)
})
const getStatusText = (status) => {
  const statusMap = {
    '1': '未完成',
    '0': '已完成',
    '3': '全部'
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    '1': 'bg-yellow-100 text-yellow-800',
    '0': 'bg-green-100 text-green-800',
    '3': 'bg-gray-100 text-gray-800'
  }
  return classMap[status] || 'bg-gray-100 text-gray-800'
}
//======================完成/取消订单===========================
const finishOrder = async (order) => {
  try {
    const completeSet={
      orderId:order.orderId,
      orderPrice:order.orderPrice,
      beginTime:order.beginTime,
      storeId:order.storeId,
      workId:order.workId,
      serveId:order.serveId,
      isPreorder:0,
    }
     const response  = await api.put(`/store/updateOrd`,completeSet)
    if(response.code == 1){
      alert("订单已完成")
      loadOrders(filterStatus.value)
    }
    else{
      console.log("finishOrder Failed",response.msg)
    }
  } catch (error) {
    console.error('Complete order Error:', error)
  }
}
const cancelOrder = async (order) => {
  try {
    const completeSet={
      orderId:order.orderId,
      orderPrice:order.orderPrice,
      beginTime:order.beginTime,
      storeId:order.storeId,
      workId:order.workId,
      serveId:order.serveId,
      isPreorder:1,
    }
     const response  = await api.put(`/store/updateOrd`,completeSet)
    if(response.code == 1){
      alert("订单已取消")
      loadOrders(filterStatus.value)
    }
    else{
      console.log("cancelOrder Failed",response.msg)
    }
  } catch (error) {
    console.error('cancelOrder Error:', error)
  }
}
//======================修改订单===========================
const showEditModal = ref(false)
const selectedOrder = ref(null)

const changeOrder = (order) => {
  selectedOrder.value = order
  console.log(selectedOrder.value)
  showEditModal.value = true
}

const handleOrderSaved = () => {
  loadOrders(filterStatus.value)
}

//======================加载订单===========================
const loadOrders = async (isPreorder) => {
  try {
    const [allRes, completeRes, pendingRes] = await Promise.all([
      api.get(`/store/getOrd/${storeId}/3`),
      api.get(`/store/getOrd/${storeId}/0`),
      api.get(`/store/getOrd/${storeId}/1`)
    ])

    if(allRes.code === 1 && completeRes.code === 1 && pendingRes.code === 1){
      
      allOrders.value = allRes.data
      finishOrders.value = completeRes.data
      pendingOrders.value = pendingRes.data
      orderStats.value.total = typeof allOrders.value == 'string' ? 0 : allOrders.value.length
      orderStats.value.pending = typeof pendingOrders.value == 'string' ? 0 : pendingOrders.value.length
      orderStats.value.completed = typeof finishOrders.value == 'string' ? 0 : finishOrders.value.length
      console.log(orderStats.value)
      if(isPreorder == 3){

        orders.value = allOrders.value
      }else if(isPreorder == 0){
        
        orders.value = finishOrders.value
      }else if(isPreorder == 1){
        
        orders.value = pendingOrders.value
      }

    }
    else{
      orders.value = []
    }
  } catch (error) {
    console.error('Failed to load data:', error)
  }
}
onMounted(() => {
  loadOrders(filterStatus.value)
})

watch(() => route.params.beginTime, (newBeginTime) => {
  if (newBeginTime) {
    filterDate.value = newBeginTime
    loadOrders(filterStatus.value)
  }
})

watch(filterStatus, ()=>{
  loadOrders(filterStatus.value)
})
</script>
