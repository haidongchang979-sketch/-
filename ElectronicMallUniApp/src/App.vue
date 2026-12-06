<script>
export default {
  onLaunch() {
    console.log('电子商城小程序启动')
  }
}
</script>

<style>
/* 全局基础样式 */
page {
  background-color: #f5f6f8;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  color: #1f2329;
  font-size: 28rpx;
}

view,
text,
image,
scroll-view,
input,
button {
  box-sizing: border-box;
}

.price {
  color: #f5222d;
  font-weight: 600;
}

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card {
  background: #fff;
  border-radius: 16rpx;
}
</style>