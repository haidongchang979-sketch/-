<template>
  <view class="page">
    <!-- 未登录 -->
    <view class="empty-box" v-if="!user">
      <text class="empty-txt">登录后查看购物车</text>
      <view class="login-btn" @click="goLogin">去登录</view>
    </view>

    <template v-else>
      <view class="cart-item card" v-for="item in list" :key="item.id">
        <image class="thumb" :src="imgUrl(item.img)" mode="aspectFill" />
        <view class="item-info">
          <text class="item-name ellipsis">{{ item.goodName }}</text>
          <text class="item-std">{{ item.standard }}</text>
          <view class="item-bottom">
            <text class="price">¥{{ Number(item.discount * item.price).toFixed(2) }}</text>
            <text class="item-count">×{{ item.count }}</text>
          </view>
        </view>
        <text class="del" @click="onDelete(item.id)">删除</text>
      </view>

      <view class="empty-box" v-if="list.length === 0 && !loading">
        <text class="empty-txt">购物车还是空的</text>
        <view class="login-btn" @click="goHome">去逛逛</view>
      </view>

      <!-- 结算栏 -->
      <view class="bottom-bar" v-if="list.length">
        <text class="total-label">合计</text>
        <text class="price total">¥{{ totalPrice }}</text>
        <view class="pay-btn" @click="onPay">去结算</view>
      </view>
    </template>
  </view>
</template>

<script>
import { getCartByUser, delCart, imgUrl } from '@/utils/request.js'

export default {
  data() {
    return {
      user: null,
      list: [],
      loading: false
    }
  },
  computed: {
    totalPrice() {
      const sum = this.list.reduce(
        (acc, it) => acc + Number(it.discount) * Number(it.price) * Number(it.count),
        0
      )
      return sum.toFixed(2)
    }
  },
  onShow() {
    this.user = uni.getStorageSync('user') || null
    if (this.user && this.user.id) this.load()
  },
  methods: {
    imgUrl,
    async load() {
      this.loading = true
      try {
        this.list = (await getCartByUser(this.user.id)) || []
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    async onDelete(id) {
      uni.showModal({
        title: '提示',
        content: '确定从购物车删除该商品？',
        success: async (res) => {
          if (res.confirm) {
            await delCart(id)
            this.load()
          }
        }
      })
    },
    onPay() {
      uni.showToast({ title: '结算流程开发中', icon: 'none' })
    },
    goLogin() {
      uni.navigateTo({ url: '/pages/login/login' })
    },
    goHome() {
      uni.switchTab({ url: '/pages/index/index' })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 20rpx 24rpx 160rpx;
  min-height: 100vh;
}

.cart-item {
  display: flex;
  padding: 20rpx;
  margin-bottom: 18rpx;
  position: relative;
}
.thumb {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  background: #f3f5f9;
  flex-shrink: 0;
}
.item-info {
  flex: 1;
  padding-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.item-name {
  font-size: 28rpx;
  line-height: 1.4;
  color: #1f2329;
}
.item-std {
  font-size: 24rpx;
  color: #9aa0a6;
  background: #f3f5f9;
  align-self: flex-start;
  padding: 4rpx 12rpx;
  border-radius: 6rpx;
  margin-top: 10rpx;
}
.item-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 10rpx;
}
.price {
  font-size: 30rpx;
}
.item-count {
  font-size: 24rpx;
  color: #8a8f99;
}
.del {
  position: absolute;
  right: 20rpx;
  top: 20rpx;
  font-size: 24rpx;
  color: #b0b5bd;
}

.empty-box {
  padding-top: 200rpx;
  text-align: center;
}
.empty-txt {
  display: block;
  color: #9aa0a6;
  font-size: 28rpx;
}
.login-btn {
  margin: 40rpx auto 0;
  width: 240rpx;
  height: 76rpx;
  line-height: 76rpx;
  background: #4a66ac;
  color: #fff;
  border-radius: 38rpx;
  font-size: 28rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: var(--window-bottom, 0);
  height: 110rpx;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
}
.total-label {
  font-size: 26rpx;
  color: #5b6270;
}
.price.total {
  flex: 1;
  margin-left: 12rpx;
  font-size: 34rpx;
}
.pay-btn {
  width: 220rpx;
  height: 76rpx;
  line-height: 76rpx;
  text-align: center;
  background: #4a66ac;
  color: #fff;
  border-radius: 38rpx;
  font-size: 28rpx;
}
</style>