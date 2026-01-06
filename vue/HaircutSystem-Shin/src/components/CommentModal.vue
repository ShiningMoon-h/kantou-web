<template>
  <div v-if="show" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
    <div class="relative top-20 mx-auto p-5 border w-[500px] shadow-lg rounded-md bg-white">
      <div class="mt-3">
        <div class="flex justify-between items-center mb-4">
          <h3 class="text-lg font-medium text-gray-900">
            发表评论
          </h3>
          <button @click="close" class="text-gray-400 hover:text-gray-500">
            <span class="sr-only">关闭</span>
            <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <form @submit.prevent="submitComment" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">评分</label>
            <div class="flex items-center space-x-1">
              <span 
                v-for="i in 5" 
                :key="i" 
                class="text-2xl cursor-pointer"
                :class="i <= rating ? 'text-yellow-400' : 'text-gray-300'"
                @click="rating = i"
              >
                ★
              </span>
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">评论内容</label>
            <textarea
              v-model="content"
              required
              rows="4"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500"
              placeholder="请输入您的评论内容..."
            ></textarea>
          </div>

          <!-- 图片上传区域 -->
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">上传图片（最多5张）</label>
            <div class="grid grid-cols-5 gap-2">
              <!-- 已选择的图片预览 -->
              <div 
                v-for="(url, index) in previewUrls" 
                :key="index"
                class="relative aspect-square"
              >
                <img 
                  :src="url" 
                  class="w-full h-full object-cover rounded-lg"
                  alt="预览图片"
                />
                <button
                  @click="removeImage(index)"
                  class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 hover:bg-red-600"
                >
                  <XMarkIcon class="w-4 h-4" />
                </button>
              </div>
              
              <!-- 上传按钮 -->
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
                <PhotoIcon class="w-8 h-8 text-gray-400" />
              </label>
            </div>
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
              提交
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import {api,API_BASE_URL} from '../utils/api'
import { useAuthStore } from '../stores/auth'
import { PhotoIcon, XMarkIcon, UserIcon } from '@heroicons/vue/24/outline'

const props = defineProps({
  show: Boolean,
  order: Object
})

const emit = defineEmits(['close', 'submitted'])

const authStore = useAuthStore()
const rating = ref(5)
const content = ref('')
const selectedFiles = ref([])
const previewUrls = ref([])
const isUploading = ref(false)
const avatarUrl = ref('')

// 获取用户头像
const getUserAvatar = async () => {
  try {
    const type = authStore.user.type==2?'user':'emp'
    const response = await api.get(`/${type}/avatar/get/${authStore.user.userId}`)
    if (response.code) {
      avatarUrl.value = response.data
    }
  } catch (error) {
    console.error('获取用户头像失败:', error)
  }
}

onMounted(() => {
  getUserAvatar()
})

// 处理文件选择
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

// 删除已选择的图片
const removeImage = (index) => {
  URL.revokeObjectURL(previewUrls.value[index])
  selectedFiles.value.splice(index, 1)
  previewUrls.value.splice(index, 1)
}

// 上传图片
const uploadImages = async (comId) => {
  const formData = new FormData()
  selectedFiles.value.forEach(file => {
    formData.append('pictures', file)
  })
  formData.append('comId', comId)

  try {
    const response = await fetch(API_BASE_URL+'/cmt/pictures/upload', {
      method: 'POST',
      headers: {
        'token': authStore.token
      },
      body: formData
    })
    const result = await response.json()
    return result.code === 1
  } catch (error) {
    console.error('上传图片失败:', error)
    return false
  }
}

const close = () => {
  emit('close')
  // 重置表单
  rating.value = 5
  content.value = ''
  // 清理预览URL
  previewUrls.value.forEach(url => URL.revokeObjectURL(url))
  selectedFiles.value = []
  previewUrls.value = []
}

const submitComment = async () => {
  if(props.order.isPreorder) {
    alert('订单未完成，无法评论')
    return
  }
  
  if (isUploading.value) return
  isUploading.value = true

  try {
    const date = new Date()
    const day = date.toLocaleString().split(' ')[0]
    const ISOday = day.split('/')[0]+'-'+day.split('/')[1]+'-'+day.split('/')[2]
    const time = date.toLocaleString().split(' ')[1]
    const hourmin = time.split(':')[0]+':'+time.split(':')[1]
    const commentData = {
      userId: authStore.user.userId,
      storeId: props.order.storeId,
      serveId: props.order.serveId,
      workId: props.order.workId,
      orderId: props.order.orderId,
      comLevel: rating.value,
      comInfo: content.value,
      comTime: ISOday+' '+hourmin
    }

    const response = await api.post('/comment/add', commentData)
    console.log(response)
    if (response.code === 1) {
      // 如果有图片，上传图片
      if (selectedFiles.value.length > 0) {
        const uploadSuccess = await uploadImages(response.data)
        if (!uploadSuccess) {
          alert('评论已提交，但图片上传失败')
        }
      }
      alert('评论提交成功！')
      emit('submitted')
      close()
    } else {
      alert('评论失败：' + response.msg)
    }
  } catch (error) {
    console.error('提交评论失败:', error)
    alert('评论提交失败，请稍后重试')
  } finally {
    isUploading.value = false
  }
}
</script> 