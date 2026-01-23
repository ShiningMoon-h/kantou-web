<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="店铺管理" subtitle="管理店铺基本信息">
        <template #actions>
          <button
            @click="showAddModal = true"
            class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
          >
            添加店铺
          </button>
          <button
            @click="showDelModal = true"
            class="px-4 py-2 bg-red-400 text-white rounded-md hover:bg-red-700 transition-colors"
          >
            删除店铺
          </button>

        </template>
      </PageHeader>

      <main class="p-6">
        <div class="flex flex-col md:flex-row gap-6">
          <!-- 左侧店铺信息 -->
          <div class="flex-col h-full w-full md:w-96 bg-white rounded-lg shadow p-6">
            <h3 class="text-lg font-semibold mb-4">店铺基本信息</h3>
            <div v-if="isHaveStore" class="space-y-4">
              <div class="flex items-center">
                <span class="w-24 text-gray-600">店铺ID：</span>
                <span class="font-medium">{{ store.storeId }}</span>
              </div>
              <div class="flex items-center">
                <span class="w-24 text-gray-600">店铺名称：</span>
                <template v-if="!isEditing">
                  <span class="font-medium">{{ store.storeName }}</span>
                </template>
                <template v-else>
                  <input
                    v-model="storeForm.storeName"
                    type="text"
                    class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </template>
              </div>
              <div class="flex items-center">
                <span class="w-24 text-gray-600">店铺地址：</span>
                <template v-if="!isEditing">
                  <span class="font-medium">{{ store.storeAddress }}</span>
                </template>
                <template v-else>
                  <input
                    v-model="storeForm.storeAddress"
                    type="text"
                    class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                  />
                </template>
              </div>
              <div class="flex justify-end mt-6">
                <template v-if="!isEditing">
                  <button
                    @click="startEditing"
                    class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
                  >
                    修改信息
                  </button>
                </template>
                <template v-else>
                  <button
                    @click="cancelEditing"
                    class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50 mr-2"
                  >
                    取消
                  </button>
                  <button
                    @click="saveStore"
                    class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 transition-colors"
                  >
                    保存
                  </button>
                </template>
              </div>
            </div>
            <div v-else>
              <p class="text-gray-500">暂无店铺</p>
            </div>
          </div>

          <!-- 右侧图片上传区域 -->
          <div class="flex-1 bg-white rounded-lg shadow p-6">
            <h3 class="text-lg font-semibold mb-4">店铺图片</h3>
            <div class="border-2 border-dashed border-gray-300 rounded-lg p-8 text-center">
              <!-- 店铺头像上传（点击头像区域弹出文件选择） -->
              <div class="mb-6 flex flex-col items-center">
                <div class="relative cursor-pointer group" @click="triggerAvatarInput">
                  <img
                    v-if="avatarPreviewUrl || storeAvatarUrl"
                    :src="avatarPreviewUrl || storeAvatarUrl"
                    class="w-24 h-24 rounded-full object-cover border-2 border-gray-200 mb-2"
                    alt="店铺头像"
                  />
                  <div v-else class="w-24 h-24 rounded-full bg-gray-200 flex items-center justify-center mb-2">
                    <span class="text-3xl text-gray-400">+</span>
                  </div>
                  <div class="absolute inset-0 flex items-center justify-center bg-black bg-opacity-50 rounded-full opacity-0 group-hover:opacity-100 transition-opacity">
                    <svg class="w-8 h-8 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15.232 5.232l3.536 3.536M9 13h6m2 7a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v11a2 2 0 002 2h10z" /></svg>
                  </div>
                  <input
                    type="file"
                    accept="image/*"
                    ref="avatarInput"
                    class="hidden"
                    @change="handleAvatarChange"
                  />
                </div>
                <button
                  v-if="selectedAvatarFile"
                  class="mt-2 px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
                  @click="uploadAvatar"
                >
                  上传头像
                </button>
              </div>
               <div v-if="storePictures.length > 0" class="mb-6">
                <label class="block text-sm font-medium text-gray-700 mb-1">已上传展示图</label>
                <div class="grid grid-cols-5 gap-2 mb-2">
                  <div v-for="(url, idx) in storePictures" :key="idx" class="aspect-square relative group">
                    <img :src="url" class="w-full h-full object-cover rounded-lg" alt="展示图" />
                    <button
                      @click="confirmDeletePicture(url)"
                      class="absolute top-1 right-1 bg-red-500 text-white rounded-full p-1 opacity-80 hover:opacity-100 z-10"
                      title="删除"
                    >×</button>
                  </div>
                </div>
              </div> 
              <!-- 店铺展示图上传 -->
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">上传展示图（最多5张）</label>
                <div class="grid grid-cols-5 gap-2 mb-2">
                  <div
                    v-for="(url, index) in previewUrls"
                    :key="index"
                    class="relative aspect-square"
                  >
                    <img
                      :src="url"
                      class="w-full h-full object-cover rounded-lg"
                      alt="展示图"
                    />
                    <button
                      @click="removeImage(index)"
                      class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 hover:bg-red-600"
                    >
                      ×
                    </button>
                  </div>
                  <label
                    v-if="previewUrls.length < 5"
                    class="aspect-square border-2 border-dashed border-gray-300 rounded-lg flex items-center justify-center cursor-pointer hover:border-primary-500 hover:bg-gray-50"
                  >
                    <input
                      type="file"
                      accept="image/*"
                      multiple
                      class="hidden"
                      @change="handleFileSelect"
                    />
                    <span class="text-gray-400 text-2xl">+</span>
                  </label>
                </div>
                <button
                  class="px-3 py-1 bg-primary-500 text-white rounded hover:bg-primary-700"
                  :disabled="selectedFiles.length === 0"
                  @click="uploadImages"
                >
                  上传展示图
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>

  <!-- 删除店铺确认框 -->
  <div v-if="showDelModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
    <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
      <div class="mt-3">
        <h3 class="text-lg font-medium text-gray-900 mb-4">
          确认删除店铺
        </h3>
        <div class="space-y-4">
          <p class="text-sm text-gray-600">
            店铺ID：{{ store.storeId }}
          </p>
          <p class="text-sm text-gray-600">
            店铺名称：{{ store.storeName }}
          </p>
          <p class="text-sm text-red-600">
            注意：删除店铺后将清空相关信息，请谨慎操作！
          </p>
        </div>
        <div class="flex justify-end space-x-3 mt-6">
          <button
            type="button"
            @click="showDelModal = false"
            class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
          >
            取消
          </button>
          <button
            type="button"
            @click="handleDeleteStore"
            class="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700"
          >
            确认删除
          </button>
        </div>
      </div>
    </div>
  </div>

  <!-- 删除成功倒计时 -->
  <div v-if="showCountdown" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
    <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
      <div class="mt-3">
        <h3 v-if="isDeling" class="text-lg font-medium text-gray-900 mb-4">
          删除成功
        </h3>
        <h3 v-if="isAdding" class="text-lg font-medium text-gray-900 mb-4">
          添加成功
        </h3>
        <p v-if="isDeling" class="text-sm text-gray-600 mb-4">
          店铺已成功删除，{{ countdown }}秒后自动跳转到登录页面...
        </p>
        <p v-if="isAdding" class="text-sm text-gray-600 mb-4">
          店铺已成功添加，{{ countdown }}秒后自动跳转到登录页面...
        </p>
        <div class="flex justify-end space-x-3">
          <button
            type="button"
            @click="closeCountdown"
            class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
          >
            立即跳转
          </button>
        </div>
      </div>
    </div>
  </div>

  <!-- 添加店铺模态框 -->
  <div v-if="showAddModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
    <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
      <div class="mt-3">
        <h3 class="text-lg font-medium text-gray-900 mb-4">
          添加店铺
        </h3>
        <form @submit.prevent="handleAddStore" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">店铺名称</label>
            <input
              type="text"
              v-model="addStoreForm.storeName"
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">店铺地址</label>
            <input
              type="text"
              v-model="addStoreForm.storeAddress"
              required
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
            />
          </div>
          <div class="flex justify-end space-x-3 pt-4">
            <button
              type="button"
              @click="showAddModal = false"
              class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
            >
              取消
            </button>
            <button
              type="submit"
              class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700"
            >
              添加
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'
import { useAuthStore } from '../../stores/auth'
import { API_BASE_URL } from '../../utils/api'
const authStore = useAuthStore()
const storeId=authStore.user.storeId
const store = ref({})
const isHaveStore = ref(false)
const isEditing = ref(false)
const showDelModal = ref(false)
const showAddModal = ref(false)
const countdown = ref(3)
const showCountdown = ref(false)
const isDeling = ref(false)
const isAdding = ref(false)

const storeForm = ref({
  storeName: '',
  storeAddress: ''
})

const addStoreForm = ref({
  storeName: '',
  storeAddress: '',
  userId: authStore.user.userId,
})

const avatarInput = ref(null)
const selectedAvatarFile = ref(null)
const avatarPreviewUrl = ref(null)
const storeAvatarUrl = ref('')
const triggerAvatarInput = () => {
  avatarInput.value.click()
}
const handleAvatarChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    selectedAvatarFile.value = file
    avatarPreviewUrl.value = URL.createObjectURL(file)
  }
}
const uploadAvatar = async () => {
  if (!selectedAvatarFile.value) return
  const formData = new FormData()
  formData.append('file', selectedAvatarFile.value)
  formData.append('storeId', storeId)
  try {
    const response = await fetch(`${API_BASE_URL}/store/avatar/upload`, {
      method: 'POST',
      headers: {
        'token': localStorage.getItem('token')
      },
      body: formData
    })
    const data = await response.json()
    if (data.code) {
      alert('头像上传成功')
      loadStore()
      getStoreAvatar()
      selectedAvatarFile.value = null
      avatarPreviewUrl.value && URL.revokeObjectURL(avatarPreviewUrl.value)
      avatarPreviewUrl.value = null
    } else {
      alert('头像上传失败：' + data.msg)
    }
  } catch (error) {
    alert('头像上传失败')
    console.error(error)
  }
}

// 展示图上传逻辑
const selectedFiles = ref([])
const previewUrls = ref([])
const handleFileSelect = (event) => {
  const files = Array.from(event.target.files)
  if (selectedFiles.value.length + files.length > 5) {
    alert('最多只能上传5张图片')
    return
  }
  files.forEach(file => {
    if (file.type.startsWith('image/')) {
      selectedFiles.value.push(file)
      previewUrls.value.push(URL.createObjectURL(file))
    }
  })
}
const removeImage = (index) => {
  URL.revokeObjectURL(previewUrls.value[index])
  selectedFiles.value.splice(index, 1)
  previewUrls.value.splice(index, 1)
}
const storePictures = ref([])
const getStorePictures = async () => {
  if (!storeId) return
  try {
    const response = await fetch(`${API_BASE_URL}/store/pictures/get/${storeId}`, {
      method: 'GET',
      headers: {
        'token': localStorage.getItem('token')
      }
    })
    const data = await response.json()
    if (data.code && Array.isArray(data.data)) {
      storePictures.value = data.data
    } else {
      storePictures.value = []
    }
  } catch (error) {
    storePictures.value = []
    console.error('获取展示图失败', error)
  }
}
const uploadImages = async () => {
  if (selectedFiles.value.length === 0) return
  const formData = new FormData()
  selectedFiles.value.forEach(file => {
    formData.append('pictures', file)
  })
  formData.append('storeId', storeId)
  try {
    const response = await fetch(`${API_BASE_URL}/store/pictures/upload`, {
      method: 'POST',
      headers: {
        'token': localStorage.getItem('token')
      },
      body: formData
    })
    const data = await response.json()
    if (data.code) {
      alert('展示图上传成功')
      // 清空选择
      previewUrls.value.forEach(url => URL.revokeObjectURL(url))
      selectedFiles.value = []
      previewUrls.value = []
      loadStore()
      getStorePictures()
    } else {
      alert('展示图上传失败：' + data.msg)
    }
  } catch (error) {
    alert('展示图上传失败')
    console.error(error)
  }
}

const startEditing = () => {
  storeForm.value = {
    storeName: store.value.storeName,
    storeAddress: store.value.storeAddress
  }
  isEditing.value = true
}

const cancelEditing = () => {
  isEditing.value = false
}

const saveStore = async () => {
  try {
    const storeInfo=ref({
      storeId:storeId,
      storeName:storeForm.value.storeName,
      storeAddress:storeForm.value.storeAddress
    })
    const response = await api.put("/store/updateStore", storeInfo.value)
    if(response.code === 1) {
      loadStore()
      isEditing.value = false
    }
    else{
      alert(response.msg)
    }
  } catch (error) {
    console.error('更新店铺信息出错:', error)
  }
}
const handleAddStore = async () => {
  try {
    const response = await api.post('/store/add', addStoreForm.value)
    if(response.code === 1) 
    {
      showAddModal.value = false
      isAdding.value = true
      showCountdown.value = true
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
          authStore.logout()
          window.location.href = '/login'
        }
      }, 1000)
    }
  } catch (error) {
    console.error('添加店铺失败:', error)
  }
}

const handleDeleteStore = async () => {
  try {
    const response = await api.delete(`/store/deleteStore/${storeId}`)
    if(response.code === 1) {
      showDelModal.value = false
      isDeling.value = true
      showCountdown.value = true
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
          authStore.logout()
          window.location.href = '/login'
        }
      }, 1000)
    }
  } catch (error) {
    console.error('删除店铺失败:', error)
  }
}

const closeCountdown = () => {
  showCountdown.value = false
  countdown.value = 3
  authStore.logout()
  window.location.href = '/login'
}

const getStoreAvatar = async () => {
  if (!storeId) return
  try {
    const response = await api.get(`/store/avatar/get/${storeId}`)
    if (response.code) {
      storeAvatarUrl.value = response.data
    } else {
      storeAvatarUrl.value = ''
    }
  } catch (error) {
    storeAvatarUrl.value = ''
    console.error('获取店铺头像失败', error)
  }
}

const loadStore = async () => {
  if(storeId){
    try {
      const response = await api.get(`/store/getStore/${storeId}`)
      if(response.code===1){
        store.value = response.data
        isHaveStore.value = true
        getStorePictures()
      }else{
        isHaveStore.value = false
        storePictures.value = []
      }
    } catch (error) {
      console.error('获取店铺信息失败:', error)
      storePictures.value = []
    }
  }
  else{
    isHaveStore.value = false
    storePictures.value = []
  }
}

const confirmDeletePicture = (url) => {
  if (confirm('确定要删除这张展示图吗？')) {
    deleteStorePicture(url)
  }
}
const deleteStorePicture = async (url) => {
  const formData = new FormData()
  const urls=[]
  urls.push(url)
  //不清楚为什么必须用formdata，用json不行
  formData.append('urls', urls)
  formData.append('storeId', storeId)
  try {

    const response = await fetch(`${API_BASE_URL}/store/pictures/delete`, {
      method: 'DELETE',
      headers: {
        'token': localStorage.getItem('token')
      },
      body: formData
    })
    const data = await response.json()
    if (data.code) {
      alert('删除成功')
      getStorePictures()
    } else {
      alert('删除失败：' + data.msg)
    }
  } catch (error) {
    alert('删除失败')
    console.error(error)
  }
}

onMounted(() => {
  loadStore()
  getStoreAvatar()
})
</script>
