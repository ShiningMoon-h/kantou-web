<template>
  <div class="flex min-h-screen bg-gray-50">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="首页" subtitle="ai智能发型推荐&最近消息&订单一览" />

      <div class="p-8 space-y-8">
        <div class="bg-white rounded-xl shadow-md overflow-hidden mb-8">
          <div class="p-6 bg-gradient-to-r from-indigo-500 to-purple-600 text-white">
            <div class="flex items-center justify-between">
              <div>
                <h2 class="text-2xl font-bold">欢迎使用智剪平台</h2>
                <p class="mt-2 opacity-90">本月有{{ stats.monthlyBookings }}个预约，今日有{{ stats.pendingServices }}个服务</p>
              </div>
              <div class="bg-white/20 p-3 rounded-full">
                <BuildingStorefrontIcon class="h-8 w-8" />
              </div>
            </div>
          </div>
          <div class="p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
            <StatCard
                title="近期预约"
                :value="stats.monthlyBookings"
                icon="calendar"
                color="text-blue-500"
                bg="bg-blue-50"
            />
            <StatCard
                title="今日理发店"
                :value="todayOrders[0]?.storeName||'无'"
                icon="clock"
                color="text-amber-500"
                bg="bg-amber-50"
            />
            <StatCard
                title="本月支出"
                :value="'￥'+stats.monthlySpending"
                icon="currency-yen"
                color="text-emerald-500"
                bg="bg-emerald-50"
            />
          </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <!-- 近期预约 -->
          <div class="lg:col-span-2">
            <div class="bg-white rounded-xl shadow-md overflow-hidden h-full">
              <div class="px-6 py-4 border-b border-gray-100">
                <h3 class="text-lg font-semibold flex items-center">
                  <ClockIcon class="h-5 w-5 mr-2 text-amber-500" />
                  近期预约
                </h3>
              </div>
              <div class="divide-y divide-gray-100">
                <div
                    v-for="order in recentOrders"
                    :key="order.orderId"
                    class="px-6 py-4 hover:bg-gray-50 transition-colors"
                >
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="font-medium">{{ order.beginTime }}</p>
                      <p class="text-gray-600 mt-1">{{ order.workName }}</p>
                      <div class="flex flex-wrap gap-1 mt-2">
                        <span class="px-2 py-1 text-xs rounded-full bg-indigo-50 text-indigo-600">
                          {{ order.serveName }}
                        </span>
                      </div>
                    </div>
                    <span :class="getStatusClass(order.isPreorder)" class="px-3 py-1 rounded-full text-sm">
                      {{ getStatusText(order.isPreorder) }}
                    </span>
                  </div>
                </div>
              </div>
              <div class="px-6 py-4 text-center border-t border-gray-100">
                <button @click="router.push('/my')" class="text-indigo-600 hover:text-indigo-800 text-sm font-medium">
                  查看全部预约 →
                </button>
              </div>
            </div>
          </div>

          <div class="bg-white rounded-xl shadow-md overflow-hidden h-full">
            <div class="px-6 py-4 border-b border-gray-100">
              <h3 class="text-lg font-semibold flex items-center">
                <MegaphoneIcon class="h-5 w-5 mr-2 text-blue-500" />
                系统消息
              </h3>
            </div>
            <div class="p-6">
              <div
                  v-for="(message, index) in systemMessages"
                  :key="index"
                  class="mb-4 pb-4 border-b border-gray-100 last:border-0 last:mb-0 last:pb-0"
              >
                <p class="font-medium">{{ message.title }}</p>
                <p class="text-sm text-gray-500 mt-1">{{ message.content }}</p>
                <p class="text-xs text-gray-400 mt-2">{{ message.time }}</p>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-md overflow-hidden">
          <div class="px-6 py-4 border-b border-gray-100">
            <h3 class="text-lg font-semibold flex items-center">
              <PhotoIcon class="h-5 w-5 mr-2 text-purple-500" />
              脸型分析与发型推荐
            </h3>
          </div>
          <div class="p-6 grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <div class="space-y-4">
                <input
                    type="file"
                    id="faceImage"
                    accept="image/*"
                    class="hidden"
                    @change="handleImageUpload"
                >
                <label
                    for="faceImage"
                    class="inline-flex items-center justify-center w-full px-4 py-3 bg-indigo-50 border border-indigo-100 rounded-lg cursor-pointer hover:bg-indigo-100 transition-colors"
                >
                  <PhotoIcon class="h-5 w-5 mr-2 text-indigo-600" />
                  <span class="text-indigo-700 font-medium">上传人脸照片</span>
                </label>

                <div v-if="selectedImage" class="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg">
                  <PhotoIcon class="h-8 w-8 text-gray-400 flex-shrink-0" />
                  <div class="truncate">
                    <p class="text-sm font-medium text-gray-900 truncate">{{ selectedImage.name }}</p>
                    <p class="text-xs text-gray-500">{{ (selectedImage.size / 1024).toFixed(1) }} KB</p>
                  </div>
                  <button
                      @click.stop="removeImage"
                      class="ml-auto p-1 text-gray-400 hover:text-gray-600"
                  >
                    <XMarkIcon class="h-5 w-5" />
                  </button>
                </div>
              </div>

              <button
                  @click="analyzeFaceAndRecommendHairstyle"
                  :disabled="!selectedImage || isAnalyzing"
                  class="mt-4 w-full bg-indigo-600 hover:bg-indigo-700 text-white py-2 px-4 rounded-md disabled:bg-indigo-300 transition-colors flex items-center justify-center"
              >
                <svg v-if="isAnalyzing" class="animate-spin -ml-1 mr-2 h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                {{ isAnalyzing ? '分析中...' : '分析脸型并推荐发型' }}
              </button>
            </div>

            <div v-if="analysisResult" class="bg-gray-50 p-4 rounded-lg">
              <div class="flex items-center justify-between mb-4">
                <h4 class="font-medium text-gray-800">分析结果</h4>
                <span class="text-xs px-2 py-1 rounded-full" :class="confidenceClass">
                  置信度: {{ analysisResult.confidence }}%
                </span>
              </div>

              <div class="space-y-3">
                <div v-for="(item, index) in analysisResult.details" :key="index" class="flex items-start">
                  <span class="bg-purple-100 text-purple-800 text-xs px-2 py-1 rounded-full mr-2 mt-1">{{ index+1 }}</span>
                  <p class="text-gray-700">{{ item }}</p>
                </div>
              </div>

              <!-- 发型推荐展示 -->
<!--              <div v-if="recommendedHairstyles.length > 0" class="mt-6">
                <div class="flex items-center justify-between mb-3">
                  <h4 class="font-medium text-gray-800">推荐发型</h4>
                  <button
                      @click="showAllHairstyles = !showAllHairstyles"
                      class="text-sm text-indigo-600 hover:text-indigo-800"
                  >
                    {{ showAllHairstyles ? '显示部分' : '查看全部' }}
                  </button>
                </div>
                <div class="grid grid-cols-2 gap-3">
                  <div
                      v-for="(hairstyle, index) in showAllHairstyles ? recommendedHairstyles : recommendedHairstyles.slice(0, 4)"
                      :key="index"
                      class="group"
                  >
                    <div class="relative overflow-hidden rounded-lg bg-white shadow-sm border border-gray-200">
                      <img
                          :src="hairstyle.image"
                          :alt="hairstyle.name"
                          class="w-full h-32 object-cover group-hover:scale-105 transition-transform duration-300"
                      >
                      <div class="p-2">
                        <p class="text-sm font-medium text-center text-gray-800">{{ hairstyle.name }}</p>
                        <p class="text-xs text-center text-gray-500 mt-1">适合{{ hairstyle.suitableFor }}</p>
                      </div>
                      <button
                          @click="bookHairstyle(hairstyle)"
                          class="absolute inset-0 w-full h-full bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all flex items-center justify-center opacity-0 group-hover:opacity-100"
                      >
                        <span class="bg-white px-3 py-1 rounded-full text-sm font-medium shadow-sm">立即预约</span>
                      </button>
                    </div>
                  </div>
                </div>
              </div>-->
            </div>
            <div v-else-if="selectedImage" class="flex items-center justify-center bg-gray-50 rounded-lg">
              <img :src="imagePreview" class="max-h-64 object-contain" alt="上传的人脸照片">
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import {
  BuildingStorefrontIcon,
  ClockIcon,
  MegaphoneIcon,
  PhotoIcon,
  XMarkIcon
} from '@heroicons/vue/24/outline'
import Sidebar from '../components/Sidebar.vue'
import PageHeader from '../components/PageHeader.vue'
import StatCard from '../components/StatCard.vue'
import api from '../utils/api'
import { useRouter } from 'vue-router'
const router = useRouter()
import { useAuthStore } from '../stores/auth'
const authStore = useAuthStore()

// Face++ API 配置
const FACE_API_KEY = 'R_koZcmtZFQiq4kKFDucIUnuSpXgMsGC'
const FACE_API_SECRET = 'QXghmmxmGtEW1iTMEFqb0KSzoiaYqmJ_'
const FACE_API_URL = 'https://api-cn.faceplusplus.com/facepp/v3/detect'
const FACIAL_FEATURES_API_URL = 'https://api-cn.faceplusplus.com/facepp/v1/facialfeatures'

// 图像分析相关状态
const selectedImage = ref(null)
const imagePreview = ref('')
const analysisResult = ref(null)
const isAnalyzing = ref(false)
const recommendedHairstyles = ref([])
const showAllHairstyles = ref(false)

// 计算置信度样式
const confidenceClass = computed(() => {
  if (!analysisResult.value) return ''
  const confidence = analysisResult.value.confidence
  if (confidence >= 80) return 'bg-green-100 text-green-800'
  if (confidence >= 60) return 'bg-yellow-100 text-yellow-800'
  return 'bg-red-100 text-red-800'
})

// 发型数据库
const hairstyleDatabase = {
  '圆脸': {
    'Male': [
      {
        name: '高顶短发',
        image: 'https://images.unsplash.com/photo-1607990283143-e81e7a6209ed?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '圆脸男性',
        description: '增加顶部高度，拉长脸部线条',
        tags: ['短发', '高顶', '现代']
      },
      {
        name: '侧分发型',
        image: 'https://images.unsplash.com/photo-1595476108010-b4d1f102b1b1?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '圆脸男性',
        description: '不对称设计打破圆润感',
        tags: ['侧分', '不对称']
      }
    ],
    'Female': [
      {
        name: '长波浪',
        image: 'https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '圆脸女性',
        description: '纵向线条拉长脸部比例',
        tags: ['长发', '波浪']
      },
      {
        name: '层次长发',
        image: 'https://images.unsplash.com/photo-1519699047748-de8e457a634e?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '圆脸女性',
        description: '增加纵向视觉感',
        tags: ['层次', '长发']
      }
    ]
  },
  '方脸': {
    'Male': [
      {
        name: '纹理短发',
        image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '方脸男性',
        description: '柔和脸部线条',
        tags: ['短发', '纹理']
      },
      {
        name: '渐变发型',
        image: 'https://images.unsplash.com/photo-1530268729831-4b0b9e170218?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '方脸男性',
        description: '平衡下颌角度',
        tags: ['渐变', '短发']
      }
    ],
    'Female': [
      {
        name: '大波浪',
        image: 'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '方脸女性',
        description: '软化下颌线条',
        tags: ['波浪', '长发']
      },
      {
        name: '微卷长发',
        image: 'https://images.unsplash.com/photo-1513201099705-a9746e1e201f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '方脸女性',
        description: '增加柔和感',
        tags: ['微卷', '长发']
      }
    ]
  },
  '长脸': {
    'Male': [
      {
        name: '刘海发型',
        image: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '长脸男性',
        description: '缩短脸部长度',
        tags: ['刘海', '短发']
      },
      {
        name: '蓬松短发',
        image: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '长脸男性',
        description: '增加两侧宽度',
        tags: ['蓬松', '短发']
      }
    ],
    'Female': [
      {
        name: '齐肩卷发',
        image: 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '长脸女性',
        description: '平衡脸部比例',
        tags: ['齐肩', '卷发']
      },
      {
        name: '波浪刘海',
        image: 'https://images.unsplash.com/photo-1492106087820-71f1a00d2b11?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '长脸女性',
        description: '缩短脸部视觉长度',
        tags: ['刘海', '波浪']
      }
    ]
  },
  '椭圆脸': {
    'Male': [
      {
        name: '经典短发',
        image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '椭圆脸男性',
        description: '展现完美脸型轮廓',
        tags: ['经典', '短发']
      },
      {
        name: '侧分发型',
        image: 'https://images.unsplash.com/photo-1595476108010-b4d1f102b1b1?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '椭圆脸男性',
        description: '凸显面部对称性',
        tags: ['侧分', '短发']
      },
      {
        name: '纹理感短发',
        image: 'https://images.unsplash.com/photo-1530268729831-4b0b9e170218?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '椭圆脸男性',
        description: '增加立体感和层次感',
        tags: ['纹理', '短发']
      },
      {
        name: '自然微卷',
        image: 'https://images.unsplash.com/photo-1557853197-ef5b51c27c70?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '椭圆脸男性',
        description: '展现年轻活力',
        tags: ['微卷', '自然']
      }
    ],
    'Female': [
      {
        name: '中长发',
        image: 'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '椭圆脸女性',
        description: '优雅展现脸型优势',
        tags: ['中长', '优雅']
      },
      {
        name: '波浪卷发',
        image: 'https://images.unsplash.com/photo-1513201099705-a9746e1e201f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '椭圆脸女性',
        description: '增加女性柔美感',
        tags: ['波浪', '卷发']
      }
    ]
  },
  '心形脸': {
    'Male': [
      {
        name: '纹理感短发',
        image: 'https://images.unsplash.com/photo-1530268729831-4b0b9e170218?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '心形脸男性',
        description: '平衡额头和下巴',
        tags: ['纹理', '短发']
      }
    ],
    'Female': [
      {
        name: '中长发',
        image: 'https://images.unsplash.com/photo-1513201099705-a9746e1e201f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '心形脸女性',
        description: '软化额头宽度',
        tags: ['中长', '优雅']
      }
    ]
  },
  '未知': {
    'Male': [
      {
        name: '经典短发',
        image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '通用男性发型',
        description: '适合大多数脸型',
        tags: ['经典', '短发']
      },
      {
        name: '现代渐变',
        image: 'https://images.unsplash.com/photo-1530268729831-4b0b9e170218?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '通用男性发型',
        description: '时尚且容易打理',
        tags: ['渐变', '现代']
      }
    ],
    'Female': [
      {
        name: '中长发',
        image: 'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '通用女性发型',
        description: '优雅的选择',
        tags: ['中长', '优雅']
      },
      {
        name: '层次修剪',
        image: 'https://images.unsplash.com/photo-1513201099705-a9746e1e201f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60',
        suitableFor: '通用女性发型',
        description: '增加蓬松感和动感',
        tags: ['层次', '修剪']
      }
    ]
  }
}

// 处理图片上传
const handleImageUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 检查文件类型
  const validTypes = ['image/jpeg', 'image/png']
  if (!validTypes.includes(file.type)) {
    showNotification('error', '格式不支持', '请上传JPG或PNG格式的图片')
    return
  }

  // 检查文件大小（限制2MB）
  if (file.size > 2 * 1024 * 1024) {
    showNotification('error', '文件过大', '图片大小不能超过2MB')
    return
  }

  selectedImage.value = file
  imagePreview.value = URL.createObjectURL(file)
  analysisResult.value = null
  recommendedHairstyles.value = []
}

// 移除已选图片
const removeImage = () => {
  selectedImage.value = null
  imagePreview.value = ''
  analysisResult.value = null
  recommendedHairstyles.value = []
}

// 使用Face++ API分析人脸
const analyzeFaceWithFacePP = async (imageFile) => {
  const formData = new FormData()
  formData.append('api_key', FACE_API_KEY)
  formData.append('api_secret', FACE_API_SECRET)
  formData.append('image_file', imageFile)
  formData.append('return_landmark', '2') // 获取106个关键点
  formData.append('return_attributes', 'gender,age,smiling,headpose,glass,emotion,beauty,skinstatus')

  const response = await fetch(FACE_API_URL, {
    method: 'POST',
    body: formData
  })

  if (!response.ok) {
    const errorData = await response.json()
    throw new Error(errorData.error_message || '人脸分析API请求失败')
  }

  return await response.json()
}

// 使用Face++面部特征分析API
const analyzeFacialFeatures = async (imageFile) => {
  const formData = new FormData()
  formData.append('api_key', FACE_API_KEY)
  formData.append('api_secret', FACE_API_SECRET)
  formData.append('image_file', imageFile)
  formData.append('return_imagereset', '1') // 返回人脸矫正后图片

  const response = await fetch(FACIAL_FEATURES_API_URL, {
    method: 'POST',
    body: formData
  })

  if (!response.ok) {
    const errorData = await response.json()
    throw new Error(errorData.error_message || '面部特征分析API请求失败')
  }

  return await response.json()
}

// 综合脸型分析
const determineFaceShape = (faceData, facialFeaturesData) => {
  try {
    // 优先使用面部特征API返回的脸型
    if (facialFeaturesData?.result?.face?.face_type) {
      const faceType = facialFeaturesData.result.face.face_type
      const confidence = facialFeaturesData.result.face.face_type.confidence || 80

      const faceTypeMap = {
        'pointed_face': '瓜子脸',
        'oval_face': '椭圆脸',
        'diamond_face': '菱形脸',
        'round_face': '圆脸',
        'long_face': '长脸',
        'square_face': '方脸',
        'normal_face': '标准脸'
      }

      return {
        type: faceTypeMap[faceType] || '未知',
        confidence: confidence
      }
    }

    // 如果没有面部特征数据，使用原始算法
    const face = faceData.faces[0]
    const landmarks = face.landmark
    const rectangle = face.face_rectangle

    if (!landmarks) {
      console.warn('未获取到人脸关键点')
      return { type: '未知', confidence: 50 }
    }

    // 获取关键点坐标
    const getLandmark = (key) => landmarks[key] || { x: 0, y: 0 }

    // 1. 计算基本比例
    const faceWidth = rectangle.width
    const faceHeight = rectangle.height
    const faceRatio = faceWidth / faceHeight

    // 2. 获取关键特征点
    const jawLeft = getLandmark('contour_left1')
    const jawRight = getLandmark('contour_right1')
    const chin = getLandmark('contour_chin')
    const foreheadLeft = getLandmark('contour_left6')
    const foreheadRight = getLandmark('contour_right6')

    // 3. 计算各种宽度
    const jawWidth = Math.abs(jawRight.x - jawLeft.x)
    const foreheadWidth = Math.abs(foreheadRight.x - foreheadLeft.x)
    const chinWidth = Math.abs(getLandmark('contour_left9').x - getLandmark('contour_right9').x)

    // 4. 计算关键比例
    const jawToForeheadRatio = jawWidth / foreheadWidth
    const chinToJawRatio = chinWidth / jawWidth

    // 5. 更精确的脸型判断逻辑
    if (faceRatio > 1.3) {
      return { type: '圆脸', confidence: 80 }
    } else if (faceRatio < 0.7) {
      return { type: '长脸', confidence: 80 }
    } else if (chinToJawRatio < 0.6 && jawToForeheadRatio > 1.2) {
      return { type: '心形脸', confidence: 75 }
    } else if (chinToJawRatio > 0.9 && jawToForeheadRatio < 0.85) {
      return { type: '方脸', confidence: 75 }
    } else if (Math.abs(jawToForeheadRatio - 1) < 0.1 && Math.abs(faceRatio - 1) < 0.1) {
      return { type: '椭圆脸', confidence: 85 }
    }

    return { type: '未知', confidence: 50 }
  } catch (error) {
    console.error('脸型判断错误:', error)
    return { type: '未知', confidence: 50 }
  }
}

// 分析脸型并推荐发型
const analyzeFaceAndRecommendHairstyle = async () => {
  if (!selectedImage.value || isAnalyzing.value) return

  try {
    isAnalyzing.value = true
    loading.show()
    analysisResult.value = null
    recommendedHairstyles.value = []

    // 1. 调用Face++ API分析人脸
    const faceAnalysis = await analyzeFaceWithFacePP(selectedImage.value)

    // 2. 调用面部特征分析API
    const facialFeatures = await analyzeFacialFeatures(selectedImage.value)

    // 检查是否检测到人脸
    if (!faceAnalysis.faces || faceAnalysis.faces.length === 0) {
      throw new Error('未检测到人脸，请上传包含清晰人脸的图片')
    }

    const face = faceAnalysis.faces[0]
    const attributes = face.attributes || {}

    // 3. 确定脸型
    const faceShapeResult = determineFaceShape(faceAnalysis, facialFeatures)
    const faceType = faceShapeResult.type
    const confidence = faceShapeResult.confidence

    const gender = attributes.gender?.value || 'Male'
    const age = attributes.age?.value || 25

    // 4. 获取发型推荐
    const recommendations = getHairstyleRecommendations(faceType, gender, age)

    // 5. 构建结果显示
    analysisResult.value = {
      faceType,
      gender: gender === 'Male' ? '男性' : '女性',
      age,
      confidence,
      details: [
        `检测到脸型: ${faceType}`,
        `性别: ${gender === 'Male' ? '男性' : '女性'}`,
        `年龄: ${age}岁`,
        ...recommendations.text,
        '💡 建议: 预约专业发型师咨询'
      ]
    }

    // 6. 设置推荐发型图片
    recommendedHairstyles.value = recommendations.images

    showNotification('success', '分析成功', '脸型分析和发型推荐完成')

  } catch (error) {
    console.error('分析错误:', error)
    showNotification('error', '分析失败', error.message || '发生未知错误')
    analysisResult.value = {
      details: ['分析失败: ' + (error.message || '未知错误')],
      confidence: 0
    }
  } finally {
    isAnalyzing.value = false
    loading.hide()
  }
}

// 获取发型推荐
const getHairstyleRecommendations = (faceType, gender = 'Male', age = 25) => {
  const genderKey = gender === 'Male' ? 'Male' : 'Female'

  // 如果没有检测到脸型，提供通用推荐
  if (faceType === '未知') {
    return {
      text: [
        '无法准确判断脸型',
        '可能原因：',
        '1. 照片不够清晰',
        '2. 人脸角度不正',
        '3. 光线条件不理想',
        '以下是适合大多数人的发型推荐：'
      ],
      images: hairstyleDatabase['未知'][genderKey]
    }
  }

  // 如果有脸型数据，返回特定推荐
  if (hairstyleDatabase[faceType] && hairstyleDatabase[faceType][genderKey]) {
    const hairstyles = hairstyleDatabase[faceType][genderKey]
    const faceShapeDescriptions = {
      '圆脸': '适合增加顶部高度，拉长脸部线条的发型',
      '方脸': '适合柔和脸部线条，平衡下颌角度的发型',
      '长脸': '适合缩短脸部长度，增加两侧宽度的发型',
      '椭圆脸': '万能脸型，适合几乎所有发型',
      '心形脸': '适合平衡额头和下巴比例的发型',
      '菱形脸': '适合增加额头和下巴宽度的发型',
      '标准脸': '适合大多数发型'
    }

    // 根据年龄调整推荐
    let filteredHairstyles = [...hairstyles]
    if (age < 25) {
      filteredHairstyles = filteredHairstyles.filter(style =>
          style.tags?.includes('年轻') || !style.tags?.includes('成熟')
      )
    } else if (age > 40) {
      filteredHairstyles = filteredHairstyles.filter(style =>
          style.tags?.includes('成熟') || !style.tags?.includes('年轻')
      )
    }

    return {
      text: [
        `🌟 特点: ${faceShapeDescriptions[faceType] || '适合多种发型'}`,
        `💡 推荐: ${filteredHairstyles.slice(0, 2).map(h => h.name).join('、')}`,
        `设计理念: ${filteredHairstyles[0].description}`
      ],
      images: filteredHairstyles
    }
  }

  // 默认返回通用推荐
  return {
    text: ['暂无特定推荐', '建议咨询专业发型师'],
    images: hairstyleDatabase['未知'][genderKey]
  }
}

// 预约发型
const bookHairstyle = (hairstyle) => {
  router.push({
    path: '/booking/new',
    query: {
      service: '定制剪发',
      notes: `客户选择的推荐发型: ${hairstyle.name}`,
      referenceImage: hairstyle.image
    }
  })
}

// 自定义通知组件
const showNotification = (type, title, message) => {
  const notification = document.createElement('div')
  notification.className = `fixed bottom-4 right-4 p-4 rounded-lg shadow-lg text-white ${
      type === 'error' ? 'bg-red-500' :
          type === 'warning' ? 'bg-amber-500' : 'bg-green-500'
  }`
  notification.innerHTML = `
    <div class="flex items-start">
      <div class="ml-3">
        <h3 class="text-sm font-medium">${title}</h3>
        <p class="mt-1 text-sm opacity-90">${message}</p>
      </div>
      <button onclick="this.parentElement.remove()" class="ml-auto opacity-70 hover:opacity-100">
        <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
        </svg>
      </button>
    </div>
  `
  document.body.appendChild(notification)
  setTimeout(() => notification.remove(), 5000)
}

// 自定义加载指示器
const loading = {
  show: () => {
    const loader = document.createElement('div')
    loader.id = 'global-loader'
    loader.className = 'fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50'
    loader.innerHTML = `
      <div class="bg-white p-6 rounded-lg shadow-xl">
        <div class="flex items-center">
          <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-indigo-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
          </svg>
          <span class="text-gray-800">正在分析脸型...</span>
        </div>
      </div>
    `
    document.body.appendChild(loader)
  },
  hide: () => {
    const loader = document.getElementById('global-loader')
    if (loader) loader.remove()
  }
}

// 业务数据
const stats = ref({
  monthlyBookings: 0,
  pendingServices: 0,
  monthlySpending: 0
})

const recentOrders = ref([])
const todayOrders = ref([])
const monthlyOrders = ref([])

const systemMessages = ref([
  {
    title: '系统维护通知',
    content: '本周日凌晨2:00-4:00进行系统维护',
    time: '2小时前'
  },
  {
    title: '新版本发布',
    content: 'v1.2.0版本已发布，新增会员积分功能',
    time: '1天前'
  }
])

// 订单状态
const getStatusText = (status) => {
  const statusMap = {
    1: '未完成',
    0: '已完成',
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classes = {
    1: 'bg-amber-50 text-amber-600',
    0: 'bg-emerald-50 text-emerald-600',
  }
  return classes[status] || 'bg-gray-100 text-gray-600'
}

// 初始化数据
const loadData = async () => {
  const allOrders = await api.get('/user/getOrd', {
    userId: authStore.user.userId,
    isPreorder: 3
  })

  if(allOrders.code){
    const oneMonthAgo = new Date()
    oneMonthAgo.setMonth(new Date().getMonth() - 1)
    const oneMonthLater = new Date()
    oneMonthLater.setMonth(new Date().getMonth() + 1)

    recentOrders.value = allOrders.data.filter(order => {
      const orderDate = new Date(order.beginTime)
      return orderDate <= oneMonthLater && orderDate >= oneMonthAgo
    })
    stats.value.monthlyBookings = recentOrders.value.length

    const today = new Date()
    todayOrders.value = allOrders.data.filter(order => {
      const orderDate = new Date(order.beginTime)
      return orderDate.toISOString().split('T')[0] === today.toISOString().split('T')[0]
    })
    stats.value.pendingServices = todayOrders.value.length

    monthlyOrders.value = allOrders.data.filter(order => {
      const orderDate = new Date(order.beginTime)
      return orderDate.getMonth() === today.getMonth()
    })
    stats.value.monthlySpending = monthlyOrders.value.reduce((sum, order) => sum + order.orderPrice, 0)
  }
}

onMounted(async () => {
  loadData()
  createAiChat({
    appId: "1966460522039676929",
    iconPosition: "bottom-right"
  })
})
</script>

<style>
/* 加载动画 */
@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.animate-spin {
  animation: spin 1s linear infinite;
}

/* 通知动画 */
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.fixed.bottom-4.right-4 {
  animation: fadeInUp 0.3s ease-out;
}

.analysis-item {
  animation: fadeIn 0.5s ease-out;
  animation-fill-mode: both;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.analysis-item:nth-child(1) { animation-delay: 0.1s; }
.analysis-item:nth-child(2) { animation-delay: 0.2s; }
.analysis-item:nth-child(3) { animation-delay: 0.3s; }
.analysis-item:nth-child(4) { animation-delay: 0.4s; }
.analysis-item:nth-child(5) { animation-delay: 0.5s; }

.group:hover .group-hover\:scale-105 {
  transform: scale(1.05);
}
.transition-transform {
  transition-property: transform;
}
.duration-300 {
  transition-duration: 300ms;
}

.group-hover\:bg-opacity-20 {
  transition: background-color 0.3s ease;
}
.group-hover\:opacity-100 {
  transition: opacity 0.3s ease;
}
</style>