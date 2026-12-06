<template>
  <view class="page" v-if="good">
    <image class="banner" :src="imgUrl(good.imgs)" mode="aspectFit" />

    <view class="card info">
      <view class="price-row">
        <text class="price big">¥{{ currentPrice }}</text>
        <text class="origin" v-if="good.discount && good.discount < 1">
          {{ (good.discount * 10).toFixed(1) }} 折
        </text>
      </view>
      <text class="name">{{ good.name }}</text>
      <view class="meta">
        <text>月销 {{ good.sales || 0 }}</text>
        <text class="dot">·</text>
        <text>{{ stockText }}</text>
      </view>
    </view>

    <view class="card block" v-if="standards.length">
      <text class="block-title">选择规格</text>
      <view class="std-list">
        <view
          class="std-item"
          :class="{ active: selectedIndex === i }"
          v-for="(s, i) in standards"
          :key="i"
          @click="selectedIndex = i"
        >
          {{ s.value }}
        </view>
      </view>
      <view class="count-row">
        <text class="block-title">购买数量</text>
        <view class="stepper">
          <text class="step-btn" @click="minus">-</text>
          <text class="step-num">{{ count }}</text>
          <text class="step-btn" @click="plus">+</text>
        </view>
      </view>
    </view>

    <view class="card block">
      <text class="block-title">商品详情</text>
      <text class="desc">{{ good.description }}</text>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-bar">
      <view class="icon-btn" @click="goCart">
        <text class="icon-txt">🛒</text>
        <text class="icon-label">购物车</text>
      </view>
      <view class="btn btn-cart" @click="onAddCart">加入购物车</view>
      <view class="btn btn-buy" @click="onBuyNow">立即购买</view>
    </view>
  </view>
</template>

<script>
import { getGoodDetail, getGoodStandard, addCart, imgUrl } from '@/utils/request.js'

export default {
  data() {
    return {
      id: null,
      good: null,
      standards: [],
      selectedIndex: 0,
      count: 1
    }
  },
  computed: {
    currentPrice() {
      if (this.standards.length && this.standards[this.selectedIndex]) {
        return Number(this.standards[this.selectedIndex].price).toFixed(2)
      }
      return Number(this.good && this.good.price ? this.good.price : 0).toFixed(2)
    },
    stockText() {
      if (this.standards.length && this.standards[this.selectedIndex]) {
        return `库存 ${this.standards[this.selectedIndex].store}`
      }
      return '现货'
    }
  },
  onLoad(options) {
    this.id = options.id
    this.load()
  },
  methods: {
    imgUrl,
    async load() {
      try {
        const [good, standards] = await Promise.all([
          getGoodDetail(this.id),
          getGoodStandard(this.id)
        ])
        this.good = good
        this.standards = Array.isArray(standards) ? standards : []
        uni.setNavigationBarTitle({ title: good.name })
      } catch (e) {
        console.error(e)
        uni.showToast({ title: '商品加载失败', icon: 'none' })
      }
    },
    minus() {
      if (this.count > 1) this.count--
    },
    plus() {
      const max = this.standards[this.selectedIndex]
        ? this.standards[this.selectedIndex].store
        : 999
      if (this.count < max) this.count++
      else uni.showToast({ title: '超出库存', icon: 'none' })
    },
    requireLogin() {
      const user = uni.getStorageSync('user')
      if (!user || !user.id) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 600)
        return null
      }
      return user
    },
    async onAddCart() {
      const user = this.requireLogin()
      if (!user) return
      try {
        await addCart({
          goodId: this.id,
          count: this.count,
          standard: this.standards.length ? this.standards[this.selectedIndex].value : '',
          userId: user.id
        })
        uni.showToast({ title: '已加入购物车', icon: 'success' })
      } catch (e) {
        console.error(e)
      }
    },
    onBuyNow() {
      const user = this.requireLogin()
      if (!user) return
      uni.showToast({ title: '下单流程开发中', icon: 'none' })
    },
    goCart() {
      uni.switchTab({ url: '/pages/cart/cart' })
    }
  }
}
</script>

<style scoped>
.page {
  padding-bottom: 140rpx;
}

.banner {
  width: 100%;
  height: 640rpx;
  background: #fff;
  display: block;
}

.info {
  margin: 20rpx 24rpx 0;
  padding: 26rpx 24rpx;
}
.price-row {
  display: flex;
  align-items: baseline;
}
.price.big {
  font-size: 46rpx;
}
.origin {
  margin-left: 14rpx;
  font-size: 24rpx;
  color: #fff;
  background: #f5222d;
  border-radius: 6rpx;
  padding: 2rpx 10rpx;
}
.name {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  line-height: 1.45;
  margin-top: 14rpx;
}
.meta {
  margin-top: 14rpx;
  font-size: 24rpx;
  color: #9aa0a6;
}
.dot {
  margin: 0 10rpx;
}

.block {
  margin: 20rpx 24rpx 0;
  padding: 26rpx 24rpx;
}
.block-title {
  font-size: 28rpx;
  font-weight: 600;
  display: block;
}
.std-list {
  display: flex;
  flex-wrap: wrap;
  margin-top: 18rpx;
}
.std-item {
  padding: 14rpx 26rpx;
  background: #f3f5f9;
  border-radius: 10rpx;
  font-size: 26rpx;
  color: #4a5058;
  margin: 0 16rpx 16rpx 0;
  border: 2rpx solid transparent;
}
.std-item.active {
  background: #eef2fb;
  color: #4a66ac;
  border-color: #4a66ac;
  font-weight: 600;
}

.count-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10rpx;
}
.stepper {
  display: flex;
  align-items: center;
  border: 2rpx solid #e5e8ee;
  border-radius: 8rpx;
  overflow: hidden;
}
.step-btn {
  width: 60rpx;
  height: 56rpx;
  line-height: 56rpx;
  text-align: center;
  font-size: 32rpx;
  color: #5b6270;
  background: #f7f8fa;
}
.step-num {
  width: 80rpx;
  text-align: center;
  font-size: 26rpx;
}

.desc {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  line-height: 1.75;
  color: #5b6270;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 110rpx;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
}
.icon-btn {
  width: 100rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.icon-txt {
  font-size: 34rpx;
}
.icon-label {
  font-size: 20rpx;
  color: #8a8f99;
}
.btn {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  text-align: center;
  border-radius: 38rpx;
  font-size: 28rpx;
  margin-left: 16rpx;
}
.btn-cart {
  background: #eef2fb;
  color: #4a66ac;
}
.btn-buy {
  background: #4a66ac;
  color: #fff;
}
</style>