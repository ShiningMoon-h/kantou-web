<!-- TODO:我的评论添加订单号-->
<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="评论" subtitle="看看大家的评论">
        <template #actions>
          <div class="flex items-center space-x-4">
            <select v-model="filterStore" class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500">
              <option value="">所有店铺</option>
              <option v-for="store in stores" :key="store.storeId" :value="store.storeId">
                {{ store.storeName }}
              </option>
            </select>
            <select v-model="filterService" class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500">
              <option value="">所有服务</option>
              <option v-for="service in uniqueServices" :key="service" :value="service">
                {{ service }}
              </option>
            </select>
            <select v-model="sortBy" class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500">
              <option value="time">按时间排序</option>
              <option value="rating">按评分排序</option>
            </select>
            <button
              @click="toggleMyComments"
              class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
              :class="showMyComments ? 'bg-primary-500 text-white' : 'bg-white text-gray-700'"
            >
              {{ showMyComments ? '查看全部' : '我的评论' }}
            </button>
          </div>
        </template>
      </PageHeader>

      <main class="p-6">
        <div class="bg-white rounded-lg shadow">
          <div class="p-6">
            <!-- 加载状态 -->
            <div v-if="isLoading" class="text-center py-12">
              <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-500 mx-auto"></div>
              <p class="text-gray-500 mt-4">正在加载评论...</p>
            </div>

            <!-- 评论列表 -->
            <div v-else class="space-y-6">
              <div 
                v-for="comment in filteredComments" 
                :key="comment.comId"
                class="border border-gray-200 rounded-lg p-6"
              >
                <!-- 评论内容 -->
                <div class="flex items-start justify-between">
                  <div class="flex items-start space-x-4">
                    <div class="w-12 h-12 bg-gray-300 rounded-full flex items-center justify-center overflow-hidden">
                      <img 
                        v-if="comment.avatarUrl"
                        :src="comment.avatarUrl"
                        class="w-full h-full object-cover"
                        alt="用户头像"
                      />
                      <UserIcon v-else class="w-6 h-6 text-gray-600" />
                    </div>
                    <div class="flex-1">
                      <div class="flex items-center space-x-2 mb-2">
                        <span class="font-medium text-gray-900">{{ comment.userName }}</span>
                        <span class="text-sm text-gray-500">{{ comment.comTime }}</span>
                        <div class="flex items-center">
                          <span v-for="i in 5" :key="i" class="text-yellow-400">
                            {{ i <= comment.comLevel ? '★' : '☆' }}
                          </span>
                        </div>
                      </div>
                      <p v-if="!comment.isEditing" class="text-gray-700 mb-2">{{ comment.comInfo }}</p>
                      <div v-else class="mb-2">
                        <textarea
                          v-model="comment.editingContent"
                          class="w-full p-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
                          rows="3"
                        ></textarea>
                        <div class="mt-2">
                          <label class="block text-sm font-medium text-gray-700 mb-1">评分</label>
                          <div class="flex items-center space-x-1">
                            <span 
                              v-for="i in 5" 
                              :key="i" 
                              class="text-2xl cursor-pointer"
                              :class="i <= comment.editingLevel ? 'text-yellow-400' : 'text-gray-300'"
                              @click="comment.editingLevel = i"
                            >
                              ★
                            </span>
                          </div>
                        </div>
                        <div class="flex justify-end space-x-2 mt-2">
                          <button
                            @click="cancelEdit(comment)"
                            class="px-3 py-1 text-sm text-gray-600 hover:text-gray-800"
                          >
                            取消
                          </button>
                          <button
                            @click="saveEdit(comment)"
                            class="px-3 py-1 text-sm bg-primary-500 text-white rounded hover:bg-primary-600"
                          >
                            保存
                          </button>
                        </div>
                      </div>

                      <!-- 评论图片 -->
                      <div v-if="comment.images && comment.images.length > 0" class="mt-4 grid grid-cols-4 gap-2">
                        <div 
                          v-for="(image, index) in comment.images" 
                          :key="index"
                          class="aspect-square cursor-pointer relative group"
                          @click="previewImage(image)"
                        >
                          <img 
                            :src="image" 
                            class="w-full h-full object-cover rounded-lg"
                            alt="评论图片"
                          />
<!-- 删除图片功能异常，暂时注释 --> 
                          <button
                            v-if="comment.isEditing"
                            @click.stop="confirmDeleteCommentImage(comment,image)"
                            class="absolute top-1 right-1 bg-red-500 text-white rounded-full p-1 opacity-80 hover:opacity-100 z-10"
                            title="删除"
                          >×</button> 
<!-- 删除图片功能异常，暂时注释 -->
                        </div>
                        <!-- 编辑时显示上传新图片按钮 -->
                        <label v-if="comment.isEditing && (comment.images.length < 5)" class="aspect-square border-2 border-dashed border-gray-300 rounded-lg flex items-center justify-center cursor-pointer hover:border-primary-500 hover:bg-gray-50 relative">
                          <input type="file" accept="image/*" multiple class="hidden" @change="e => openEditUploadModal(e, comment)" />
                          <span class="text-gray-400 text-2xl">+</span>
                        </label>
                      </div>
                      <!-- 编辑图片上传弹窗 -->
                      <div v-if="showEditUploadModal && editUploadCommentId === comment.comId" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
                        <div class="bg-white rounded-lg p-6 w-[500px] relative">
                          <h3 class="text-lg font-semibold mb-4">上传图片（最多5张）</h3>
                          <div class="grid grid-cols-5 gap-2 mb-4">
                            <div v-for="(url, idx) in editUploadPreviewUrls" :key="idx" class="relative aspect-square">
                              <img :src="url" class="w-full h-full object-cover rounded-lg" />
                              <button @click="removeEditUploadImage(idx)" class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 hover:bg-red-600"><XMarkIcon class="w-4 h-4" /></button>
                            </div>
                            <label v-if="editUploadPreviewUrls.length < 5" class="aspect-square border-2 border-dashed border-gray-300 rounded-lg flex items-center justify-center cursor-pointer hover:border-primary-500 hover:bg-gray-50">
                              <input type="file" accept="image/*" multiple class="hidden" @change="handleEditUploadFileSelect" />
                              <span class="text-gray-400 text-2xl">+</span>
                            </label>
                          </div>
                          <div class="flex justify-end space-x-3">
                            <button @click="closeEditUploadModal" class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50">取消</button>
                            <button @click="confirmEditUpload(comment)" class="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700" :disabled="editUploadFiles.length === 0">确认上传</button>
                          </div>
                          <button @click="closeEditUploadModal" class="absolute top-2 right-2 text-gray-400 hover:text-gray-700"><XMarkIcon class="w-6 h-6" /></button>
                        </div>
                      </div>
                      <div class="text-sm text-gray-500">
                        <span>店铺：{{ comment.storeName }}</span>
                        <span class="mx-2">|</span>
                        <span>服务：{{ comment.serveName }}</span>
                        <span class="mx-2">|</span>
                        <span>发型师：{{ comment.workName }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="relative">
                    <button
                      @click.stop="toggleOptions(comment)"
                      class="p-2 text-gray-500 hover:text-gray-700 rounded-full hover:bg-gray-100"
                    >
                      <EllipsisHorizontalIcon class="w-5 h-5" />
                    </button>
                    <!-- 更多选项菜单 -->
                    <div
                      v-if="comment.showOptions"
                      class="absolute right-0 mt-2 w-48 bg-white rounded-md shadow-lg z-10 border border-gray-200"
                      @click.stop
                    >
                      <div class="py-1">
                        <button
                          @click="toggleLike(comment)"
                          class="w-full px-4 py-2 text-left text-sm hover:bg-gray-100 flex items-center space-x-2"
                        >
                          <HeartIcon
                            :class="[
                              'w-4 h-4',
                              comment.liked ? 'text-red-500 fill-current' : 'text-gray-400'
                            ]"
                          />
                          <span>{{ comment.liked ? '取消点赞' : '点赞' }}</span>
                        </button>
                        <button
                          v-if="Number(comment.userId) === Number(authStore.user?.userId)"
                          @click="startEdit(comment)"
                          class="w-full px-4 py-2 text-left text-sm hover:bg-gray-100 flex items-center space-x-2"
                        >
                          <PencilIcon class="w-4 h-4 text-gray-400" />
                          <span>编辑</span>
                        </button>
                        <button
                          v-if="Number(comment.userId) === Number(authStore.user?.userId)"
                          @click="deleteComment(comment.comId)"
                          class="w-full px-4 py-2 text-left text-sm hover:bg-gray-100 flex items-center space-x-2 text-red-600"
                        >
                          <TrashIcon class="w-4 h-4" />
                          <span>删除</span>
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <!-- 空状态 -->
            <div v-if="!isLoading && filteredComments.length === 0" class="text-center py-12">
              <ChatBubbleLeftRightIcon class="w-16 h-16 text-gray-300 mx-auto mb-4" />
              <p class="text-gray-500 text-lg">暂无评论</p>
            </div>
          </div>
        </div>
      </main>

      <!-- 图片预览弹窗 -->
      <div 
        v-if="showImagePreview" 
        class="fixed inset-0 bg-black bg-opacity-75 flex items-center justify-center z-50"
        @click="closePreview"
      >
        <div class="relative max-w-4xl max-h-[90vh] p-4">
          <button 
            @click="closePreview"
            class="absolute top-2 right-2 text-white hover:text-gray-300"
          >
            <XMarkIcon class="w-6 h-6" />
          </button>
          <img 
            :src="currentPreviewImage" 
            class="max-w-full max-h-[80vh] object-contain"
            alt="预览图片"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { 
  UserIcon, 
  ChatBubbleLeftRightIcon,
  EllipsisHorizontalIcon,
  HeartIcon,
  PencilIcon,
  TrashIcon,
  XMarkIcon
} from '@heroicons/vue/24/outline'
import { useAuthStore } from '../stores/auth'
import Sidebar from '../components/Sidebar.vue'
import PageHeader from '../components/PageHeader.vue'
import { API_BASE_URL,api } from '../utils/api'

const authStore = useAuthStore()

const comments = ref([])
const stores = ref([])
const filterStore = ref('')
const filterService = ref('')
const sortBy = ref('time')
const isLoading = ref(false)
const showMyComments = ref(false)
const userAvatars = ref({}) // 存储用户头像的Map
const showImagePreview = ref(false) // 控制图片预览
const currentPreviewImage = ref('') // 当前预览的图片
const editPreviewImages = ref([])
const editPreviewFiles = ref([])
const editPreviewCommentId = ref(null)
const showEditUploadModal = ref(false)
const editUploadFiles = ref([])
const editUploadPreviewUrls = ref([])
const editUploadCommentId = ref(null)

// 获取所有不重复的服务类型
const uniqueServices = computed(() => {
  const services = new Set()
  comments.value.forEach(comment => {
    if (comment.serveName) {
      services.add(comment.serveName)
    }
  })
  return Array.from(services)
})

// 过滤和排序后的评论
const filteredComments = computed(() => {
  let filtered = comments.value

  // 按店铺筛选
  if (filterStore.value) {
    filtered = filtered.filter(comment => comment.storeId === Number(filterStore.value))
  }

  // 按服务类型筛选
  if (filterService.value) {
    filtered = filtered.filter(comment => comment.serveName === filterService.value)
  }

  // 如果是查看我的评论，则筛选当前用户的评论
  if (showMyComments.value) {
    filtered = filtered.filter(comment => Number(comment.userId) === Number(authStore.user.userId))
  }

  // 排序
  filtered = [...filtered].sort((a, b) => {
    if (sortBy.value === 'time') {
      return new Date(b.comTime) - new Date(a.comTime)
    } else if (sortBy.value === 'rating') {
      return b.comLevel - a.comLevel
    }
    return 0
  })

  return filtered
})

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

// 获取评论图片
const getCommentImages = async (comId) => {
  try {
    const response = await api.get(`/cmt/pictures/get/${comId}`)
    if (response.code) {
      return response.data
    }
  } catch (error) {
    console.error('获取评论图片失败:', error)
  }
  return []
}

// 更多选项显示
const toggleOptions = (comment) => {
  // 先关闭所有其他评论的选项菜单
  comments.value.forEach(c => {
    if (c !== comment) {
      c.showOptions = false
    }
  })
  // 切换当前评论的选项菜单
  comment.showOptions = !comment.showOptions
}

// 切换点赞状态
const toggleLike = (comment) => {
  comment.liked = !comment.liked
  // TODO: 调用后端API保存点赞状态
}

// 开始编辑评论
const startEdit = (comment) => {
  comment.isEditing = true
  comment.editingContent = comment.comInfo
  comment.editingLevel = comment.comLevel
  comment.showOptions = false
}

// 取消编辑
const cancelEdit = (comment) => {
  comment.isEditing = false
  comment.editingContent = ''
  comment.editingLevel = comment.comLevel
}

// 保存编辑
const saveEdit = async (comment) => {
  try {
    const date = new Date()
    const day = date.toLocaleString().split(' ')[0]
    const ISOday = day.split('/')[0]+'-'+day.split('/')[1]+'-'+day.split('/')[2]
    const time = date.toLocaleString().split(' ')[1]
    const hourmin = time.split(':')[0]+':'+time.split(':')[1]
    const currentTime = ISOday+' '+hourmin
    const response = await api.put('/comment/update', {
      comId: comment.comId,
      comInfo: comment.editingContent,
      comLevel: comment.editingLevel,
      comTime: currentTime
    })

    if (response.code === 1) {
      comment.comInfo = comment.editingContent
      comment.comLevel = comment.editingLevel
      comment.comTime = currentTime
      comment.isEditing = false
      comment.editingContent = ''
      comment.editingLevel = comment.comLevel
    } else {
      alert('修改失败：' + response.msg)
    }
  } catch (error) {
    console.error('修改评论失败:', error)
    alert('修改失败，请稍后重试')
  }
}

// 切换查看我的评论
const toggleMyComments = () => {
  showMyComments.value = !showMyComments.value
}

// 预览图片
const previewImage = (imageUrl) => {
  currentPreviewImage.value = imageUrl
  showImagePreview.value = true
}

// 关闭预览
const closePreview = () => {
  showImagePreview.value = false
  currentPreviewImage.value = ''
}

// 加载评论数据
const loadComments = async () => {
  isLoading.value = true
  try {
    // 加载所有评论
    if (!filterStore.value) {
      const allComments = []
      for (const store of stores.value) {
        try {
          const commentsRes = await api.get(`/comment/get/${store.storeId}`)
          if (commentsRes.code === 1 && Array.isArray(commentsRes.data)) {
            const storeComments = await Promise.all(commentsRes.data.map(async comment => {
              const [avatarUrl, images] = await Promise.all([
                getUserAvatar(comment.userId),
                getCommentImages(comment.comId)
              ])
              return {
                ...comment,
                storeName: store.storeName,
                comTime: new Date(comment.comTime).toLocaleString(),
                showOptions: false,
                isEditing: false,
                editingContent: '',
                liked: false,
                avatarUrl,
                images
              }
            }))
            allComments.push(...storeComments)
          }
        } catch (error) {
          console.error(`获取店铺 ${store.storeName} 的评论失败:`, error)
          continue
        }
      }
      comments.value = allComments.sort((a, b) => 
        new Date(b.comTime) - new Date(a.comTime)
      )
    } else {
      const commentsRes = await api.get(`/comment/get/${filterStore.value}`)
      if (commentsRes.code === 1 && Array.isArray(commentsRes.data)) {
        comments.value = await Promise.all(commentsRes.data.map(async comment => {
          const [avatarUrl, images] = await Promise.all([
            getUserAvatar(comment.userId),
            getCommentImages(comment.comId)
          ])
          return {
            ...comment,
            comTime: new Date(comment.comTime).toLocaleString(),
            showOptions: false,
            isEditing: false,
            editingContent: '',
            liked: false,
            avatarUrl,
            images
          }
        }))
      } else {
        console.error('加载评论失败:', commentsRes.msg)
      }
    }
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    isLoading.value = false
  }
}

// 页面加载时初始化
onMounted(async () => {
  try {
    // 获取店铺列表
    const storesRes = await api.get('/store/getAll')
    stores.value = storesRes.data
    
    // 默认选择"所有店铺"并加载评论
    filterStore.value = ''
    await loadComments()
  } catch (error) {
    console.error('加载数据失败:', error)
  }
})

// 监听店铺筛选变化
watch(filterStore, async (newValue) => {
  await loadComments()
})

// 监听服务类型筛选变化
watch(filterService, () => {
  // 不需要重新加载数据，只需要重新过滤
})

// 删除评论
const deleteComment = async (comId) => {
  if (confirm('确定要删除这条评论吗？')) {
    try {
      const response = await api.delete(`/comment/delete/${authStore.user.userId}/${comId}`)
      if (response.code === 1) {
        comments.value = comments.value.filter(c => c.comId !== comId)
      } else {
        alert('删除失败：' + response.msg)
      }
    } catch (error) {
      console.error('删除评论失败:', error)
      alert('删除失败，请稍后重试')
    }
  }
}

// 添加点击空白处关闭选项菜单的功能
const closeOptionsOnClickOutside = (event) => {
  // 如果点击的不是选项按钮或菜单内的元素，则关闭所有选项菜单
  const isClickOnOptions = event.target.closest('.relative')
  if (!isClickOnOptions) {
    comments.value.forEach(comment => {
      comment.showOptions = false
    })
  }
}

// 在组件挂载时添加事件监听
onMounted(() => {
  document.addEventListener('click', closeOptionsOnClickOutside)
})

// 在组件卸载时移除事件监听
onUnmounted(() => {
  document.removeEventListener('click', closeOptionsOnClickOutside)
})

const confirmDeleteCommentImage = (comment, image) => {
  if (confirm('确定要删除这张评论图片吗？')) {
    deleteCommentImage(comment, image)
  }
}

const deleteCommentImage = async (comment, image) => {
  try {
    const urls = []
    urls.push(image)
    const formData = new FormData()
    formData.append('comId', comment.comId)
    formData.append('oldUrls', urls)
    formData.append('pictures', [])
    const response = await fetch(`${API_BASE_URL}/cmt/pictures/update`, {
      method: 'PUT',
      headers: {
        'token': localStorage.getItem('token')
      },
      body: formData
    })
    const data = await response.json()
    if (data.code) {
      alert('删除成功')
      await loadComments()
    } else {
      alert('删除失败：' + data.msg)
    }
  } catch (error) {
    alert('删除失败')
    console.error(error)
  }
}

const openEditUploadModal = (event, comment) => {
  const files = Array.from(event.target.files)
  if (!files.length) return
  if (comment.images.length + files.length > 5) {
    alert('最多只能上传5张图片')
    return
  }
  editUploadFiles.value = files
  editUploadPreviewUrls.value = files.map(file => URL.createObjectURL(file))
  editUploadCommentId.value = comment.comId
  showEditUploadModal.value = true
  // 清空input值，避免同一文件无法重复选择
  event.target.value = ''
}

const handleEditUploadFileSelect = (event) => {
  const files = Array.from(event.target.files)
  if (!files.length) return
  if (editUploadFiles.value.length + files.length > 5) {
    alert('最多只能上传5张图片')
    return
  }
  files.forEach(file => {
    editUploadFiles.value.push(file)
    editUploadPreviewUrls.value.push(URL.createObjectURL(file))
  })
  event.target.value = ''
}

const removeEditUploadImage = (idx) => {
  URL.revokeObjectURL(editUploadPreviewUrls.value[idx])
  editUploadFiles.value.splice(idx, 1)
  editUploadPreviewUrls.value.splice(idx, 1)
}

const closeEditUploadModal = () => {
  editUploadPreviewUrls.value.forEach(url => URL.revokeObjectURL(url))
  editUploadFiles.value = []
  editUploadPreviewUrls.value = []
  editUploadCommentId.value = null
  showEditUploadModal.value = false
}

const confirmEditUpload = async (comment) => {
  if (!editUploadFiles.value.length) return
  const formData = new FormData()
  editUploadFiles.value.forEach(file => {
    formData.append('pictures', file)
  })
  formData.append('comId', comment.comId)
  try {
    const response = await fetch(`${API_BASE_URL}/cmt/pictures/upload`, {
      method: 'POST',
      headers: {
        'token': localStorage.getItem('token')
      },
      body: formData
    })
    const data = await response.json()
    if (data.code) {
      alert('图片上传成功')
      await loadComments()
    } else {
      alert('图片上传失败：' + data.msg)
    }
  } catch (error) {
    alert('图片上传失败')
    console.error(error)
  } finally {
    closeEditUploadModal()
  }
}
</script>

