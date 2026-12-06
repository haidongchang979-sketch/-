/**
 * 接口请求封装
 * 后端 Spring Boot 服务地址：http://localhost:9191
 * 商品相关接口免登录；购物车、订单接口需在请求头携带 token
 */
// #ifdef H5
// H5（含公众号菜单入口）走公网隧道；地址由 _word_work\update-tunnel.ps1 自动刷新
const BASE_URL = 'https://departmental-putting-voluntary-operations.trycloudflare.com'
// #endif
// #ifndef H5
// 小程序端：真机预览/体验必须用手机能访问的地址，默认走公网隧道（与 H5 同一套后端）
// 若只在开发者工具模拟器里用，可在「我的 - 服务器地址」改成 http://localhost:9191
const BASE_URL = 'https://departmental-putting-voluntary-operations.trycloudflare.com'
// #endif

// 服务器地址可在「我的 - 服务器地址」中修改（真机调试需填局域网 IP 或公网域名）
export function getBaseUrl() {
  return uni.getStorageSync('api_base') || BASE_URL
}

export function setBaseUrl(url) {
  if (url) {
    uni.setStorageSync('api_base', String(url).replace(/\/+$/, ''))
  } else {
    uni.removeStorageSync('api_base')
  }
}

function getToken() {
  return uni.getStorageSync('token') || ''
}

// 拼接完整图片地址（后端存的是 /file/xxx.jpg 相对路径）
export function imgUrl(path) {
  if (!path) return ''
  if (path.indexOf('http') === 0) return path
  return getBaseUrl() + path
}

function request(options) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: getBaseUrl() + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        token: getToken(),
        ...(options.header || {})
      },
      success: (res) => {
        const body = res.data
        // 后端统一返回 { code, msg, data }
        if (body && body.code === '200') {
          resolve(body.data)
        } else if (body && body.code === '401') {
          uni.removeStorageSync('token')
          uni.removeStorageSync('user')
          uni.showToast({ title: '请先登录', icon: 'none' })
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/login/login' })
          }, 600)
          reject(body)
        } else {
          uni.showToast({ title: (body && body.msg) || '请求失败', icon: 'none' })
          reject(body)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请检查后端是否启动', icon: 'none' })
        reject(err)
      }
    })
  })
}

export const http = {
  get: (url, data) => request({ url, method: 'GET', data }),
  post: (url, data) => request({ url, method: 'POST', data }),
  put: (url, data) => request({ url, method: 'PUT', data }),
  del: (url, data) => request({ url, method: 'DELETE', data })
}

/* ================= 业务接口 ================= */

// 首页推荐商品
export const getRecommendGoods = () => http.get('/api/good')

// 商品分页（支持分类筛选、关键词搜索）
export const getGoodPage = (pageNum, pageSize, categoryId, searchText) =>
  http.get('/api/good/page', { pageNum, pageSize, categoryId, searchText })

// 商品详情
export const getGoodDetail = (id) => http.get(`/api/good/${id}`)

// 商品规格（后端返回的是 JSON 字符串）
export const getGoodStandard = async (id) => {
  const raw = await http.get(`/api/good/standard/${id}`)
  if (typeof raw === 'string') {
    try {
      return JSON.parse(raw)
    } catch (e) {
      return []
    }
  }
  return raw || []
}

// 商品分类
export const getCategories = () => http.get('/api/category')

// 登录
export const login = (username, password) => http.post('/login', { username, password })

// 购物车
export const getCartByUser = (userId) => http.get(`/api/cart/userid/${userId}`)
export const addCart = (cart) => http.post('/api/cart', cart)
export const delCart = (id) => http.del(`/api/cart/${id}`)

export default http