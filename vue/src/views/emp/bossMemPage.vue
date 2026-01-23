<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="会员管理" subtitle="管理会员信息和会员等级">
        <template #actions>
          <div class="flex items-center space-x-4">
            <button
              @click="showAddModal = true"
              class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
            >
              添加会员
            </button>
          </div>
        </template>
      </PageHeader>

      <main class="p-6">
        <div class="bg-white rounded-lg shadow">
          <div class="p-6">
            <!-- 搜索和筛选 -->
            <div class="flex items-center justify-between mb-6">
              <div class="flex items-center space-x-4">
                <div class="relative">
                  <input
                    type="text"
                    v-model="searchQuery"
                    placeholder="搜索会员..."
                    class="pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                  <MagnifyingGlassIcon class="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                </div>
              </div>
            </div>

<!-- 会员表格 -->
            <div class="overflow-x-auto">
              <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-gray-50">
                  <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      会员账号
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      用户余额
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      用户状态
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      操作
                    </th>
                  </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                  <tr v-for="member in filteredMembers" :key="member.id">
        <!-- 会员账号 -->
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="flex items-center">
                        <div class="w-10 h-10 bg-gray-300 rounded-full flex-shrink-0 overflow-hidden">
                          <img 
                            v-if="member.avatarUrl"
                            :src="member.avatarUrl"
                            class="w-full h-full object-cover"
                            alt="用户头像"
                          />
                          <UserIcon v-else class="w-6 h-6 text-gray-600" />
                        </div>
                        <div class="ml-4">
                          <div class="text-sm font-medium text-gray-900">{{ member.userId }}</div>
                        </div>
                      </div>
                    </td>
        <!-- 用户余额 -->
                    <td class="px-6 py-4 whitespace-nowrap">
                      <span 
                        class="px-2 py-1 text-xs rounded-full"
                      >
                        ￥{{ member.userCount }}
                      </span>
                    </td>
          <!-- 用户状态 -->
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      <span 
                        class="px-2 py-1 text-xs rounded-full"
                        :class="member.userStatus ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'"
                      >
                        {{ member.userStatus ? '正常' : '禁用' }}
                      </span>
                    </td>
      <!-- 操作 -->
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium space-x-2">
                      <button
                        @click="editMember(member);memberForm.userId=member.userId"
                        class="text-blue-600 hover:text-blue-900"
                      >
                        编辑
                      </button>
                      <button
                        @click="deleteMember(member.userId)"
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

<!-- 添加/编辑会员模态框 -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showAddModal ? '添加会员' : '编辑会员' }}
            </h3>
            <form @submit.prevent="saveMember" class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">{{ showEditModal ? '用户ID' : '用户名或用户ID' }}</label>
                <input
                  v-if="showEditModal"
                  type="text"
                  :value="memberForm.userId"
                  readonly
                  class="w-full px-3 py-2 border border-gray-300 rounded-md bg-gray-100 cursor-not-allowed"
                />
                <input
                  v-else
                  type="text"
                  v-model="memberForm.userName"
                  required
                  placeholder="请输入用户名或用户ID"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">余额</label>
                <input
                  type="number"
                  v-model="memberForm.userCount"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
              <div v-if="showEditModal">
                <label class="block text-sm font-medium text-gray-700 mb-1">用户状态</label>
                <select
                  v-model="memberForm.userStatus"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                >
                  <option value="1">正常</option>
                  <option value="0">禁用</option>
                </select>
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
import { 
  MagnifyingGlassIcon,
  UserIcon
} from '@heroicons/vue/24/outline'
import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()
const storeId = authStore.user.storeId

const members = ref([])
const userAvatars = ref({}) // 存储用户头像的Map

const searchQuery = ref('')
const filterLevel = ref('')
const showAddModal = ref(false)
const showEditModal = ref(false)

const memberForm = ref({
  userId: '',
  userName: '',
  storeId: storeId,
  userCount: '',
  userStatus: 1,
})

const filteredMembers = computed(() => {
  let filtered = members.value

  if (searchQuery.value) {
    filtered = filtered.filter(member => 
      member.userId.toString().includes(searchQuery.value)    )
  }

  if (filterLevel.value) {
    filtered = filtered.filter(member => member.level === filterLevel.value)
  }

  return filtered
})

const editMember = (member) => {
  memberForm.value = { 
    ...member,
    userName: '' // 编辑时不需要用户名
  }
  showEditModal.value = true
}

const deleteMember = async (memberId) => {
  if (confirm('确定删除此会员吗？')) {
    try {
      const response = await api.delete(`/store/deleteMem/${storeId}/${memberId}`)
      if(response.code === 1){
        alert('删除成功!')
        loadMembers()
      }
      else{
        console.error('Failed to delete member:', response.msg)
      }
    } catch (error) {
      console.error('Failed to delete member:', error)
    }
  }
}

const saveMember = async () => {
  try {
    if (showAddModal.value) {//添加会员
      // 将输入的账号（可能是用户名或用户ID）转换成后端需要的字段
      const account = (memberForm.value.userName || '').trim()
      if (!account) {
        alert('请输入用户名或用户ID')
        return
      }

      const parsedId = Number(account)
      const payload = {
        storeId: memberForm.value.storeId,
        userCount: memberForm.value.userCount,
        userStatus: memberForm.value.userStatus
      }

      if (!isNaN(parsedId) && parsedId > 0) {
        // 纯数字：按用户ID添加会员
        payload.userId = parsedId
      } else {
        // 非纯数字：按用户名添加会员
        payload.userName = account
      }

      const response = await api.post('/store/addMem', payload)
      if(response.code === 1){
        loadMembers()
      }
      else{
        console.error('Failed to add member:', response.msg)
      }
    } 
    else {//编辑会员
      const response = await api.put(`/store/updateMember`, memberForm.value)
      if(response.code === 1){
        loadMembers()
      }
      else{
        console.error('Failed to update member:', response.msg)
      }
    }
    closeModal()
  } catch (error) {
    console.error('Save member error:', error)
  }
}

const closeModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  memberForm.value = {
    userId: '',
    userName: '',
    storeId: storeId,
    userCount: '',
    userStatus: 1,
  }
}

// 获取用户头像
const getUserAvatar = async (userId) => {
  if (userAvatars.value[userId]) return userAvatars.value[userId]
  
  try {
    const response = await api.get(`/user/avatar/get/${userId}`)
    if (response.code) {
      userAvatars.value[userId] = response.data
      return response.data
    }
  } catch (error) {
    console.error('获取用户头像失败:', error)
  }
  return null
}

const loadMembers = async () => {
  try {
    const membersRes= await api.get(`/store/getMembers/${storeId}`)
    if(membersRes.code === 1){
      const membersWithAvatars = await Promise.all(membersRes.data.map(async member => {
        const avatarUrl = await getUserAvatar(member.userId)
        return {
          ...member,
          avatarUrl
        }
      }))
      members.value = membersWithAvatars
    }
    else{
      console.error('Failed to load data:', membersRes.msg)
    }
  } catch (error) {
    console.error('Failed to load data:', error)
  }
}
onMounted(loadMembers)

</script>
