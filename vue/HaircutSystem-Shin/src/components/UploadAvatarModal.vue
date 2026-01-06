<template>
  <div v-if="show" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg p-6 w-96">
      <div class="flex justify-between items-center mb-4">
        <h3 class="text-lg font-semibold">上传头像</h3>
        <button @click="$emit('close')" class="text-gray-500 hover:text-gray-700">
          <XMarkIcon class="w-6 h-6" />
        </button>
      </div>
      
      <div class="space-y-4">
        <div class="flex justify-center">
          <div class="relative">
            <img 
              :src="previewUrl || avatarUrl" 
              class="w-32 h-32 rounded-full object-cover border-2 border-gray-200"
              alt="头像预览"
            />
            <div 
              class="absolute inset-0 flex items-center justify-center bg-black bg-opacity-50 rounded-full opacity-0 hover:opacity-100 transition-opacity cursor-pointer"
              @click="triggerFileInput"
            >
              <CameraIcon class="w-8 h-8 text-white" />
            </div>
          </div>
        </div>

        <input
          type="file"
          ref="fileInput"
          class="hidden"
          accept="image/*"
          @change="handleFileChange"
        />

        <div class="flex justify-end space-x-3">
          <button 
            @click="$emit('close')"
            class="px-4 py-2 text-gray-600 hover:text-gray-800"
          >
            取消
          </button>
          <button 
            @click="handleUpload"
            class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
            :disabled="!selectedFile"
          >
            上传
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { XMarkIcon, CameraIcon } from '@heroicons/vue/24/outline'
import { API_BASE_URL } from '../utils/api'
import { useAuthStore } from '../stores/auth'

const props = defineProps({
  show: Boolean,
  avatarUrl: String
})
const authStore = useAuthStore()
const emit = defineEmits(['close', 'uploaded'])

const fileInput = ref(null)
const selectedFile = ref(null)
const previewUrl = ref(null)

const triggerFileInput = () => {
  fileInput.value.click()
}

const handleFileChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    selectedFile.value = file
    previewUrl.value = URL.createObjectURL(file)
  }
}

const handleUpload = async () => {
  if (!selectedFile.value) return

  const formData = new FormData()
  formData.append('file', selectedFile.value)
  formData.append(authStore.user.type==2?'userId':'workId',authStore.user.userId)
  const type = authStore.user.type==2?'user':'emp'
  try {
    const response = await fetch(`${API_BASE_URL}/${type}/avatar/upload`, {
      method: 'POST',
      headers: {
        'token': localStorage.getItem('token')
      },
      body: formData
    })
    
    const data = await response.json()
    if (data.code) {
      emit('uploaded', data.data.url)
      emit('close')
    }
  } catch (error) {
    console.error('上传失败:', error)
  }
}
</script> 