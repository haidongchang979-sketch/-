<template>
  <view class="page">
    <!-- 用户卡片 -->
    <view class="header">
      <view class="avatar">{{ avatarText }}</view>
      <view class="user-info" v-if="user">
        <text class="nick">{{ user.nickname || user.username }}</text>
        <text class="role">{{ user.role === 'admin' ? '管理员' : '普通会员' }}</text>
      </view>
      <view class="user-info" v-else @click="goLogin">
        <text class="nick">未登录</text>
        <text class="role">点击登录 / 注册</text>
      </view>
    </view>

    <!-- 数据栏 -->
    <view class="stats card">
      <view class="stat">
        <text class="stat-num">{{ cartCount }}</text>
        <text class="stat-label">购物车</text>
      </view>
      <view class="stat">
        <text class="stat-num">{{ orderCount }}</text>
        <text class="stat-label">订单</text>
      </view>
      <view class="stat">
        <text class="stat-num">{{ goodsCount }}</text>
        <text class="stat-label">在售商品</text>
      </view>
    </view>

    <!-- 菜单 -->
    <view class="menu card">
      <view class="menu-item" v-for="m in menus" :key="m.title" @click="onMenu(m)">
        <text class="menu-ico">{{ m.icon }}</text>
        <text class="menu-title">{{ m.title }}</text>
        <text class="arrow">›</text>
      </view>
    </view>

    <view class="logout" v-if="user" @click="onLogout">退出登录</view>

    <view class="footer">基于 Spring Boot 的电子商城 · 小程序端 v1.0.0</view>
  </view>
</template>

<script>
import { getCartByUser, getGoodPage, imgUrl, setBaseUrl, getBaseUrl } from '@/utils/request.js'

export default {
  data() {
    return {
      user: null,
      cartCount: 0,
      orderCount: 0,
      goodsCount: 0,
      menus: [
        { icon: '🛒', title: '我的购物车', action: 'cart' },
        { icon: '📦', title: '我的订单', action: 'orders' },
        { icon: '📍', title: '收货地址', action: 'address' },
        { icon: '💬', title: '联系客服', action: 'service' },
        { icon: '⚙️', title: '服务器地址', action: 'base' },
        { icon: 'ℹ️', title: '关于我们', action: 'about' }
      ]
    }
  },
  computed: {
    avatarText() {
      if (!this.user) return '游'
      const n = this.user.nickname || this.user.username || '用'
      return n.slice(0, 1)
    }
  },
  onShow() {
    this.user = uni.getStorageSync('user') || null
    this.loadStats()
  },
  methods: {
    imgUrl,
    async loadStats() {
      try {
        const page = await getGoodPage(1, 1, null, '')
        this.goodsCount = page.total || 0
      } catch (e) {
        console.error(e)
      }
      if (this.user && this.user.id) {
        try {
          const cart = await getCartByUser(this.user.id)
          this.cartCount = (cart || []).length
        } catch (e) {
          console.error(e)
        }
      }
    },
    onMenu(m) {
      if (m.action === 'cart') {
        uni.switchTab({ url: '/pages/cart/cart' })
      } else if (m.action === 'about') {
        uni.showModal({
          title: '关于我们',
          content: '基于 Spring Boot 的电子商城，课程实训项目。后端 Spring Boot + MyBatis + MySQL + Redis，前端 Vue / uni-app。',
          showCancel: false
        })
      } else if (m.action === 'base') {
        uni.showModal({
          title: '服务器地址',
          editable: true,
          placeholderText: 'http://localhost:9191',
          content: getBaseUrl(),
          success: (res) => {
            if (!res.confirm) return
            setBaseUrl((res.content || '').trim())
            uni.showToast({ title: '已保存，正在重载', icon: 'none' })
            setTimeout(() => uni.reLaunch({ url: '/pages/index/index' }), 800)
          }
        })
      } else if (m.action === 'service') {
        uni.showModal({
          title: '联系客服',
          content: '客服电话：400-000-0000\n服务时间：9:00-21:00',
          showCancel: false
        })
      } else {
        uni.showToast({ title: '该功能开发中', icon: 'none' })
      }
    },
    goLogin() {
      uni.navigateTo({ url: '/pages/login/login' })
    },
    onLogout() {
      uni.showModal({
        title: '提示',
        content: '确定退出登录？',
        success: (res) => {
          if (res.confirm) {
            uni.removeStorageSync('token')
            uni.removeStorageSync('user')
            this.user = null
            this.cartCount = 0
            uni.showToast({ title: '已退出', icon: 'none' })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding-bottom: 60rpx;
}

.header {
  background: linear-gradient(135deg, #4a66ac, #6b85c9);
  padding: 60rpx 40rpx 70rpx;
  display: flex;
  align-items: center;
}
.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  font-size: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
}
.user-info {
  margin-left: 28rpx;
}
.nick {
  display: block;
  color: #fff;
  font-size: 36rpx;
  font-weight: 600;
}
.role {
  display: block;
  color: rgba(255, 255, 255, 0.8);
  font-size: 24rpx;
  margin-top: 8rpx;
}

.stats {
  margin: -40rpx 24rpx 0;
  display: flex;
  padding: 30rpx 0;
  position: relative;
}
.stat {
  flex: 1;
  text-align: center;
}
.stat-num {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #4a66ac;
}
.stat-label {
  display: block;
  font-size: 24rpx;
  color: #8a8f99;
  margin-top: 6rpx;
}

.menu {
  margin: 20rpx 24rpx 0;
  overflow: hidden;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx 26rpx;
  border-bottom: 2rpx solid #f3f5f9;
}
.menu-item:last-child {
  border-bottom: none;
}
.menu-ico {
  font-size: 34rpx;
  width: 56rpx;
}
.menu-title {
  flex: 1;
  font-size: 28rpx;
  color: #1f2329;
}
.arrow {
  color: #c5cad1;
  font-size: 32rpx;
}

.logout {
  margin: 30rpx 24rpx 0;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #fff;
  color: #f5222d;
  border-radius: 16rpx;
  font-size: 28rpx;
}

.footer {
  text-align: center;
  color: #b0b5bd;
  font-size: 22rpx;
  margin-top: 50rpx;
}
</style>