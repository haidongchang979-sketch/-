<template>
  <view class="page">
    <view class="hero">
      <view class="logo">🛒</view>
      <view class="app-name">在线商城</view>
      <view class="app-sub">基于 Spring Boot 的电子商城</view>
      <view class="app-tag">项目开发实训2 · 课程实训项目</view>
    </view>

    <view class="card">
      <view class="card-title">
        <text class="bar"></text>
        <text>小组成员</text>
        <text class="count">共 {{ members.length }} 人</text>
      </view>
      <view class="member" v-for="(m, i) in members" :key="i">
        <view class="avatar">{{ m.name.slice(0, 1) }}</view>
        <view class="info">
          <view class="line1">
            <text class="name">{{ m.name }}</text>
            <text v-if="m.leader" class="badge">组长</text>
          </view>
          <view class="sid">学号 {{ m.sid }}</view>
        </view>
        <view class="duty">{{ m.duty }}</view>
      </view>
      <view class="teacher">指导教师：龙伟麟</view>
    </view>

    <view class="card">
      <view class="card-title">
        <text class="bar"></text>
        <text>关于本项目</text>
      </view>
      <view class="text-block">
        本项目以“校园生活服务”为切口，设计一套电子商城系统。同一个后端服务同时支撑
        H5 移动端网站、微信公众号与微信小程序三种前端形态，数据、账号与订单完全互通。
      </view>
      <view class="kv"><text class="k">后端</text><text class="v">Spring Boot + MyBatis + MySQL 8.0 + Redis</text></view>
      <view class="kv"><text class="k">H5 / 小程序</text><text class="v">uni-app（Vue 3 + Vite），一套源码编译两端</text></view>
      <view class="kv"><text class="k">PC 管理端</text><text class="v">Vue 3 + Element Plus</text></view>
      <view class="kv"><text class="k">公众号</text><text class="v">微信公众平台接口测试号，验签 / 菜单 / 自动回复</text></view>
    </view>

    <view class="footer">电子商城开发组 · 2026 年 12 月</view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      members: [
        { name: '常海东', sid: '2320118054', duty: '组长 / 后端', leader: true },
        { name: '林宏烨', sid: '2320118040', duty: 'H5 前端' },
        { name: '唐麟松', sid: '2320118084', duty: '公众号' },
        { name: '杨志', sid: '2320118029', duty: '数据库' },
        { name: '陈康', sid: '2220118040', duty: '部署 / 文档' }
      ]
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
  background: #f5f6f8;
  padding-bottom: 60rpx;
}
.hero {
  background: linear-gradient(135deg, #4a66ac, #6b85c9);
  padding: 70rpx 40rpx 80rpx;
  text-align: center;
}
.logo {
  font-size: 76rpx;
  line-height: 1;
}
.app-name {
  color: #fff;
  font-size: 44rpx;
  font-weight: 600;
  margin-top: 18rpx;
}
.app-sub {
  color: rgba(255, 255, 255, 0.9);
  font-size: 26rpx;
  margin-top: 10rpx;
}
.app-tag {
  display: inline-block;
  color: #fff;
  font-size: 22rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.6);
  border-radius: 30rpx;
  padding: 6rpx 22rpx;
  margin-top: 20rpx;
}
.card {
  background: #fff;
  margin: 24rpx 24rpx 0;
  border-radius: 16rpx;
  padding: 28rpx 28rpx 10rpx;
  overflow: hidden;
  box-sizing: border-box;
}
.card-title {
  display: flex;
  align-items: center;
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  padding-bottom: 18rpx;
  border-bottom: 1rpx solid #f0f1f3;
  margin-bottom: 6rpx;
}
.bar {
  width: 8rpx;
  height: 30rpx;
  background: #4a66ac;
  border-radius: 4rpx;
  margin-right: 14rpx;
}
.count {
  margin-left: auto;
  font-size: 24rpx;
  font-weight: 400;
  color: #999;
}
.member {
  display: flex;
  align-items: center;
  padding: 22rpx 0;
  border-bottom: 1rpx solid #f5f6f8;
}
.member:last-of-type {
  border-bottom: none;
}
.avatar {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  background: #eef1f9;
  color: #4a66ac;
  font-size: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
}
.info {
  flex: 1;
  min-width: 0;
}
.line1 {
  display: flex;
  align-items: center;
}
.name {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
}
.badge {
  font-size: 20rpx;
  color: #fff;
  background: #e6a23c;
  border-radius: 6rpx;
  padding: 2rpx 10rpx;
  margin-left: 12rpx;
}
.sid {
  font-size: 24rpx;
  color: #8a8f99;
  margin-top: 6rpx;
}
.duty {
  flex-shrink: 0;
  margin-left: 16rpx;
  font-size: 22rpx;
  color: #4a66ac;
  background: #eef1f9;
  border-radius: 20rpx;
  padding: 6rpx 16rpx;
}
.teacher {
  font-size: 26rpx;
  color: #666;
  padding: 20rpx 0 24rpx;
}
.text-block {
  font-size: 26rpx;
  color: #555;
  line-height: 1.85;
  padding: 20rpx 0 10rpx;
  text-align: justify;
}
.kv {
  display: flex;
  font-size: 25rpx;
  padding: 12rpx 0;
  border-top: 1rpx dashed #f0f1f3;
}
.k {
  width: 190rpx;
  color: #999;
  flex-shrink: 0;
}
.v {
  flex: 1;
  min-width: 0;
  color: #444;
  line-height: 1.6;
  word-break: break-word;
}
.footer {
  text-align: center;
  font-size: 22rpx;
  color: #b0b4bb;
  padding: 50rpx 0 30rpx;
}
</style>