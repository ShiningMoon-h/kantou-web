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
                <template v-for="(item, index) in analysisResult.details" :key="index">
                  <div v-if="item.trim() !== ''" class="flex items-start">
                    <span class="bg-purple-100 text-purple-800 text-xs px-2 py-1 rounded-full mr-2 mt-1 flex-shrink-0">{{ index+1 }}</span>
                  <p class="text-gray-700">{{ item }}</p>
                </div>
                  <div v-else class="h-2"></div>
                </template>
              </div>

              <!-- 发型推荐展示 -->
              <div v-if="recommendedHairstyles.length > 0" class="mt-6">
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
                  <!-- 将每个发型的多张图片展开为独立卡片显示 -->
                  <template
                      v-for="(hairstyle, hairstyleIndex) in showAllHairstyles ? recommendedHairstyles : recommendedHairstyles.slice(0, 4)"
                      :key="hairstyleIndex"
                  >
                    <div
                        v-for="(img, imgIndex) in getHairstyleImages(hairstyle)"
                        :key="`${hairstyleIndex}-${imgIndex}`"
                        class="group"
                    >
                      <div class="relative overflow-hidden rounded-lg bg-white shadow-sm border border-gray-200">
                        <!-- 每张图片单独显示，点击可放大 -->
                        <img
                            :src="img"
                            :alt="`${hairstyle.name} - 示例${imgIndex + 1}`"
                            @click="openImagePreview(img)"
                            class="w-full h-32 object-cover cursor-pointer group-hover:scale-105 transition-transform duration-300"
                        >
                        <div class="p-2">
                          <p class="text-sm font-medium text-center text-gray-800">{{ hairstyle.name }}</p>
                          <p class="text-xs text-center text-gray-500 mt-1">适合{{ hairstyle.suitableFor }}</p>
                        </div>
                        <!-- 预约按钮，独立在底部 -->
                        <!-- <button
                            @click.stop="bookHairstyle(hairstyle)"
                            class="w-full mt-2 mb-2 mx-2 px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-medium rounded-md transition-colors opacity-0 group-hover:opacity-100"
                        >
                          立即预约
                        </button> -->
                      </div>
                    </div>
                  </template>
                </div>
              </div>
            </div>
            <div v-else-if="selectedImage" class="flex items-center justify-center bg-gray-50 rounded-lg">
              <img :src="imagePreview" class="max-h-64 object-contain" alt="上传的人脸照片">
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <div
        v-if="showImagePreview"
        @click="closeImagePreview"
        class="fixed inset-0 bg-black bg-opacity-75 flex items-center justify-center z-50 p-4"
    >
      <div class="relative max-w-4xl max-h-[90vh] w-full">
        <button
            @click.stop="closeImagePreview"
            class="absolute top-4 right-4 bg-white bg-opacity-80 hover:bg-opacity-100 rounded-full p-2 transition-all z-10"
        >
          <XMarkIcon class="h-6 w-6 text-gray-800" />
        </button>
        <img
            :src="previewImage"
            alt="发型预览"
            class="max-w-full max-h-[90vh] object-contain rounded-lg shadow-2xl mx-auto"
            @click.stop
        >
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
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
import api, { API_BASE_URL } from '../utils/api'
import { useRouter } from 'vue-router'
const router = useRouter()
import { useAuthStore } from '../stores/auth'
const authStore = useAuthStore()

// 图像分析相关状态
const selectedImage = ref(null)
const imagePreview = ref('')
const analysisResult = ref(null)
const isAnalyzing = ref(false)
const recommendedHairstyles = ref([])
const showAllHairstyles = ref(false)

// 图片预览相关状态
const previewImage = ref('')
const showImagePreview = ref(false)

// 计算置信度样式
const confidenceClass = computed(() => {
  if (!analysisResult.value) return ''
  const confidence = analysisResult.value.confidence
  if (confidence >= 80) return 'bg-green-100 text-green-800'
  if (confidence >= 60) return 'bg-yellow-100 text-yellow-800'
  return 'bg-red-100 text-red-800'
})

// 辅助函数：获取发型的图片数组（支持向后兼容）
const getHairstyleImages = (hairstyle) => {
  // 如果存在 images 数组，直接返回
  if (hairstyle.images && Array.isArray(hairstyle.images) && hairstyle.images.length > 0) {
    return hairstyle.images
  }
  // 如果只有 image 字段（向后兼容），转换为数组
  if (hairstyle.image) {
    return [hairstyle.image]
  }
  // 如果都没有，返回空数组
  return []
}

// 辅助函数：获取发型的第一个图片（用于向后兼容）
const getHairstyleImage = (hairstyle) => {
  const images = getHairstyleImages(hairstyle)
  return images.length > 0 ? images[0] : ''
}

// 发型数据库
const hairstyleDatabase = {
  '圆脸': {
    'Male': [
      {
        name: '高顶短发',
        images: [
          '/hairstyles/round-face/male/gaodingduanfa.png',
          '/hairstyles/round-face/male/gaodingduanfa (2).png'
        ],
        suitableFor: '圆脸男性',
        description: '增加顶部高度，拉长脸部线条',
        tags: ['短发', '高顶', '现代']
      },
      {
        name: '侧分发型',
        images: [
          '/hairstyles/round-face/male/cefen.png',
          '/hairstyles/round-face/male/cefen (2).png'
        ],
        suitableFor: '圆脸男性',
        description: '不对称设计打破圆润感',
        tags: ['侧分', '不对称']
      }
    ],
    'Female': [
      {
        name: '长波浪',
        images: [
          '/hairstyles/round-face/female/changbolang.png'
        ],
        suitableFor: '圆脸女性',
        description: '纵向线条拉长脸部比例',
        tags: ['长发', '波浪']
      },
      {
        name: '层次长发',
        images: [
          '/hairstyles/round-face/female/cengcichangfa.png',
          '/hairstyles/round-face/female/cengcichangfa (2).png'
        ],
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
        images: [
          '/hairstyles/square-face/male/wenliduanfa.png',
          '/hairstyles/square-face/male/wenliduanfa (2).png'
        ],
        suitableFor: '方脸男性',
        description: '柔和脸部线条',
        tags: ['短发', '纹理']
      },
      {
        name: '渐变发型',
        images: [
          '/hairstyles/square-face/male/jianbianfaxing.png',
          '/hairstyles/square-face/male/jianbianfaxing (2).png'
        ],
        suitableFor: '方脸男性',
        description: '平衡下颌角度',
        tags: ['渐变', '短发']
      }
    ],
    'Female': [
      {
        name: '大波浪',
        images: [
          '/hairstyles/square-face/female/dabolang.png',
          '/hairstyles/square-face/female/dabolang (2).png'
        ],
        suitableFor: '方脸女性',
        description: '软化下颌线条',
        tags: ['波浪', '长发']
      },
      {
        name: '微卷长发',
        images: [
          '/hairstyles/square-face/female/weijuanchangfa.png',
          '/hairstyles/square-face/female/weijuanchangfa (2).png'
        ],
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
        images: [
          '/hairstyles/long-face/male/liuhaifaxing.png',
          '/hairstyles/long-face/male/liuhaifaxing (2).png'
        ],
        suitableFor: '长脸男性',
        description: '缩短脸部长度',
        tags: ['刘海', '短发']
      },
      {
        name: '蓬松短发',
        images: [
          '/hairstyles/long-face/male/pengsongduanfa.png'
        ],
        suitableFor: '长脸男性',
        description: '增加两侧宽度',
        tags: ['蓬松', '短发']
      }
    ],
    'Female': [
      {
        name: '齐肩卷发',
        images: [
          '/hairstyles/long-face/female/qijianjuanfa.png'
        ],
        suitableFor: '长脸女性',
        description: '平衡脸部比例',
        tags: ['齐肩', '卷发']
      },
      {
        name: '波浪刘海',
        images: [
          '/hairstyles/long-face/female/bolangliuhaif.png'
        ],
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
        images: [
          '/hairstyles/oval-face/male/jingdianduanfa.png'
        ],
        suitableFor: '椭圆脸男性',
        description: '展现完美脸型轮廓',
        tags: ['经典', '短发']
      },
      {
        name: '侧分发型',
        images: [
          '/hairstyles/oval-face/male/cefenfaxing.png'
        ],
        suitableFor: '椭圆脸男性',
        description: '凸显面部对称性',
        tags: ['侧分', '短发']
      },
      {
        name: '纹理感短发',
        images: [
          '/hairstyles/oval-face/male/wenliganduanfa.png'
        ],
        suitableFor: '椭圆脸男性',
        description: '增加立体感和层次感',
        tags: ['纹理', '短发']
      },
      {
        name: '自然微卷',
        images: [
          '/hairstyles/oval-face/male/ziranweijuan.png'
        ],
        suitableFor: '椭圆脸男性',
        description: '展现年轻活力',
        tags: ['微卷', '自然']
      }
    ],
    'Female': [
      {
        name: '中长发',
        images: [
          '/hairstyles/oval-face/female/zhongchangfa.png'
        ],
        suitableFor: '椭圆脸女性',
        description: '优雅展现脸型优势',
        tags: ['中长', '优雅']
      },
      {
        name: '波浪卷发',
        images: [
          '/hairstyles/oval-face/female/bolangjuanfa.png'
        ],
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
        images: [
          '/hairstyles/heart-face/male/wenliganduanfa.png'
        ],
        suitableFor: '心形脸男性',
        description: '平衡额头和下巴',
        tags: ['纹理', '短发']
      }
    ],
    'Female': [
      {
        name: '中长发',
        images: [
          '/hairstyles/heart-face/female/zhongchangfa.png'
        ],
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
        images: [
          '/hairstyles/unknown/male/jingdianduanfa.png'
        ],
        suitableFor: '通用男性发型',
        description: '适合大多数脸型',
        tags: ['经典', '短发']
      },
      {
        name: '现代渐变',
        images: [
          '/hairstyles/unknown/male/xiandaijianbian.png'
        ],
        suitableFor: '通用男性发型',
        description: '时尚且容易打理',
        tags: ['渐变', '现代']
      }
    ],
    'Female': [
      {
        name: '中长发',
        images: [
          '/hairstyles/unknown/female/zhongchangfa.png'
        ],
        suitableFor: '通用女性发型',
        description: '优雅的选择',
        tags: ['中长', '优雅']
      },
      {
        name: '层次修剪',
        images: [
          '/hairstyles/unknown/female/cengcixiujian.png'
        ],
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

// 调用后端接口进行人脸分析（使用百度云API）
const analyzeFaceWithBackend = async (imageFile) => {
  const formData = new FormData()
  formData.append('image', imageFile)

  const token = localStorage.getItem('token')
  const headers = {}
  if (token) {
    headers['token'] = token
  }
  // 不要设置Content-Type，让浏览器自动设置（包含boundary）

  // 使用api.js中导出的API_BASE_URL
  const response = await fetch(`${API_BASE_URL}/image-analyze/analyze`, {
    method: 'POST',
    headers: headers,
    body: formData
  })

  if (!response.ok) {
    throw new Error(`HTTP error! status: ${response.status}`)
  }

  const result = await response.json()

  if (result.code !== 1) {
    throw new Error(result.msg || '人脸分析失败')
  }

  return result.data
}

// 调用AI智能分析百度云返回的人脸数据（二段式AI架构）
const aiAnalyzeFaceData = async (baiduFaceData, allHairstyles) => {
  try {
    console.log('🤖 开始调用AI智能分析人脸数据...')
    const response = await api.post('/image-analyze/ai-analyze', {
      baiduFaceData: baiduFaceData,
      availableHairstyles: allHairstyles
    })

    if (response.code !== 1) {
      throw new Error(response.msg || 'AI分析失败')
    }

    console.log('✅ AI分析成功:', response.data)
    return response.data
  } catch (error) {
    console.error('AI智能分析失败:', error)
    throw error
  }
}

// 调用AI生成个性化推荐描述（保留用于兼容）
const generateAIRecommendation = async (params) => {
  try {
    const response = await api.post('/image-analyze/generate-recommendation', {
      faceType: params.faceType,
      gender: params.gender,
      age: params.age,
      beauty: params.beauty,
      expression: params.expression,
      hairstyles: params.hairstyles
    })

    if (response.code !== 1) {
      throw new Error(response.msg || 'AI生成失败')
  }

    return response.data
  } catch (error) {
    console.error('AI生成推荐描述失败:', error)
    throw error
  }
}

// 从发型数据库中提取所有发型（用于AI选择）
const getAllHairstyles = () => {
  const allStyles = []
  Object.keys(hairstyleDatabase).forEach(faceType => {
    Object.keys(hairstyleDatabase[faceType]).forEach(gender => {
      hairstyleDatabase[faceType][gender].forEach(style => {
        allStyles.push({
          name: style.name,
          description: style.description,
          suitableFor: style.suitableFor,
          tags: style.tags || [],
          // 支持 images 数组，向后兼容 image 字段
          images: style.images || (style.image ? [style.image] : []),
          image: style.image || (style.images && style.images.length > 0 ? style.images[0] : ''), // 向后兼容
          // 保存原始信息，用于后续匹配
          _faceType: faceType,
          _gender: gender
        })
      })
    })
  })
  return allStyles
}

// 根据AI返回的发型名称，从数据库中匹配完整的发型信息
const matchHairstylesByName = (recommendedNames) => {
  const matchedStyles = []
  const allStyles = getAllHairstyles()
  
  recommendedNames.forEach(name => {
    const matched = allStyles.find(style => style.name === name)
    if (matched) {
      matchedStyles.push({
        name: matched.name,
        images: matched.images || (matched.image ? [matched.image] : []),
        image: matched.image || (matched.images && matched.images.length > 0 ? matched.images[0] : ''), // 向后兼容
        suitableFor: matched.suitableFor,
        description: matched.description,
        tags: matched.tags
      })
    } else {
      console.warn(`⚠️ 未找到发型: ${name}`)
    }
  })
  
  return matchedStyles
}

// 从百度云返回结果中解析脸型（百度云直接返回脸型信息）
const determineFaceShape = (faceData) => {
  try {
    if (!faceData || !faceData.faces || faceData.faces.length === 0) {
      console.warn('没有检测到人脸')
      return { type: '未知', confidence: 0 }
    }

    const face = faceData.faces[0]
    const attributes = face.attributes || {}
    const faceShape = attributes.face_shape || {}

    console.log('脸型原始数据:', faceShape)

    // 百度云脸型类型映射（数字类型）
    // type: 0-圆形, 1-椭圆形, 2-方形, 3-三角形, 4-心形, 5-长脸形
    const faceTypeMapByNumber = {
      0: { type: '圆脸', confidence: 85 },
      1: { type: '椭圆脸', confidence: 85 },
      2: { type: '方脸', confidence: 85 },
      3: { type: '心形脸', confidence: 80 },
      4: { type: '心形脸', confidence: 80 },
      5: { type: '长脸', confidence: 85 }
    }

    // 百度云脸型类型映射（字符串类型，如果API返回字符串）
    // 根据百度云API文档，face_shape的type字段可能的值：
    // square(方形), triangle(三角形), oval(椭圆), heart(心形), round(圆形)
    const faceTypeMapByString = {
      'round': '圆脸',
      'oval': '椭圆脸',
      'square': '方脸',
      'triangle': '心形脸',
      'heart': '心形脸',  // 百度云返回heart表示心形脸
      'long': '长脸',
      'diamond': '菱形脸'  // 可能的值
    }

    const type = faceShape.type
    const probability = faceShape.probability || 0.7

    console.log('脸型type值:', type, '类型:', typeof type, '完整faceShape对象:', faceShape)

    // 处理数字类型的脸型
    if (typeof type === 'number' && faceTypeMapByNumber[type]) {
      const result = {
        type: faceTypeMapByNumber[type].type,
        confidence: Math.round(probability * 100)
      }
      console.log('✅ 解析脸型结果（数字）:', result)
      return result
    }

    // 处理字符串类型的脸型（转换为小写匹配）
    if (typeof type === 'string') {
      const typeLower = type.toLowerCase()
      if (faceTypeMapByString[typeLower]) {
        const result = {
          type: faceTypeMapByString[typeLower],
          confidence: Math.round((probability || 0.7) * 100)
        }
        console.log('✅ 解析脸型结果（字符串）:', result, '原始值:', type)
        return result
      } else {
        console.warn('❌ 未找到脸型映射，原始值:', type, '可用映射:', Object.keys(faceTypeMapByString))
      }
    }

    // 如果没有脸型信息，尝试根据关键点计算
    console.warn('无法从face_shape获取脸型，尝试使用关键点计算')
    return calculateFaceShapeByLandmark(face)
  } catch (error) {
    console.error('脸型判断错误:', error)
    console.error('错误堆栈:', error.stack)
    return { type: '未知', confidence: 50 }
  }
}

// 备选方案：根据关键点计算脸型（如果百度云没有返回脸型）
const calculateFaceShapeByLandmark = (face) => {
  try {
    const rectangle = face.face_rectangle || {}
    const landmarks = face.landmark || {}

    if (!rectangle.width || !rectangle.height) {
    return { type: '未知', confidence: 50 }
    }

    const faceWidth = rectangle.width
    const faceHeight = rectangle.height
    const faceRatio = faceWidth / faceHeight

    // 简单判断逻辑
    if (faceRatio > 1.2) {
      return { type: '圆脸', confidence: 70 }
    } else if (faceRatio < 0.75) {
      return { type: '长脸', confidence: 70 }
    } else if (Math.abs(faceRatio - 1) < 0.15) {
      return { type: '椭圆脸', confidence: 75 }
    }

    return { type: '椭圆脸', confidence: 65 }
  } catch (error) {
    return { type: '未知', confidence: 50 }
  }
}

// 分析脸型并推荐发型（使用百度云API）
const analyzeFaceAndRecommendHairstyle = async () => {
  if (!selectedImage.value || isAnalyzing.value) return

  try {
    isAnalyzing.value = true
    loading.show()
    analysisResult.value = null
    recommendedHairstyles.value = []

    // 1. 调用后端接口进行人脸分析（后端使用百度云API）
    const faceAnalysis = await analyzeFaceWithBackend(selectedImage.value)

    // 检查是否检测到人脸
    if (!faceAnalysis.faces || faceAnalysis.faces.length === 0) {
      throw new Error('未检测到人脸，请上传包含清晰人脸的图片')
    }

    const face = faceAnalysis.faces[0]
    const attributes = face.attributes || {}

    // 添加调试日志
    console.log('完整的人脸分析结果:', JSON.stringify(faceAnalysis, null, 2))
    console.log('属性信息:', JSON.stringify(attributes, null, 2))

    // 2. 使用AI智能分析百度云返回的原始数据（二段式AI架构）
    // 提取百度云返回的原始人脸数据
    const baiduFaceData = {
      age: attributes.age,
      gender: attributes.gender,
      face_shape: attributes.face_shape,
      beauty: attributes.beauty,
      expression: attributes.expression
    }
    
    // 获取所有可用发型（传给AI选择）
    const allHairstyles = getAllHairstyles()
    console.log(`📚 发型库中共有 ${allHairstyles.length} 款发型可供AI选择`)
    
    let aiAnalysisResult = null
    let faceType = '未知'
    let confidence = 0
    let matchedHairstyles = [] // 使用不同的变量名避免冲突
    let aiDescription = ''
    
    try {
      // 调用AI智能分析
      aiAnalysisResult = await aiAnalyzeFaceData(baiduFaceData, allHairstyles)
      
      if (aiAnalysisResult) {
        // 从AI分析结果中提取信息
        faceType = aiAnalysisResult.faceType || '未知'
        confidence = aiAnalysisResult.faceTypeConfidence || 0
        const recommendedNames = (aiAnalysisResult.recommendedHairstyles || []).map(h => h.name)
        
        console.log('✅ AI分析结果:')
        console.log('  - 脸型:', faceType, `(置信度: ${confidence}%)`)
        console.log('  - 推荐发型:', recommendedNames)
        
        // 根据AI返回的发型名称，匹配完整的发型信息（包括图片）
        matchedHairstyles = matchHairstylesByName(recommendedNames)
        
        // 构建AI生成的描述
        const reasons = (aiAnalysisResult.recommendedHairstyles || []).map((h, idx) => 
          `${idx + 1}. 【${h.name}】\n   ${h.reason || ''}`
        ).join('\n\n')
        
        aiDescription = `${aiAnalysisResult.faceTypeReason || ''}\n\n${reasons}\n\n${aiAnalysisResult.overallAdvice || ''}`
        
        console.log('✅ 匹配到', matchedHairstyles.length, '款发型')
      }
    } catch (error) {
      console.error('⚠️ AI智能分析失败，使用降级方案:', error)
      // 降级方案：使用原有的映射表方法
      const faceShapeResult = determineFaceShape(faceAnalysis)
      faceType = faceShapeResult.type
      confidence = faceShapeResult.confidence

      // 解析性别和年龄（用于降级方案）
      let gender = 'Male'
      const genderObj = attributes.gender
      if (genderObj && genderObj.type) {
        const genderType = genderObj.type
        if (typeof genderType === 'string') {
          gender = genderType.toLowerCase() === 'female' ? 'Female' : 'Male'
        } else if (typeof genderType === 'number') {
          gender = genderType === 0 ? 'Female' : 'Male'
        }
      }
      
      let age = 25
      const ageObj = attributes.age
      if (ageObj) {
        age = typeof ageObj === 'number' ? ageObj : (ageObj.value || 25)
      }
      
    const recommendations = getHairstyleRecommendations(faceType, gender, age)
      matchedHairstyles = recommendations.images || []
      aiDescription = generateFallbackDescription(faceType, gender, matchedHairstyles)
    }

    // 3. 构建结果显示
    // 从百度云数据中提取基本信息用于显示
    const beauty = attributes.beauty?.value || attributes.beauty || 0
    const expression = attributes.expression?.type || attributes.expression || '未识别'
    
    // 解析性别用于显示
    let genderDisplay = '未知'
    const genderObj = attributes.gender
    if (genderObj && genderObj.type) {
      const genderType = genderObj.type
      if (typeof genderType === 'string') {
        genderDisplay = genderType.toLowerCase() === 'female' ? '女性' : '男性'
      } else if (typeof genderType === 'number') {
        genderDisplay = genderType === 0 ? '女性' : '男性'
      }
    }
    
    // 解析年龄用于显示
    let age = 25
    const ageObj = attributes.age
    if (ageObj) {
      age = typeof ageObj === 'number' ? ageObj : (ageObj.value || 25)
    }
    
    analysisResult.value = {
      faceType,
      gender: genderDisplay,
      age,
      confidence,
      beauty,
      expression,
      details: [
        `✅ AI分析脸型: ${faceType} (置信度: ${confidence}%)`,
        `✅ 识别性别: ${genderDisplay}`,
        `✅ 估算年龄: ${age}岁`,
        `✅ 颜值评分: ${beauty}分`,
        `✅ 表情状态: ${expression}`,
        '', // 空行分隔
        '━━━━━━━━━━━━━━━━━━━━',
        '🤖 AI智能推荐',
        '━━━━━━━━━━━━━━━━━━━━',
        ...aiDescription.split('\n').filter(line => line.trim() !== ''),
        '', // 空行分隔
        '💡 建议: 预约专业发型师咨询'
      ]
    }

    // 4. 设置推荐发型图片
    recommendedHairstyles.value = matchedHairstyles

    if (matchedHairstyles.length > 0) {
      showNotification('success', 'AI分析成功', `已为您推荐 ${matchedHairstyles.length} 款适合的发型`)
    } else {
      showNotification('warning', '分析完成', '已识别您的特征，但未找到匹配的发型推荐')
    }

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
  
  console.log('获取发型推荐 - 参数:', { faceType, gender, genderKey, age })

  // 如果没有检测到脸型，提供通用推荐
  if (faceType === '未知' || !faceType) {
    console.log('脸型未知，使用通用推荐')
    const defaultStyles = hairstyleDatabase['未知']?.[genderKey] || []
    return {
      images: defaultStyles.length > 0 ? defaultStyles : [],
      faceShapeDescription: '适合大多数脸型的通用推荐'
    }
  }

  // 检查数据库中是否存在该脸型和性别的数据
  if (!hairstyleDatabase[faceType]) {
    console.warn(`数据库中不存在脸型: ${faceType}`)
    const defaultStyles = hairstyleDatabase['未知']?.[genderKey] || []
    return {
      images: defaultStyles.length > 0 ? defaultStyles : [],
      faceShapeDescription: '通用推荐'
    }
  }

  if (!hairstyleDatabase[faceType][genderKey]) {
    console.warn(`数据库中不存在脸型 ${faceType} 和性别 ${genderKey} 的组合`)
    const defaultStyles = hairstyleDatabase['未知']?.[genderKey] || []
    return {
      images: defaultStyles.length > 0 ? defaultStyles : [],
      faceShapeDescription: '通用推荐'
    }
  }

  // 如果有脸型数据，返回特定推荐
    const hairstyles = hairstyleDatabase[faceType][genderKey]
  console.log(`✅ 找到 ${hairstyles.length} 个发型推荐，脸型: "${faceType}", 性别: "${genderKey}"`)
  console.log(`✅ 推荐的发型名称:`, hairstyles.map(h => `${h.name} (${h.suitableFor})`))
  console.log(`✅ 推荐的发型图片URL:`, hairstyles.map(h => getHairstyleImages(h)))
  
    const faceShapeDescriptions = {
      '圆脸': '适合增加顶部高度，拉长脸部线条的发型',
      '方脸': '适合柔和脸部线条，平衡下颌角度的发型',
      '长脸': '适合缩短脸部长度，增加两侧宽度的发型',
      '椭圆脸': '万能脸型，适合几乎所有发型',
      '心形脸': '适合平衡额头和下巴比例的发型',
      '菱形脸': '适合增加额头和下巴宽度的发型',
      '标准脸': '适合大多数发型'
    }

  // 根据年龄调整推荐（注意：当前tags中没有"年轻"和"成熟"标签，所以这个过滤暂时不会生效）
    let filteredHairstyles = [...hairstyles]
    if (age < 25) {
      filteredHairstyles = filteredHairstyles.filter(style =>
          style.tags?.includes('年轻') || !style.tags?.includes('成熟')
      )
    console.log(`年龄${age}岁，过滤后剩余${filteredHairstyles.length}个发型`)
    } else if (age > 40) {
      filteredHairstyles = filteredHairstyles.filter(style =>
          style.tags?.includes('成熟') || !style.tags?.includes('年轻')
      )
    console.log(`年龄${age}岁，过滤后剩余${filteredHairstyles.length}个发型`)
  }

  // 确保至少有一个发型
  if (filteredHairstyles.length === 0) {
    filteredHairstyles = hairstyles
    console.warn('年龄过滤后没有发型，使用原始列表')
  }

  console.log('✅ 最终推荐结果:', {
    imagesCount: filteredHairstyles.length,
    imageNames: filteredHairstyles.map(h => h.name),
    imageUrls: filteredHairstyles.map(h => getHairstyleImages(h)),
    suitableFor: filteredHairstyles.map(h => h.suitableFor)
  })
  
  // 验证推荐的发型是否与性别匹配
  filteredHairstyles.forEach(style => {
    if (!style.suitableFor.includes(genderKey === 'Male' ? '男性' : '女性')) {
      console.warn(`⚠️ 警告: 推荐的发型 "${style.name}" 的适用对象 "${style.suitableFor}" 与识别性别不匹配！`)
    }
  })

  // 返回发型列表，描述将由AI生成
  return {
    images: filteredHairstyles,
    faceShapeDescription: faceShapeDescriptions[faceType] || '适合多种发型'
  }
}

// 生成降级描述（当AI不可用时）
const generateFallbackDescription = (faceType, gender, hairstyles) => {
  if (!hairstyles || hairstyles.length === 0) {
    return '未找到匹配的发型推荐，建议咨询专业发型师获取建议。'
  }
  
  const genderText = gender === 'Male' ? '男性' : '女性'
  const faceShapeDescriptions = {
    '圆脸': '您的圆脸特征明显，适合增加顶部高度、拉长脸部线条的发型。',
    '方脸': '您的方脸轮廓分明，适合柔和脸部线条、平衡下颌角度的发型。',
    '长脸': '您的长脸特征突出，适合缩短脸部长度、增加两侧宽度的发型。',
    '椭圆脸': '您的椭圆脸是万能脸型，适合几乎所有类型的发型。',
    '心形脸': '您的心形脸特征优雅，适合平衡额头和下巴比例的发型。',
    '菱形脸': '您的菱形脸特点鲜明，适合增加额头和下巴宽度的发型。'
  }
  
  let desc = faceShapeDescriptions[faceType] || `根据您的${faceType}特征，`
  desc += `我们为${genderText}性客户推荐以下${hairstyles.length}款适合的发型：\n\n`
  
  hairstyles.slice(0, 3).forEach((style, index) => {
    desc += `${index + 1}. 【${style.name}】\n`
    desc += `   ${style.description}\n`
    desc += `   适合：${style.suitableFor}\n\n`
  })
  
  return desc
}

// 预约发型
const bookHairstyle = (hairstyle) => {
  router.push({
    path: '/booking/new',
    query: {
      service: '定制剪发',
      notes: `客户选择的推荐发型: ${hairstyle.name}`,
      referenceImage: getHairstyleImage(hairstyle) // 使用第一张图片作为参考
    }
  })
}

// 打开图片预览
const openImagePreview = (imageUrl) => {
  previewImage.value = imageUrl
  showImagePreview.value = true
  // 防止背景滚动
  document.body.style.overflow = 'hidden'
}

// 关闭图片预览
const closeImagePreview = () => {
  showImagePreview.value = false
  previewImage.value = ''
  // 恢复背景滚动
  document.body.style.overflow = ''
}

// 监听ESC键关闭预览
let keydownHandler = null

onMounted(() => {
  keydownHandler = (event) => {
    if (event.key === 'Escape' && showImagePreview.value) {
      closeImagePreview()
    }
  }
  window.addEventListener('keydown', keydownHandler)
})

onBeforeUnmount(() => {
  if (keydownHandler) {
    window.removeEventListener('keydown', keydownHandler)
  }
  // 确保在组件卸载时恢复背景滚动
  document.body.style.overflow = ''
})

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
  // 检查createAiChat函数是否可用（来自外部脚本）
  if (typeof window.createAiChat === 'function') {
    try {
      window.createAiChat({
    appId: "1966460522039676929",
    iconPosition: "bottom-right"
  })
    } catch (error) {
      console.warn('AI聊天功能初始化失败:', error)
    }
  }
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