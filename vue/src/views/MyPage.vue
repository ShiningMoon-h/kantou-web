<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="个人中心" subtitle="管理您的个人信息和订单" />

      <main class="p-6">
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <!-- 个人信息 -->
          <div class="lg:col-span-1">
            <div class="bg-white rounded-lg p-6">
              <h3 class="text-lg font-medium text-gray-900 mb-6">个人信息</h3>
              <div class="text-center mb-6">
                <div class="w-24 h-24 bg-blue-300 rounded-full mx-auto mb-4 flex items-center justify-center">
                  <div 
                    class="relative cursor-pointer group"
                    @click="showUploadModal = true"
                  >
                    <img 
                      v-if="avatarUrl"
                      :src="avatarUrl"
                      class="w-24 h-24 rounded-full object-cover"
                      alt="用户头像"
                    />
                    <UserIcon 
                      v-else
                      class="w-12 h-12 text-gray-600" 
                    />
                    <div class="absolute inset-0 flex items-center justify-center bg-black bg-opacity-50 rounded-full opacity-0 group-hover:opacity-100 transition-opacity">
                      <CameraIcon class="w-6 h-6 text-white" />
                    </div>
                  </div>
                </div>
                <h4 class="font-medium text-gray-900">{{ authStore.user.userName }}</h4>
                <p class="text-sm text-gray-500">{{ getUserTypeText(authStore.user?.type) }}</p>
              </div>

              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">账号ID</label>
                  <div class="w-full px-3 py-2 bg-gray-50 rounded-md text-gray-700">
                    {{ authStore.user.userId }}
                  </div>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
                  <div class="w-full px-3 py-2 bg-gray-50 rounded-md text-gray-700">
                    {{ authStore.user.userName }}
                  </div>
                </div>
                <!-- <div v-if="authStore.user.type !=2">
                  <label class="block text-sm font-medium text-gray-700 mb-1">工作名</label>
                  <div class="w-full px-3 py-2 bg-gray-50 rounded-md text-gray-700">
                    {{ userInfo.workName }}
                  </div>
                </div> -->
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">性别</label>
                  <div class="w-full px-3 py-2 bg-gray-50 rounded-md text-gray-700">
                    {{  userInfo.userGender == 'm' ? '男' : '女' }}
                  </div>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">电话</label>
                  <div class="w-full px-3 py-2 bg-gray-50 rounded-md text-gray-700">
                    {{ userInfo.userPhone }}
                  </div>
                </div>
                <button
                  @click="showEditModal = true"
                  class="w-full px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
                >
                  修改信息
                </button>
              </div>
            </div>
          </div>
          <!-- 修改信息弹窗 -->
          <div v-if="showEditModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
            <div class="bg-white rounded-lg p-6 w-full max-w-md">
              <h3 class="text-lg font-medium text-gray-900 mb-4">修改个人信息</h3>
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
                  <input
                    type="text"
                    v-model="editForm.userName"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </div>
                <!-- <div v-if="authStore.user.type != 2">
                  <label class="block text-sm font-medium text-gray-700 mb-1">工作名</label>
                  <input
                    type="text"
                    v-model="editForm.workName"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </div> -->
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">性别</label>
                  <select
                    v-model="editForm.userGender"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  >
                    <option value="m">男</option>
                    <option value="f">女</option>
                  </select>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
                  <input
                    type="text"
                    v-model="editForm.userPhone"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </div>
                <div class="flex justify-end space-x-3 mt-6">
                  <button
                    @click="showEditModal = false"
                    class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
                  >
                    取消
                  </button>
                  <button
                    @click="updateUserInfo"
                    class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
                  >
                    保存
                  </button>
                </div>
              </div>
            </div>
          </div>
          <!-- 订单历史 -->
          <div class="lg:col-span-2">
            <div class="bg-white rounded-lg shadow">
              <div class="p-6 border-b border-gray-200">
                <div class="flex items-center justify-between">
                  <h3 class="text-lg font-medium text-gray-900">我的订单</h3>
                  <select v-model="currentOrderType" @change="switchOrderType(currentOrderType)" class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500">
                    <option value="3">全部订单</option>
                    <option value="1">待完成订单</option>
                    <option value="0">已完成订单</option>
                  </select>
                </div>
              </div>
              <div class="p-6">
                <div class="space-y-4">
                  <div 
                    v-for="order in orders" 
                    :key="order.orderId"
                    class="bg-gray-50 rounded-lg p-4"
                  >
                    <div class="flex items-center justify-between mb-3">
                      <div>
                        <span class="font-medium text-gray-900">订单</span>
                        <span 
                          class="ml-2 px-2 py-1 text-xs rounded-full"
                          :class="getStatusClass(order.isPreorder)"
                        >
                          {{ getStatusText(order.isPreorder) }}
                        </span>
                      </div>
                      <span class="text-sm text-gray-500">订单号：{{ order.orderId }}</span>
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-3">
                      <div>
                        <p class="text-sm text-gray-600">店铺：{{ order.storeName }}</p>
                        <p class="text-sm text-gray-600">服务：{{ order.serveName }}</p>
                      </div>
                      <div>
                        <p class="text-sm text-gray-600">发型师：{{ order.workName }}</p>
                        <p class="text-sm text-gray-600">时间：{{ order.beginTime+'~'+order.endTime.split(' ')[1] }}</p>
                      </div>
                    </div>

                    <div class="flex items-center justify-between">
                      <span class="font-semibold text-primary-600">¥{{ order.orderPrice }}</span>
                      <div v-if="authStore.user.type == 2" class="flex items-center space-x-2">
                        <button class="px-4 py-2 bg-primary-400 text-white rounded-md hover:bg-primary-700 " @click="commentOrder(order)">去评论</button>
                        <button class="px-4 py-2 bg-red-400 text-white rounded-md hover:bg-red-700 " @click="delOrder(order.orderId)">删除订单</button>
                      </div>
                      <div v-else>
                        <button class="px-4 py-2 bg-primary-400 text-white rounded-md hover:bg-primary-700 " @click="gotohandleOrder(order)">处理订单</button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 空状态 -->
                <div v-if="orders.length === 0" class="text-center py-12">
                  <ClipboardDocumentListIcon class="w-16 h-16 text-gray-300 mx-auto mb-4" />
                  <p class="text-gray-500 text-lg">暂无订单</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </main>

      <!-- 评论弹窗 -->
      <CommentModal
        :show="showCommentModal"
        :order="selectedOrder"
        @close="showCommentModal = false"
        @submitted="handleCommentSubmitted"
      />

      <!-- 上传头像弹窗 -->
      <UploadAvatarModal
        :show="showUploadModal"
        :avatarUrl="avatarUrl"
        @close="showUploadModal = false"
        @uploaded="handleAvatarUploaded"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { UserIcon, ClipboardDocumentListIcon, CameraIcon } from '@heroicons/vue/24/outline'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
import Sidebar from '../components/Sidebar.vue'
import PageHeader from '../components/PageHeader.vue'
import CommentModal from '../components/CommentModal.vue'
import UploadAvatarModal from '../components/UploadAvatarModal.vue'
import api from '../utils/api'

const authStore = useAuthStore()
const router = useRouter()

const showEditModal = ref(false)
const editForm = ref({
  userName: '',
  userGender: '',
  userPhone: '',
  workName: ''
})

const showUploadModal = ref(false)
const userInfo = ref('')
const avatarUrl = ref('')

const orders = ref([])
const currentOrderType = ref('3')

const showCommentModal = ref(false)
const selectedOrder = ref(null)

onMounted(() => {
  console.log(authStore.user)
  loadData();
  getOrders()
})

const loadData = async () => {
  try {
    const url =  `/user/getInfo/${authStore.user.userId}`
    const type = authStore.user.type==2?'user':'emp'
    const [userResponse,avatarResponse] = await Promise.all([api.get(url),api.get(`/${type}/avatar/get/${authStore.user.userId}`)])
    if (userResponse.code && avatarResponse.code) {
      userInfo.value =  userResponse.data
      avatarUrl.value = avatarResponse.data
    } else {
      console.error('获取用户信息失败:', userResponse.msg)
      throw new Error(userResponse.msg+avatarResponse.msg || '获取用户信息失败')
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const getUserTypeText = (type) => {
  const types = { 0: '老板', 1: '员工', 2: '用户' }
  return types[type] || '未知'
}

const updateUserInfo = async () => {
  try {
    // 验证手机号格式
    if (editForm.value.userPhone && !/^1[3-9]\d{9}$/.test(editForm.value.userPhone)) {
      alert('请输入正确的手机号格式')
      return
    }
    console.log(userInfo.value)
    // 构建请求参数
    const updateData = {
      userId: Number(authStore.user.userId),  // 确保userId是数字类型
      ...(editForm.value.userName && { userName: editForm.value.userName }),
      ...(editForm.value.userGender && { userGender: editForm.value.userGender }),
      ...(editForm.value.userPhone && { userPhone: editForm.value.userPhone }),
      // ...(authStore.user.type != 2 && editForm.value.workName && { workName: editForm.value.workName })
    }
    const url ='/user/updateInfo' 
    const response = await api.put(url, updateData)

    if (response.code === 1) {
      // 更新本地数据
      userInfo.value = {
        ...userInfo.value,
        ...editForm.value
      }
      authStore.user.userName = editForm.value.userName
      showEditModal.value = false
      alert('信息更新成功！')
    } else {
      alert('更新失败：' + response.msg)
    }
  } catch (error) {
    console.error('更新用户信息失败:', error)
    alert('更新失败，请重试')
  }
}

// 打开修改信息弹窗时，初始化表单数据
watch(showEditModal, (newVal) => {
  if (newVal) {
    editForm.value = {
      userName: userInfo.value.userName,
      userGender: userInfo.value.userGender,
      userPhone: userInfo.value.userPhone,
      workName: userInfo.value.workName
    }
  }
})

//=================订单===================
const getStatusText = (status) => {
  const statusMap = {
    1: '未完成',
    0: '已完成',
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    1: 'bg-yellow-100 text-yellow-800',
    0: 'bg-green-100 text-green-800',
  }
  return classMap[status] || 'bg-gray-100 text-gray-800'
}

// 获取订单列表
const getOrders = async (type = 'all') => {
  try {
    const url = authStore.user.type == 2 ? '/user/getOrd' : `/store/Emp/${authStore.user.userId}/${currentOrderType.value}`
    const params = authStore.user.type == 2 ? {
      userId: authStore.user.userId,
      isPreorder: currentOrderType.value
    } : {
      workId: authStore.user.userId,
      isPreorder: currentOrderType.value
    }
    const response = await api.get(url,params)
    
    if (typeof response.data != 'string') {
      orders.value = response.data
    } else {
      orders.value = []
    }
  } catch (error) {
    console.error('获取订单失败:', error)
  }
}

const delOrder = async (orderId) => {
  if (confirm('确定要删除这个订单吗？')) {
    try {
      await api.delete(`/user/deleteOrd/${authStore.user.userId}/${orderId}`)
      getOrders()
    } catch (error) {
      console.error('Failed to delete order:', error)
    }
  }
}

const commentOrder = (order) => {
  selectedOrder.value = order
  console.log(selectedOrder.value)
  showCommentModal.value = true
}

const gotohandleOrder = (order) => {
  const beginTime = order.beginTime.split(' ')[0] 
  router.push(`/emp/order/${beginTime}`)
}

const handleCommentSubmitted = () => {
  getOrders()
}

// 切换订单类型
const switchOrderType = (type) => {
  currentOrderType.value = type
  getOrders(type)
}

const handleAvatarUploaded = (url) => {
  avatarUrl.value = url
}

</script>