 const API_BASE_URL ="http://localhost:8080"/*"http://118.178.178.221:8080"*//*"http://8.137.36.40:8080"*/

export { api,API_BASE_URL }

const getToken = () => {
  return localStorage.getItem("token")
}

// fetch请求做通用封装 options参数格式为{method, headers, body}
const request = async (url, options = {}) => {
  const token = getToken()

  const defaultOptions = {
    headers: {
      "Content-Type": "application/json",
      ...(token && { "token": `${token}` }),//添加对象属性，也就是添加token
    },
  }

  const config = {//同名属性后者覆盖前者
    ...defaultOptions,//headers
    ...options,//headers body method
    headers: {
      ...defaultOptions.headers, 
      ...options.headers,//实际请求方式
    },
  }
  const fullUrl = `${API_BASE_URL}${url}`

  try {

    const response = await fetch(fullUrl, config)
    // 抛出错误
    if (!response.ok) {
      
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    const data = await response.json()//转成json格式
    console.log("fetch",fullUrl,config,data)
    return data
  } catch (error) {
    console.error("登录失败，错误：", error)
    if (error.message.includes("401")) {
      localStorage.removeItem("token")
    }
    throw error
  }
}

// API方法
const api = {
  // GET请求
  get: (url, params = {}) => {
    const queryString = new URLSearchParams(params).toString()
    const fullUrl = queryString ? `${url}?${queryString}` : url
    return request(fullUrl, { method: "GET" })
  },

  // POST请求
  post: (url, data = {}) => {
    return request(url, {
      method: "POST",
      body: JSON.stringify(data),
    })
  },

  // PUT请求
  put: (url, data = {}) => {
    return request(url, {
      method: "PUT",
      body: JSON.stringify(data),
    })
  },

  // DELETE请求
  delete: (url,data = {}) => {
    return request(url, { 
      method: "DELETE", 
      body: JSON.stringify(data) 
    })
  },
}

export default api
