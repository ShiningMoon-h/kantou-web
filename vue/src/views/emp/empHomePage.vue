<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="管理中心" subtitle="理发店运营数据总览" />

      <main class="p-6">
        <!-- 统计卡片 -->
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-3 bg-blue-100 rounded-lg">
                <CurrencyDollarIcon class="w-8 h-8 text-blue-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">营业额</p>
                <p class="text-2xl font-bold text-gray-900">¥{{ stats.totalRevenue }}</p>
                <!-- <p class="text-xs text-green-600">+12% 较昨日</p> -->
              </div>
            </div>
          </div>

          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-3 bg-green-100 rounded-lg">
                <ClipboardDocumentListIcon class="w-8 h-8 text-green-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">订单一览</p>
                <p class="text-2xl font-bold text-gray-900">{{ stats.totalOrders }}</p>
                <!-- <p class="text-xs text-green-600">+8% 较昨日</p> -->
              </div>
            </div>
          </div>

          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-3 bg-yellow-100 rounded-lg">
                <UsersIcon class="w-8 h-8 text-yellow-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">活跃会员</p>
                <p class="text-2xl font-bold text-gray-900">{{ stats.activeMembers }}</p>
                <!-- <p class="text-xs text-blue-600">本月新增{{ stats.newMembers }}人</p> -->
              </div>
            </div>
          </div>

          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-3 bg-purple-100 rounded-lg">
                <StarIcon class="w-8 h-8 text-purple-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">平均评分</p>
                <p class="text-2xl font-bold text-gray-900">{{ stats.averageRating }}</p>
                <p class="text-xs text-green-600">共{{ stats.totalReviews }}条评价</p>
              </div>
            </div>
          </div>
        </div>

        <!--<div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">

          <div class="bg-white rounded-lg shadow p-6">
            <h3 class="text-lg font-medium text-gray-900 mb-4">营业额趋势</h3>
            <div class="h-64 flex items-center justify-center bg-gray-50 rounded">
              <p class="text-gray-500">图表组件占位</p>
            </div>
          </div>

          <div class="bg-white rounded-lg shadow p-6">
            <h3 class="text-lg font-medium text-gray-900 mb-4">服务热度排行</h3>
            <div class="space-y-3">
              <div 
                v-for="(service, index) in popularServices" 
                :key="service.id"
                class="flex items-center justify-between p-3 bg-gray-50 rounded"
              >
                <div class="flex items-center space-x-3">
                  <span class="w-6 h-6 bg-primary-600 text-white text-xs rounded-full flex items-center justify-center">
                    {{ index + 1 }}
                  </span>
                  <span class="font-medium">{{ service.name }}</span>
                </div>
                <div class="text-right">
                  <p class="font-semibold">{{ service.bookings }}次</p>
                  <p class="text-sm text-gray-500">¥{{ service.revenue }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>-->

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <!-- 最新订单 -->
          <div class="bg-white rounded-lg shadow">
            <div class="p-6 border-b border-gray-200">
              <div class="flex items-center justify-between">
                <h3 class="text-lg font-medium text-gray-900">最近订单</h3>
                <router-link 
                  to="/emp/order"
                  class="text-sm text-primary-600 hover:text-primary-700"
                >
                  查看全部
                </router-link>
              </div>
            </div>
            <div class="p-6">
              <div class="space-y-4">
                <div 
                  v-for="order in orders.slice(0,5)" 
                  :key="order.id"
                  class="flex items-center justify-between p-3 border border-gray-200 rounded"
                >
                  <div>
                    <p class="font-medium"># {{ order.orderId }}</p>
                    <p class="text-sm text-gray-500">{{ order.serveName }}</p>
                    <p class="text-xs text-gray-400">{{ order.orderTime }}</p>
                  </div>
                  <div class="text-right">
                    <p class="font-semibold text-primary-600">¥{{ order.orderPrice }}</p>
                    <span 
                      class="px-2 py-1 text-xs rounded-full"
                      :class="getOrderStatusClass(order.isPreorder)"
                    >
                      {{ getOrderStatusText(order.isPreorder) }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 员工状态 -->
          <div class="bg-white rounded-lg shadow">
            <div class="p-6 border-b border-gray-200">
              <div class="flex items-center justify-between">
                <h3 class="text-lg font-medium text-gray-900">员工状态</h3>
                <router-link 
                  v-if="authStore.user.type == 0"
                  to="/boss/employee"
                  class="text-sm text-primary-600 hover:text-primary-700"
                >
                  管理员工
                </router-link>
              </div>
            </div>
            <div class="p-6">
              <div class="space-y-4">
                <div 
                  v-for="employee in employees" 
                  :key="employee.workId"
                  class="flex items-center justify-between p-3 border border-gray-200 rounded"
                >
                  <div class="flex items-center space-x-3">
                    <div class="w-10 h-10 bg-gray-300 rounded-full flex-shrink-0 overflow-hidden">
                          <img 
                            v-if="employee.avatarUrl"
                            :src="employee.avatarUrl"
                            class="w-full h-full object-cover"
                            alt="员工头像"
                          />
                          <UserIcon v-else class="w-6 h-6 text-gray-600" />
                        </div>
                    <div>
                      <p class="font-medium">{{ employee.workName }}</p>
                    </div>
                  </div>
                  <div class="text-right">
                    <span 
                      class="px-2 py-1 text-xs rounded-full"
                      :class="employee.workStatus ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'"
                    >
                      {{ employee.workStatus ? '工作中' : '休息中' }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { 
  CurrencyDollarIcon, 
  ClipboardDocumentListIcon, 
  UsersIcon, 
  StarIcon 
} from '@heroicons/vue/24/outline'
import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'

import { useAuthStore } from '../../stores/auth'
const authStore = useAuthStore()
const storeId = authStore.user.storeId

const orders = ref([])
const members = ref([])
const comments = ref([])
const employees = ref([])
const stats = ref({
  totalRevenue: 0,
  totalOrders: 0,
  activeMembers: 0,
  newMembers: 0,
  averageRating: 0,
  totalReviews: 0
})
const employeeAvatars = ref({}) // 存储员工头像的Map

//====================订单状态====================
const getOrderStatusText = (status) => {
  const statusMap = {
    0: '已完成',
    1: '未完成',
  }
  return statusMap[status] || status
}
const getOrderStatusClass = (status) => {
  const classMap = {
    0: 'bg-green-100 text-green-800',
    1: 'bg-yellow-100 text-yellow-800',
  }
  return classMap[status] || 'bg-gray-100 text-gray-800'
}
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
onMounted(async () => {
  try {
    const [ordersRes,membersRes,commentsRes,employeesRes] = await Promise.all([
      api.get(`/store/getOrd/${storeId}/3`),
      api.get(`/store/getMembers/${storeId}`),
      api.get(`/comment/getAll/${storeId}`),
      api.get(`/store/getEmp/${storeId}`)
    ])
    if(ordersRes.code ){
      orders.value = ordersRes.data
      orders.value.sort((a,b)=>new Date(b.beginTime)-new Date(a.beginTime))
      stats.value.totalRevenue = orders.value.reduce((sum, order) => sum + order.orderPrice, 0)
      stats.value.totalOrders = orders.value.length

    }
    if(membersRes.code){
      members.value = membersRes.data
      stats.value.activeMembers = members.value.length
    }
    if(commentsRes.code){
      comments.value = commentsRes.data
      stats.value.averageRating = comments.value.reduce((sum, comment) => sum + comment.comLevel, 0) / comments.value.length
      stats.value.totalReviews = comments.value.length
    }
    if(employeesRes.code){
      employees.value = employeesRes.data
      // 获取所有员工的头像
      const employeesWithAvatars = await Promise.all(employeesRes.data.map(async employee => {
        const avatarUrl = await getEmployeeAvatar(employee.workId)
        return {
          ...employee,
          avatarUrl
        }
      }))
      employees.value = employeesWithAvatars
    } 
  } catch (error) {
    console.error(error)
  }
})
</script>
