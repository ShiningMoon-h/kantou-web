import { defineStore } from "pinia"
import { ref, computed } from "vue"
import api from "../utils/api"

export const useAuthStore = defineStore("auth", () => {
  const user = ref(null)
  const token = ref(localStorage.getItem("token"))

  const isAuthenticated = computed(() => !!token.value)

  const login = async (credentials) => {
    try {
      if (!credentials.userId || !credentials.userPwd) {
        return { success: false, message: "请填写完整的登录信息" }
      }

      const loginData = {
        userId: Number(credentials.userId),
        userPwd: credentials.userPwd,
        ...(credentials.type !== undefined && { type: Number(credentials.type) }),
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
        return { success: false, message: "用户ID、密码或用户类型错误" }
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
