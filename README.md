# 基于 Spring Boot 的电子商城

《项目开发实训2（移动开发）》期末综合实训项目。一套后端、同一个数据库，同时支撑 **H5 移动端网站、微信公众号、微信小程序** 三种前端形态。

- 小组：电子商城开发组
- 成员：常海东（组长）、林宏烨、唐麟松、杨志、陈康
- 指导教师：龙伟麟

## 技术形态

| 形态 | 技术 | 说明 |
|---|---|---|
| H5 移动端 | uni-app（Vue 3 + Vite），编译目标 H5 | 与小程序共用同一份源码 |
| 微信小程序 | uni-app 编译 mp-weixin | 已构建产物见 `ElectronicMallUniApp/dist/build/mp-weixin` |
| 微信公众号 | 微信公众平台接口测试号 | 验签、自动回复、自定义菜单、网页授权、JSSDK |
| 统一后端 | Spring Boot + MyBatis + MySQL 8.0 + Redis | 端口 9191，统一 `/api` 前缀 |
| PC 管理端 | Vue 3 + Element Plus | 端口 9192 |

## 目录结构

```
ElectronicMallApi/        后端服务源码（商品、用户、购物车、订单、公众号接口）
ElectronicMallVue/        PC 管理后台源码
ElectronicMallUniApp/     uni-app 工程，一套源码编译 H5 与小程序
docs/                     过程材料：各周周报、小组任务贡献表、交付文档
```

## 四个核心模块

1. **用户模块**：注册登录、MD5 密码校验、令牌签发与校验、登录态本地保持
2. **信息发布模块**：后台商品新增/编辑/上下架，含表单提交与图片上传
3. **信息展示模块**：首页分类与推荐、分类页分页与搜索、商品详情、下拉刷新与触底加载
4. **交互反馈模块**：购物车增删改查、合计实时计算、操作轻提示、状态同步

## 关键参数

| 项目 | 值 |
|---|---|
| 小程序 AppID | wx62b412a229a8a3b0（小程序名：地下星铁1777） |
| 公众号测试号 AppID | wxc591f19e747d00b4 |
| 公众号 Token | emMallToken2026 |
| 消息加解密方式 | 明文模式 |
| 公众号服务器 URL | `{公网域名}/api/wechat/msg` |
| 后台账号 | admin / 123456 |
| 普通用户 | user / 123456 |

## 本地启动

1. 启动 Redis（6379）与 MySQL（3306），导入 `ElectronicMallApi/*.sql`
2. 启动后端：`java -cp "target\classes;target\extract\BOOT-INF\lib\*" com.rabbiter.em.ElectronicMallApplication`
3. 启动 PC 管理端：`cd ElectronicMallVue && npm install && npm run serve`（9192）
4. 启动 H5：`cd ElectronicMallUniApp && npm install && npm run dev:h5`（9193）
5. 打开小程序：微信开发者工具 → 导入项目 → `ElectronicMallUniApp/dist/build/mp-weixin`

## 公众号与公网接入

开发机处于内网，微信服务器无法直接回调，因此用 cloudflared 隧道把本机服务映射到公网 HTTPS 域名。为解决「页面与接口分属两个域名带来的跨域」，另写了一个轻量代理：静态页面从本地目录读，`/api` 与 `/login` 转发到 9191，一个域名同时承担两种职责。

隧道域名重启后会变化，为此提供一键脚本 `3-刷新公众号公网地址.ps1`，自动完成：重建隧道 → 写回接口基址 → 重新构建 H5 → 重启后端 → 重新下发菜单。

## 说明

- 测试号未配置网页授权域名，`view` 类型菜单会被微信以 40055 拒绝；也不允许 `miniprogram` 菜单（45064）。故菜单采用 `click` 类型 + 文本链接回复方案。
- `node_modules`、`target` 未纳入仓库，首次运行需自行安装依赖。