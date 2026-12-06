<template>
  <view class="page">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-box" @click="goSearch">
        <text class="search-icon">🔍</text>
        <text class="search-ph">搜索商品名称</text>
      </view>
    </view>

    <!-- 分类快捷入口 -->
    <view class="cate-panel card">
      <view class="cate-item" v-for="c in topCategories" :key="c.id" @click="goList(c.id)">
        <view class="cate-dot"><text class="cate-emoji">{{ iconOf(c.name) }}</text></view>
        <text class="cate-name">{{ c.name }}</text>
      </view>
    </view>

    <!-- 服务承诺 -->
    <view class="promise">
      <view class="promise-item"><text class="p-ico">✓</text><text>正品保障</text></view>
      <view class="promise-item"><text class="p-ico">✓</text><text>48 小时发货</text></view>
      <view class="promise-item"><text class="p-ico">✓</text><text>七天无理由</text></view>
    </view>

    <!-- 推荐商品 -->
    <view class="section-head">
      <text class="section-title">推荐商品</text>
      <text class="section-more" @click="goList(null)">查看全部 ›</text>
    </view>

    <view class="goods-grid">
      <view class="goods-card card" v-for="g in goods" :key="g.id" @click="goDetail(g.id)">
        <image class="goods-img" :src="imgUrl(g.imgs)" mode="aspectFill" lazy-load />
        <view class="goods-info">
          <text class="goods-name ellipsis">{{ g.name }}</text>
          <view class="goods-bottom">
            <text class="price">¥{{ g.price }}</text>
            <text class="goods-sales">月销 {{ g.sales || 0 }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="loading" v-if="loading">加载中…</view>
    <view class="empty" v-if="!loading && goods.length === 0">暂无商品</view>
  </view>
</template>

<script>
import { getRecommendGoods, getCategories, imgUrl } from '@/utils/request.js'

export default {
  data() {
    return {
      goods: [],
      categories: [],
      loading: true
    }
  },
  computed: {
    topCategories() {
      return this.categories.slice(0, 8)
    }
  },
  onLoad() {
    this.loadData()
  },
  onPullDownRefresh() {
    this.loadData().then(() => uni.stopPullDownRefresh())
  },
  methods: {
    imgUrl,
    iconOf(name) {
      const map = {
        女装: '👗',
        男装: '👔',
        运动鞋: '👟',
        休闲鞋: '🥾',
        靴子: '👢',
        办公用品: '🖊️',
        书籍: '📚',
        笔记本: '💻',
        手机: '📱',
        平板电脑: '📲',
        烹饪食材: '🍳',
        白酒: '🍶',
        茶叶: '🍵',
        咖啡: '☕',
        宠物用品: '🐱',
        宠物饲料: '🐶'
      }
      return map[name] || '🛍️'
    },
    async loadData() {
      this.loading = true
      try {
        const [goods, categories] = await Promise.all([getRecommendGoods(), getCategories()])
        this.goods = (goods || []).map((g) => ({ ...g, price: Number(g.price).toFixed(2) }))
        this.categories = categories || []
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    goDetail(id) {
      uni.navigateTo({ url: `/pages/detail/detail?id=${id}` })
    },
    goList(categoryId) {
      // list 页是 tabBar 页面，只能 switchTab，参数通过本地缓存传递
      if (categoryId) {
        uni.setStorageSync('list_category', categoryId)
      } else {
        uni.removeStorageSync('list_category')
      }
      uni.switchTab({ url: '/pages/list/list' })
    },
    goSearch() {
      uni.setStorageSync('list_focus', 1)
      uni.switchTab({ url: '/pages/list/list' })
    }
  }
}
</script>

<style scoped>
.page {
  padding-bottom: 40rpx;
}

/* 搜索栏 */
.search-bar {
  background: #fff;
  padding: 20rpx 24rpx;
}
.search-box {
  height: 72rpx;
  background: #f3f5f9;
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
}
.search-icon {
  font-size: 26rpx;
  margin-right: 12rpx;
  opacity: 0.5;
}
.search-ph {
  color: #9aa0a6;
  font-size: 26rpx;
}

/* 分类面板 */
.cate-panel {
  margin: 20rpx 24rpx 0;
  padding: 24rpx 16rpx;
  display: flex;
  flex-wrap: wrap;
}
.cate-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14rpx 0;
}
.cate-dot {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #e8edfa, #d6e0f7);
  margin-bottom: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cate-emoji {
  font-size: 36rpx;
  line-height: 1;
}
.cate-name {
  font-size: 24rpx;
  color: #4a5058;
}

/* 服务承诺 */
.promise {
  display: flex;
  margin: 20rpx 24rpx 0;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx 0;
}
.promise-item {
  flex: 1;
  text-align: center;
  font-size: 24rpx;
  color: #5b6270;
}
.p-ico {
  color: #4a66ac;
  margin-right: 6rpx;
  font-weight: 700;
}

/* 区块标题 */
.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 32rpx 24rpx 18rpx;
}
.section-title {
  font-size: 32rpx;
  font-weight: 600;
  padding-left: 16rpx;
  border-left: 6rpx solid #4a66ac;
  line-height: 1;
}
.section-more {
  font-size: 24rpx;
  color: #8a8f99;
}

/* 商品网格 */
.goods-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 16rpx;
}
.goods-card {
  width: calc(50% - 16rpx);
  margin: 8rpx;
  overflow: hidden;
}
.goods-img {
  width: 100%;
  height: 320rpx;
  background: #f3f5f9;
  display: block;
}
.goods-info {
  padding: 16rpx 18rpx 20rpx;
}
.goods-name {
  font-size: 26rpx;
  line-height: 1.45;
  height: 76rpx;
  color: #1f2329;
}
.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 12rpx;
}
.price {
  font-size: 32rpx;
}
.goods-sales {
  font-size: 22rpx;
  color: #9aa0a6;
}

.loading,
.empty {
  text-align: center;
  color: #9aa0a6;
  font-size: 26rpx;
  padding: 60rpx 0;
}
</style>