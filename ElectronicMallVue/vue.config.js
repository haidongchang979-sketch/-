/*
 * @Description: 
 * @Author: chang
 * @Date: 2025-12-28 15:27:05
 */
const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 9192, // 端口
  },
})
