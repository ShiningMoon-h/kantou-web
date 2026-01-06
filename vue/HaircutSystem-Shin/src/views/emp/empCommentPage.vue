<template>
  <div class="flex">
    <Sidebar />
    <div class="flex-1 ml-64">
      <PageHeader title="评论管理" subtitle="查看用户对本店的评论">
        <template #actions>
          <div class="flex items-center space-x-4">
            <select v-model="filtercomLevel" class="px-3 py-2 border border-gray-300 rounded-md focus:ring-primary-500 focus:border-primary-500">
              <option value="">所有评分</option>
              <option value="5">5星</option>
              <option value="4">4星</option>
              <option value="3">3星</option>
              <option value="2">2星</option>
              <option value="1">1星</option>
            </select>
          </div>
        </template>
      </PageHeader>

      <main class="p-6">
    <!-- 统计卡片 -->
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
          <div class="bg-white rounded-lg shadow p-6">
            <!-- 总评论数 -->
            <div class="flex items-center">
              <div class="p-2 bg-blue-100 rounded-lg">
                <ChatBubbleLeftRightIcon class="w-6 h-6 text-blue-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">总评论数</p>
                <p class="text-2xl font-bold text-gray-900">{{ commentStats.total }}</p>
              </div>
            </div>
          </div>
          <!-- 平均评分 -->
          <div class="bg-white rounded-lg shadow p-6">
            <div class="flex items-center">
              <div class="p-2 bg-purple-100 rounded-lg">
                <StarIcon class="w-6 h-6 text-purple-600" />
              </div>
              <div class="ml-4">
                <p class="text-sm font-medium text-gray-600">平均评分</p>
                <p class="text-2xl font-bold text-gray-900">{{ commentStats.averagecomLevel }}</p>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-lg shadow">
          <div class="p-6">
            <div class="space-y-6">
              <div 
                v-for="comment in filteredComments" 
                :key="comment.comId"
                class="border border-gray-200 rounded-lg p-6"
              >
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
                      <p class="text-gray-700 mb-2">{{ comment.comInfo }}</p>
                      <div class="text-sm text-gray-500">
                        <span>店铺：{{ comment.storeName }}</span>
                        <span class="mx-2">|</span>
                        <span>服务：{{ comment.serveName }}</span>
                        <span class="mx-2">|</span>
                        <span>理发师：{{ comment.workName }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="flex items-center space-x-2">
                    <!-- <button
                      @click="deleteComment(comment.comId)"
                      class="px-3 py-1 text-sm bg-red-100 text-red-700 rounded hover:bg-red-200 transition-colors"
                    >
                      删除
                    </button> -->
                  </div>
                </div>
              </div>
            </div>
            <!-- 空状态 -->
            <div v-if="filteredComments.length === 0" class="text-center py-12">
              <ChatBubbleLeftRightIcon class="w-16 h-16 text-gray-300 mx-auto mb-4" />
              <p class="text-gray-500 text-lg">暂无评论</p>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { 
  UserIcon, 
  ChatBubbleLeftRightIcon, 
  ClockIcon, 
  CheckCircleIcon, 
  StarIcon 
} from '@heroicons/vue/24/outline'
import Sidebar from '../../components/Sidebar.vue'
import PageHeader from '../../components/PageHeader.vue'
import api from '../../utils/api'
import { useAuthStore } from '../../stores/auth'
const authStore = useAuthStore()
const storeId = authStore.user.storeId

const comments = ref([])
const commentStats = ref({
  total: 0,
  pending: 0,
  replied: 0,
  averagecomLevel: 0
})
const userAvatars = ref({}) // 存储用户头像的Map

const filtercomLevel = ref('')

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

const filteredComments = computed(() => {
  let filtered = comments.value

  if (filtercomLevel.value) {
    filtered = filtered.filter(comment => comment.comLevel === Number(filtercomLevel.value))
  }

  return filtered
})

//======================加载评论===========================
const loadComments = async () => {
  try {
    const commentsRes = await api.get(`/comment/getAll/${storeId}`)
    if(commentsRes.code == 1){
      // 获取所有评论的用户头像
      const commentsWithAvatars = await Promise.all(commentsRes.data.map(async comment => {
        const avatarUrl = await getUserAvatar(comment.userId)
        return {
          ...comment,
          avatarUrl
        }
      }))
      comments.value = commentsWithAvatars
      commentStats.value.total = typeof commentsRes.data == 'string' ? 0 : commentsRes.data.length
      commentStats.value.averagecomLevel = typeof commentsRes.data == 'string' ? 0 : commentsRes.data.reduce((sum, comment) => sum + comment.comLevel, 0) / commentsRes.data.length
    }
    else{
      console.error('Failed to load data:', commentsRes.msg)
    }
  } catch (error) {
    console.error('loadComments error:', error)
  }
}
onMounted(loadComments)

//======================删除评论===========================
const deleteComment = async (commentId) => {
  if (confirm('确定要删除这条评论吗？')) {
    try {
      await api.delete(`/comment/del/${commentId}`)
      comments.value = comments.value.filter(c => c.id !== commentId)
    } catch (error) {
      console.error('Failed to delete comment:', error)
    }
  }
}

</script>
