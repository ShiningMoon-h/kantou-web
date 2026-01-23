import { defineStore } from "pinia"
import { ref, computed } from "vue"
import api from "../utils/api"

export const useAuthStore = defineStore("auth", () => {
  const user = ref(null)
  const token = ref(localStorage.getItem("token"))

  const isAuthenticated = computed(() => !!token.value)

  const login = async (credentials) => {
    try {
      if ((!credentials.userId && !credentials.userName) || !credentials.userPwd) {
        return { success: false, message: "请填写完整的登录信息" }
      }

      const loginData = {
        userPwd: credentials.userPwd,
        ...(credentials.type !== undefined && { type: Number(credentials.type) }),
      }

      // 同时传递 userId 和 userName（如果都有），让后端先按 ID 查，查不到再按用户名查
      if (credentials.userId) {
        loginData.userId = Number(credentials.userId)
      }
      if (credentials.userName) {
        loginData.userName = credentials.userName
      }

      console.log(" Sending login data:", loginData)

      const response = await api.post("/Login", loginData)

      console.log(" Login response:", response)

      if (response.code === 1 && response.data) {
        const userData = {
          userId: response.data.userId,
          userName: response.data.userName, 
          type: response.data.type,
          storeId:response.data.type==2?undefined:response.data.storeId,
        }
        user.value = userData
        token.value = response.data.token
        localStorage.setItem("token", response.data.token)
        localStorage.setItem("user", JSON.stringify(userData))
        return { success: true, user: userData }
      } else {
        console.log("Login failed:", response.msg)
        return { success: false, message: response.msg || "登录失败" }
      }
    } catch (error) {
      console.error("Login error:", error)

      // 更详细的错误处理
      if (error.message.includes("400")) {
        return { success: false, message: "请求参数错误，请检查输入信息" }
      } else if (error.message.includes("401")) {
        return { success: false, message: "账号、密码或用户类型错误" }
      } else if (error.message.includes("500")) {
        return { success: false, message: "服务器错误，请稍后重试" }
      } else {
        return { success: false, message: "网络连接失败，请检查网络" }
      }
    }
  }

  const logout = () => {
    user.value = null
    token.value = null
    localStorage.removeItem("token")
    localStorage.removeItem("user")
  }

  const checkAuth = async () => {
    if (token.value) {
      try {
        // 从localStorage获取用户信息
        const savedUser = localStorage.getItem("user")
        if (savedUser) {
          user.value = JSON.parse(savedUser)
          return { success: true, user: user.value }
        }
        return { success: false, message: "未找到用户信息" }
      } catch (error) {
        console.error("Check auth error:", error)
        logout()
        return { success: false, message: "认证检查失败" }
      }
    }
    return { success: false, message: "未登录" }
  }

  // 提供给外部
  const saveUserToStorage = (userData) => {
    localStorage.setItem("user", JSON.stringify(userData))
  }

  return {
    user,
    token,
    isAuthenticated,
    login,
    logout,
    checkAuth,
    saveUserToStorage,
  }
})
