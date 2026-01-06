<template>
  <div v-if="show" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
    <div class="relative top-20 mx-auto p-5 border w-[500px] shadow-lg rounded-md bg-white">
      <div class="mt-3">
        <div class="flex justify-between items-center mb-4">
          <h3 class="text-lg font-medium text-gray-900">
            修改订单
          </h3>
          <button @click="close" class="text-gray-400 hover:text-gray-500">
            <span class="sr-only">关闭</span>
            <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <form @submit.prevent="saveOrder" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">价格/元</label>
            <input
              type="number"
              v-model="orderForm.orderPrice"
              required
              min="0"
              step="0.01"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">预约时间</label>
            <input
              type="datetime-local"
              v-model="orderForm.beginTime"
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">服务项目</label>
            <select 
              v-model="orderForm.serveId" 
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="">请选择服务</option>
              <option v-for="service in services" :key="service.serveId" :value="service.serveId">
                {{ service.serveName }} - ¥{{ service.servePrice }}
              </option>
            </select>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">发型师</label>
            <select 
              v-model="orderForm.workId" 
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="">请选择发型师</option>
              <option v-for="employee in employees" :key="employee.workId" :value="employee.workId">
                {{ employee.workName }}
              </option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">是否预定</label>
            <select 
              v-model="orderForm.isPreorder" 
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            >
              <option value="1">是</option>
              <option value="0">否</option>
            </select>
          </div>
          <div class="flex justify-end space-x-3 pt-4">
            <button
              type="button"
              @click="close"
              class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
            >
              取消
            </button>
            <button
              type="submit"
              class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
            >
              保存
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'

const props = defineProps({
  show: Boolean,
  order: Object
})

const emit = defineEmits(['close', 'saved'])

const authStore = useAuthStore()
const storeId = authStore.user.storeId

const services = ref([])
const employees = ref([])
const orderForm = ref({
  orderId: '',
  orderPrice: 0,
  beginTime: '',
  serveId: '',
  workId: '',
  isPreorder: 1,
})

const loadServices = async () => {
  try {
    const response = await api.get(`/store/getServe/${storeId}`)
    if (response.code === 1) {
      services.value = response.data
    }
  } catch (error) {
    console.error('Load services error:', error)
  }
}

const loadEmployees = async () => {
  try {
    const response = await api.get(`/store/getEmp/${storeId}`)
    if (response.code === 1) {
      employees.value = response.data
    }
  } catch (error) {
    console.error('Load employees error:', error)
  }
}

const saveOrder = async () => {
  try {
    console.log(order.value)
    const updateSet={
      orderId:order.value.orderId,
      orderPrice:orderForm.value.orderPrice,
      beginTime:orderForm.value.beginTime.replace('T', ' '),
      workId:orderForm.value.workId,
      serveId:orderForm.value.serveId,
      isPreorder:orderForm.value.isPreorder,
    }
    const response = await api.put('/store/updateOrd', updateSet)
    if (response.code === 1) {
      emit('saved')
      close()
    } else {
      console.error('Failed to update order:', response.msg)
    }
  } catch (error) {
    console.error('Update order error:', error)
  }
}

const close = () => {
  emit('close')
}

onMounted(() => {
  loadServices()
  loadEmployees()
  if (props.order) {
    orderForm.value = {
      ...props.order,
      beginTime: props.order.beginTime.replace(' ', 'T')
    }
  }
})
</script> 