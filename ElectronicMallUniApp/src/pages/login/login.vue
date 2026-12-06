<template>
  <view class="page">
    <view class="brand">
      <view class="logo">商城</view>
      <text class="slogan">基于 Spring Boot 的电子商城</text>
    </view>

    <view class="form card">
      <view class="field">
        <text class="label">用户名</text>
        <input class="input" v-model="username" placeholder="请输入用户名" />
      </view>
      <view class="field">
        <text class="label">密码</text>
        <input class="input" v-model="password" password placeholder="请输入密码" />
      </view>

      <view class="btn" :class="{ disabled: loading }" @click="onLogin">
        {{ loading ? '登录中…' : '登 录' }}
      </view>

      <view class="tips">
        <text class="tip-link" @click="fillDemo('user')">普通用户 demo（user/123456）</text>
        <text class="tip-link" @click="fillDemo('admin')">管理员 demo（admin/123456）</text>
      </view>
    </view>
  </view>
</template>

<script>
import md5 from 'js-md5'
import { login } from '@/utils/request.js'

export default {
  data() {
    return {
      username: '',
      password: '',
      loading: false
    }
  },
  methods: {
    fillDemo(role) {
      this.username = role
      this.password = '123456'
    },
    async onLogin() {
      if (!this.username.trim() || !this.password) {
        uni.showToast({ title: '请输入用户名和密码', icon: 'none' })
        return
      }
      this.loading = true
      try {
        const user = await login(this.username.trim(), md5(this.password))
        if (!user || !user.token) {
          uni.showToast({ title: '账号或密码错误', icon: 'none' })
          return
        }
        uni.setStorageSync('token', user.token)
        uni.setStorageSync('user', user)
        uni.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({ url: '/pages/index/index' })
        }, 600)
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 0 48rpx;
}

.brand {
  padding: 110rpx 0 60rpx;
  text-align: center;
}
.logo {
  width: 140rpx;
  height: 140rpx;
  line-height: 140rpx;
  margin: 0 auto;
  background: linear-gradient(135deg, #4a66ac, #7a92cd);
  color: #fff;
  font-size: 40rpx;
  border-radius: 36rpx;
  letter-spacing: 2rpx;
}
.slogan {
  display: block;
  margin-top: 26rpx;
  color: #8a8f99;
  font-size: 24rpx;
}

.form {
  padding: 40rpx 34rpx;
}
.field {
  margin-bottom: 28rpx;
}
.label {
  display: block;
  font-size: 26rpx;
  color: #5b6270;
  margin-bottom: 12rpx;
}
.input {
  height: 88rpx;
  background: #f5f6f8;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
}

.btn {
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #4a66ac;
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
  margin-top: 20rpx;
}
.btn.disabled {
  opacity: 0.6;
}

.tips {
  margin-top: 28rpx;
}
.tip-link {
  display: block;
  font-size: 24rpx;
  color: #8a8f99;
  text-align: center;
  padding: 8rpx 0;
}
</style>