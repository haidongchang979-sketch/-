<template>
  <view class="page">
    <!-- 搜索 -->
    <view class="search-bar">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <input
          class="search-input"
          v-model="keyword"
          placeholder="搜索商品名称"
          confirm-type="search"
          @confirm="onSearch"
        />
        <text class="search-btn" @click="onSearch">搜索</text>
      </view>
    </view>

    <view class="body">
      <!-- 左侧分类 -->
      <scroll-view class="side" scroll-y>
        <view
          class="side-item"
          :class="{ active: currentCategory === null }"
          @click="changeCategory(null)"
        >
          全部
        </view>
        <view
          class="side-item"
          :class="{ active: currentCategory === c.id }"
          v-for="c in categories"
          :key="c.id"
          @click="changeCategory(c.id)"
        >
          {{ c.name }}
        </view>
      </scroll-view>

      <!-- 右侧商品 -->
      <scroll-view class="main" scroll-y @scrolltolower="loadMore">
        <view class="goods-grid">
          <view class="goods-card" v-for="g in goods" :key="g.id" @click="goDetail(g.id)">
            <image class="goods-img" :src="imgUrl(g.imgs)" mode="aspectFill" lazy-load />
            <text class="goods-name ellipsis">{{ g.name }}</text>
            <text class="price">¥{{ g.price }}</text>
          </view>
        </view>

        <view class="tip" v-if="loading">加载中…</view>
        <view class="tip" v-else-if="goods.length === 0">没有找到相关商品</view>
        <view class="tip" v-else-if="noMore">没有更多了</view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { getGoodPage, getCategories, imgUrl } from '@/utils/request.js'

export default {
  data() {
    return {
      categories: [],
      goods: [],
      keyword: '',
      currentCategory: null,
      pageNum: 1,
      pageSize: 10,
      loading: false,
      noMore: false,
      inited: false
    }
  },
  onLoad(options) {
    if (options.categoryId) this.currentCategory = Number(options.categoryId)
    if (options.keyword) this.keyword = options.keyword
    this.init()
  },
  onShow() {
    // tabBar 页面无法带参数，读取首页写入的缓存
    const cid = uni.getStorageSync('list_category')
    const focus = uni.getStorageSync('list_focus')
    if (!cid && !focus) return
    uni.removeStorageSync('list_category')
    uni.removeStorageSync('list_focus')
    if (cid) this.currentCategory = Number(cid)
    if (this.inited) {
      this.reload()
    } else {
      this.init()
    }
  },
  onPullDownRefresh() {
    this.reload().then(() => uni.stopPullDownRefresh())
  },
  methods: {
    imgUrl,
    async init() {
      try {
        this.categories = (await getCategories()) || []
      } catch (e) {
        console.error(e)
      }
      this.reload()
      this.inited = true
    },
    reload() {
      this.pageNum = 1
      this.noMore = false
      this.goods = []
      return this.fetch()
    },
    async fetch() {
      if (this.loading) return
      this.loading = true
      try {
        const data = await getGoodPage(
          this.pageNum,
          this.pageSize,
          this.currentCategory,
          this.keyword
        )
        const records = (data.records || []).map((g) => ({
          ...g,
          price: Number(g.price).toFixed(2)
        }))
        this.goods = this.goods.concat(records)
        if (this.goods.length >= data.total) this.noMore = true
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    loadMore() {
      if (this.noMore || this.loading) return
      this.pageNum += 1
      this.fetch()
    },
    changeCategory(id) {
      if (this.currentCategory === id) return
      this.currentCategory = id
      this.reload()
    },
    onSearch() {
      this.reload()
    },
    goDetail(id) {
      uni.navigateTo({ url: `/pages/detail/detail?id=${id}` })
    }
  }
}
</script>

<style scoped>
.page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f6f8;
}

.search-bar {
  background: #fff;
  padding: 18rpx 24rpx;
  flex-shrink: 0;
}
.search-box {
  height: 72rpx;
  background: #f3f5f9;
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  padding: 0 20rpx;
}
.search-icon {
  font-size: 26rpx;
  opacity: 0.5;
  margin-right: 10rpx;
}
.search-input {
  flex: 1;
  font-size: 26rpx;
  height: 72rpx;
}
.search-btn {
  font-size: 26rpx;
  color: #4a66ac;
  padding-left: 12rpx;
}

.body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 左侧 */
.side {
  width: 180rpx;
  background: #fff;
  height: 100%;
}
.side-item {
  padding: 28rpx 12rpx;
  font-size: 26rpx;
  color: #5b6270;
  text-align: center;
  position: relative;
}
.side-item.active {
  color: #4a66ac;
  font-weight: 600;
  background: #f5f6f8;
}
.side-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 34rpx;
  background: #4a66ac;
  border-radius: 0 6rpx 6rpx 0;
}

/* 右侧 */
.main {
  flex: 1;
  height: 100%;
  padding: 12rpx;
}
.goods-grid {
  display: flex;
  flex-wrap: wrap;
}
.goods-card {
  width: calc(50% - 12rpx);
  margin: 6rpx;
  background: #fff;
  border-radius: 14rpx;
  overflow: hidden;
  padding-bottom: 14rpx;
}
.goods-img {
  width: 100%;
  height: 240rpx;
  background: #f3f5f9;
  display: block;
}
.goods-name {
  display: block;
  font-size: 24rpx;
  line-height: 1.4;
  height: 68rpx;
  padding: 12rpx 12rpx 0;
  color: #1f2329;
}
.price {
  display: block;
  padding: 8rpx 12rpx 0;
  font-size: 28rpx;
}

.tip {
  text-align: center;
  color: #9aa0a6;
  font-size: 24rpx;
  padding: 30rpx 0;
}
</style>