<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="员工管理" subtitle="管理员工信息和工作安排">
        <template #actions>
          <button
            @click="showAddModal = true"
            class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
          >
            添加员工
          </button>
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
                    placeholder="搜索员工..."
                    class="pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                  <MagnifyingGlassIcon class="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                </div>
              </div>
            </div>

            <!-- 员工表格 -->
            <div class="overflow-x-auto">
              <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-gray-50">
                  <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      员工信息
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      工作状态
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      操作
                    </th>
                  </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                  <tr v-for="employee in filteredEmployees" :key="employee.workId">
                    <td class="px-6 py-4 whitespace-nowrap">
                      <div class="flex items-center">
                        <div class="w-10 h-10 bg-gray-300 rounded-full flex-shrink-0 overflow-hidden">
                          <img 
                            v-if="employee.avatarUrl"
                            :src="employee.avatarUrl"
                            class="w-full h-full object-cover"
                            alt="员工头像"
                          />
                          <UserIcon v-else class="w-6 h-6 text-gray-600" />
                        </div>
                        <div class="ml-4">
                          <div class="text-sm font-medium text-gray-900">{{ employee.workName }}</div>
                          <div class="text-sm text-gray-500">{{ employee.userPhone }}</div>
                          <div class="text-sm text-gray-500">{{ employee.workGender=='m'?'男':'女' }}</div>
                        </div>
                      </div>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                      <span 
                        class="px-2 py-1 text-xs rounded-full"
                        :class="employee.workStatus ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'"
                      >
                        {{ employee.workStatus ? '工作中' : '休息中' }}
                      </span>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium space-x-2">
                      <button
                        @click="searchServe(employee.workId)"
                        class="text-primary-600 hover:text-primary-900"
                      >
                        管理服务 
                      </button>
                      <button
                        @click="deleteEmployee(employee.workId)"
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

      <!-- 添加员工模态框 -->
      <div v-if="showAddModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              添加员工
            </h3>
            <form class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">用户ID</label>
                <input
                  type="text"
                  v-model="employeeForm.userId"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">姓名</label>
                <input
                  type="text"
                  v-model="employeeForm.userName"
                  required
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
              <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">性别</label>
                  <select
                    v-model="employeeForm.userGender"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  >
                    <option value="m">男</option>
                    <option value="f">女</option>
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
                  type="button"
                  @click="addEmployee"
                  class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
                >
                  保存
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <EmployeeServiceModal 
        v-if="showServiceModal"
        :show="showServiceModal"
        :employeeId="selectedEmployeeId"
        @close="showServiceModal = false"
      />
      <!--close触发showServiceModal = false，由子模块控制父模块关闭-->
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { MagnifyingGlassIcon, UserIcon } from '@heroicons/vue/24/outline'
import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'
import { useAuthStore } from '../../stores/auth'
import EmployeeServiceModal from '../../components/EmployeeServiceModal.vue'

const employees = ref([])
const searchQuery = ref('')
const showAddModal = ref(false)
const authStore = useAuthStore()
const storeId=authStore.user.storeId
const showServiceModal = ref(false)
const selectedEmployeeId = ref("")
const employeeAvatars = ref({}) // 存储员工头像的Map

const employeeForm = ref({
  userId: null,
  userName: '',
  userGender: '',
  storeId: storeId
})

const filteredEmployees = computed(() => {
  let filtered = employees.value

  if (searchQuery.value) {
    filtered = filtered.filter(emp => 
      emp.workName.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      emp.workId.toString().includes(searchQuery.value)
    )
  }
  return filtered
})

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

const searchServe = (employeeId) => {
  selectedEmployeeId.value = employeeId
  showServiceModal.value = true
}
const deleteEmployee = async (employeeId) => {
  if (confirm('确定要删除这个员工吗？')) {
    try {
      const response = await api.delete(`/store/deleteEmp/${employeeId}/${storeId}`)
      if(response.code === 1){
        loadEmployees()
      }
      else
      {
        console.error('Failed to delete employee:', response.msg)
      }
    } catch (error) {
      console.error('Delete employee error:', error)
    }
  }
}

const addEmployee = async () => {
  try {
      const response = await api.post(`/store/addEmp/${storeId}`, employeeForm.value)
      if(response.code === 1){
        closeModal()
        loadEmployees()

      }
      else
      {
        alert(response.msg)
        console.error('Failed to add employee:', response.msg)
      }

  } catch (error) {
    console.error('Add employee error:', error)
  }
}

const closeModal = () => {
  showAddModal.value = false
  employeeForm.value = {
    id: null,
    name: '',
    phone: '',
    storeId: '',
    experience: 0
  }
}

const loadEmployees = async () => {
  try {
    const response = await api.get(`/store/getEmp/${storeId}`)
    if(response.code === 1)
    {
      // 获取所有员工的头像
      const employeesWithAvatars = await Promise.all(response.data.map(async employee => {
        const avatarUrl = await getEmployeeAvatar(employee.workId)
        return {
          ...employee,
          avatarUrl
        }
      }))
      employees.value = employeesWithAvatars
    }
    else
    {
      console.error('Failed to load employees:', response.msg)
    }
  } catch (error) {
    console.error('Failed to load data:', error)
  }
}
onMounted(loadEmployees)
</script>
