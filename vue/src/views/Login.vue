<template>
  <div class="min-h-screen flex">
    <!-- 左侧背景图 -->
    <div class="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-primary-600 to-primary-800 relative">
      <div class="absolute inset-0 bg-black bg-opacity-20"></div>
      <div class="relative z-10 flex flex-col justify-center items-center text-white p-12">
        <ScissorsIcon class="w-24 h-24 mb-8" />
        <h1 class="text-4xl font-bold mb-4">智 剪</h1>
        <p class="text-xl text-center text-primary-100">
          专业的发型服务管理平台<br>
          为您提供优质的服务体验
        </p>
      </div>
    </div>

    <!-- 右侧登录/注册 -->
    <div class="flex-1 flex items-center justify-center px-4 sm:px-6 lg:px-8">
      <div class="max-w-md w-full space-y-8">
        <div class="text-center">
          <div class="lg:hidden mb-8">
            <ScissorsIcon class="w-16 h-16 text-primary-600 mx-auto mb-4" />
            <h2 class="text-3xl font-bold text-gray-900">街道理发店</h2>
          </div>
          <h2 class="text-2xl font-bold text-gray-900">{{ isLoginMode ? '登录系统' : '注册账号' }}</h2>
          <p class="mt-2 text-sm text-gray-600">{{ isLoginMode ? '请选择登录类型并输入凭据' : '创建新账号加入我们' }}</p>
        </div>
    <!-- 登录表单 -->
        <form v-if="isLoginMode" class="mt-8 space-y-6" @submit.prevent="handleLogin">
          <div class="bg-white p-8 rounded-lg shadow-lg border border-gray-200">
            <!-- 用户类型选择 -->
            <div class="mb-6">
              <label class="block text-sm font-medium text-gray-700 mb-3">
                登录类型
              </label>
              <div class="grid grid-cols-3 gap-3">
                <label 
                  v-for="type in userTypes" 
                  :key="type.value"
                  class="relative flex cursor-pointer rounded-lg border p-4 focus:outline-none"
                  :class="form.type === type.value ? 'border-primary-600 bg-primary-50' : 'border-gray-300'"
                >
                  <input
                    type="radio"
                    :value="type.value"
                    v-model="form.type"
                    class="sr-only"
                  />
                  <div class="flex flex-col items-center text-center">
                    <component :is="type.icon" class="w-8 h-8 mb-2" :class="form.type === type.value ? 'text-primary-600' : 'text-gray-400'" />
                    <span class="text-sm font-medium" :class="form.type === type.value ? 'text-primary-600' : 'text-gray-900'">
                      {{ type.label }}
                    </span>
                  </div>
                </label>
              </div>
            </div>

            <!-- 用户名或用户ID -->
            <div class="mb-6">
              <label for="userId" class="block text-sm font-medium text-gray-700 mb-2">
                用户名或用户ID
              </label>
              <input
                id="userId"
                type="text"
                v-model="form.userId"
                @input="error = ''"
                class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm placeholder-gray-400 focus:outline-none focus:ring-primary-500 focus:border-primary-500"
                placeholder="请输入用户名或用户ID"
              />
            </div>

            <!-- 密码 -->
            <div class="mb-6">
              <label for="password" class="block text-sm font-medium text-gray-700 mb-2">
                密码
              </label>
              <input
                id="password"
                type="password"
                v-model="form.userPwd"
                @input="error = ''"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm placeholder-gray-400 focus:outline-none focus:ring-primary-500 focus:border-primary-500"
                placeholder="请输入密码"
              />
            </div>

            <!-- 登录按钮 -->
            <button
              type="submit"
              :disabled="loading"
              class="w-full flex justify-center py-3 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary-500 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <span v-if="loading">登录中...</span>
              <span v-else>登录</span>
            </button>

            <!-- 错误信息 -->
            <div v-if="error" class="mt-4 p-3 bg-red-50 border border-red-200 rounded-md">
              <p class="text-sm text-red-600">{{ error }}</p>
            </div>
          </div>
        </form>

        <!-- 注册表单 -->
        <form v-if="!isLoginMode" class="mt-8 space-y-6" @submit.prevent="handleRegister">
          <div class="bg-white p-8 rounded-lg shadow-lg border border-gray-200">
            <!-- 用户类型选择 -->
            <div class="mb-6">
              <label class="block text-sm font-medium text-gray-700 mb-3">
                注册类型
              </label>
              <div class="grid grid-cols-3 gap-3">
                <label 
                  v-for="type in userTypes" 
                  :key="type.value"
                  class="relative flex cursor-pointer rounded-lg border p-4 focus:outline-none"
                  :class="registerForm.type === type.value ? 'border-primary-600 bg-primary-50' : 'border-gray-300'"
                >
                  <input
                    type="radio"
                    :value="type.value"
                    v-model="registerForm.type"
                    class="sr-only"
                  />
                  <div class="flex flex-col items-center text-center">
                    <component :is="type.icon" class="w-8 h-8 mb-2" :class="registerForm.type === registerForm.value ? 'text-primary-600' : 'text-gray-400'" />
                    <span class="text-sm font-medium" :class="registerForm.type === type.value ? 'text-primary-600' : 'text-gray-900'">
                      {{ type.label }}
                    </span>
                  </div>
                </label>
              </div>
            </div>

            <!-- 用户名 -->
            <div class="mb-6">
              <label for="userName" class="block text-sm font-medium text-gray-700 mb-2">
                用户名
              </label>
              <input
                id="userName"
                type="text"
                v-model="registerForm.userName"
                @input="error = ''"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm placeholder-gray-400 focus:outline-none focus:ring-primary-500 focus:border-primary-500"
                placeholder="请输入用户名"
              />
            </div>

            <!-- 密码 -->
            <div class="mb-6">
              <label for="registerPassword" class="block text-sm font-medium text-gray-700 mb-2">
                密码
              </label>
              <input
                id="registerPassword"
                type="password"
                v-model="registerForm.password"
                @input="error = ''"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm placeholder-gray-400 focus:outline-none focus:ring-primary-500 focus:border-primary-500"
                placeholder="请输入密码（至少6位）"
              />
            </div>

            <!-- 确认密码 -->
            <div class="mb-6">
              <label for="confirmPassword" class="block text-sm font-medium text-gray-700 mb-2">
                确认密码
              </label>
              <input
                id="confirmPassword"
                type="password"
                v-model="registerForm.confirmPassword"
                @input="error = ''"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm placeholder-gray-400 focus:outline-none focus:ring-primary-500 focus:border-primary-500"
                placeholder="请再次输入密码"
              />
            </div>

            <!-- 注册按钮 -->
            <button
              type="submit"
              :disabled="loading"
              class="w-full flex justify-center py-3 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary-500 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <span v-if="loading">注册中...</span>
              <span v-else>注册</span>
            </button>

            <!-- 错误信息 -->
            <div v-if="error" class="mt-4 p-3 bg-red-50 border border-red-200 rounded-md">
              <p class="text-sm text-red-600">{{ error }}</p>
            </div>
          </div>
        </form>

        <!-- 登录/注册切换 -->
        <div class="text-center">
          <button
            @click="toggleMode"
            class="text-sm text-primary-600 hover:text-primary-700 font-medium"
          >
            {{ isLoginMode ? '没有账号？立即注册' : '已有账号？立即登录' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ScissorsIcon, UserIcon, UsersIcon, CogIcon } from '@heroicons/vue/24/outline'
import api from '../utils/api'

const router = useRouter()
const authStore = useAuthStore()

const isLoginMode = ref(true)

const form = ref({
  userId: '',
  userPwd: '', // 改为 userPwd
  type: 2 // 默认用户
})

const registerForm = ref({
  userName: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
  type: 2 // 默认用户类型
})

const loading = ref(false)
const error = ref('')

const userTypes = [
  { value: 0, label: '老板', icon: CogIcon },
  { value: 1, label: '员工', icon: UsersIcon },
  { value: 2, label: '用户', icon: UserIcon }
]

const toggleMode = () => {
  isLoginMode.value = !isLoginMode.value
  error.value = ''
  
  // 切换模式时清空表单
  if (isLoginMode.value) {
    registerForm.value = {
      userName: '',
      password: '',
      confirmPassword: '',
      phone: '',
      email: '',
      type: 2
    }
  } else {
    form.value = {
      userId: '',
      userPwd: '',
      type: 2
    }
  }
}

const handleLogin = async () => {
  loading.value = true
  error.value = ''

  const account = (form.value.userId || '').trim()
  if (!account) {
    error.value = '请输入用户名或用户ID'
    loading.value = false
    return
  }

  if (!form.value.userPwd) {
    error.value = '密码不能为空'
    loading.value = false
    return
  }

  // 根据输入内容是数字还是文本，决定主要使用 userId 还是 userName
  const parsedId = Number(account)
  const loginPayload = {
    userPwd: form.value.userPwd,
    type: Number(form.value.type)
  }

  if (!isNaN(parsedId) && parsedId > 0) {
    // 数字账号：同时传 userId 和 userName
    // 后端会优先按 userId 查询，查不到再按 userName 查询
    loginPayload.userId = parsedId
    loginPayload.userName = account
  } else {
    loginPayload.userName = account
  }

  const result = await authStore.login(loginPayload)
  
  if (result.success) {
    if (result.user.type == 3) {
      router.push('/home')
    } else {
      router.push('/emp')
    }
  } else {
    error.value = result.message
  }
  
  loading.value = false
}

const handleRegister = async () => {
  loading.value = true
  error.value = '' // 只清空错误信息，不清空表单

// 验证表单数据
  if (!registerForm.value.userName || registerForm.value.userName.length < 2) {
    error.value = '用户名至少需要2个字符'
    loading.value = false
    return
  }

  if (!registerForm.value.password || registerForm.value.password.length < 6) {
    error.value = '密码至少需要6位'
    loading.value = false
    return
  }

  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    error.value = '两次输入的密码不一致'
    loading.value = false
    return
  }

  try {
    const response = await api.post('/Logon', {
      userName: registerForm.value.userName,
      userPwd: registerForm.value.password,
      type: Number(registerForm.value.type)
    })

    if (response.code === 1) {
      alert('注册成功！点击登录\n'+"请记住您的用户ID："+response.data.userId)
      const autoLoginInfo=ref({
        userId:response.data.userId,
        userPwd:registerForm.value.password,
        type:Number(registerForm.value.type)
      })
      const result=await authStore.login(autoLoginInfo.value)
      if (result.success) {
        console.log(result.user)
        authStore.saveUserToStorage(result.user)
        
        if (result.user.type === 2) {
          router.push('/home')
        } else {
          router.push('/emp')
        }
      } else {
        error.value = result.message
      }
    } else {
      error.value = response.msg || '注册失败，请重试！'
    }
  } catch (error) {
    console.error('Registration error:', error)
    if (error.message.includes('400')) {
      error.value = '注册信息有误，请检查输入'
    } else if (error.message.includes('500')) {
      error.value = '服务器错误，请稍后重试'
    } else {
      error.value = '网络连接失败，请检查网络'
    }
    // 注册失败时保留用户输入，不清空表单
  }

  loading.value = false
}
</script>
