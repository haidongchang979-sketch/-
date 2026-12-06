package com.rabbiter.em.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.rabbiter.em.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信公众号（接口测试号）集成接口
 * 用于完成《项目开发实训2·实验报告三》中的公众号配置、验签、自定义菜单、网页授权、JSSDK
 */
@RestController
@RequestMapping("/api/wechat")
public class WeChatController {

    /** 公众号接口测试号 appID（在测试号后台获取） */
    public static final String APPID = "wxc591f19e747d00b4";
    /** 公众号接口测试号 appsecret（在测试号后台获取） */
    public static final String APPSECRET = "5f21c3184b08231e230a1eeb4e4443d1";
    /** 服务器配置 Token（与测试号后台填写的 Token 保持一致，用于验签） */
    public static final String TOKEN = "emMallToken2026";

    /** 商城 H5 公网入口（cloudflared 隧道地址，可用 -Dem.site=xxx 覆盖） */
    public static final String SITE_URL = System.getProperty("em.site",
            "https://alto-conjunction-thickness-controller.trycloudflare.com");

    /** 小组全体成员（用于“关于”菜单与关键词自动回复） */
    public static final String MEMBERS = "【关于我们】电子商城开发组\n"
            + "常海东 2320118054（组长）\n"
            + "林宏烨 2320118040\n"
            + "唐麟松 2320118084\n"
            + "杨志 2320118029\n"
            + "陈康 2220118040\n"
            + "指导教师：龙伟麟\n"
            + "基于 Spring Boot 的电子商城 · 课程实训项目";

    /** 微信接口基础地址 */
    private static final String WX_API = "https://api.weixin.qq.com";

    /** access_token 缓存（内存缓存） */
    private static String cachedAccessToken;
    private static long accessTokenExpireAt = 0;
    /** jsapi_ticket 缓存 */
    private static String cachedJsapiTicket;
    private static long jsapiTicketExpireAt = 0;

    // ============ 1. 服务器配置：Token 验签（GET） ============
    @GetMapping("/msg")
    public String verify(@RequestParam("signature") String signature,
                         @RequestParam("timestamp") String timestamp,
                         @RequestParam("nonce") String nonce,
                         @RequestParam("echostr") String echostr) {
        String[] arr = new String[]{TOKEN, timestamp, nonce};
        Arrays.sort(arr);
        String sha1 = SecureUtil.sha1(String.join("", arr));
        if (sha1.equals(signature)) {
            return echostr;   // 验签通过，原样返回 echostr
        }
        return "verification failed";
    }

    // ============ 2. 消息接口（POST）：自动回复 / 关注回复 ============
    @PostMapping(value = "/msg", produces = "application/xml; charset=UTF-8")
    public String reply(@RequestBody String body) {
        try {
            Map<String, String> map = parseXml(body);
            String toUserName = map.get("ToUserName");
            String fromUserName = map.get("FromUserName");
            String msgType = map.get("MsgType");
            String content = map.get("Content");
            String eventKey = map.get("EventKey");
            String replyContent;
            if ("event".equals(msgType) && "subscribe".equals(map.get("Event"))) {
                replyContent = "欢迎关注电子商城公众号！点击下方菜单「进入商城」即可选购好物，回复\"商品\"查看最新推荐。";
            } else if ("event".equals(msgType) && "CLICK".equalsIgnoreCase(map.get("Event"))) {
                if ("ABOUT".equals(eventKey)) {
                    replyContent = MEMBERS;
                } else if ("MY_ORDER".equals(eventKey)) {
                    replyContent = "在商城「我的 - 我的订单」中可查看全部订单记录。\n" + SITE_URL + "/wechat_demo.html";
                } else if ("HOT_GOODS".equals(eventKey)) {
                    replyContent = "【热门商品】精选 48 款好物已上架，点击链接直接逛：\n" + SITE_URL + "/wechat_demo.html";
                } else if ("CONTACT".equals(eventKey)) {
                    replyContent = "客服在线时间 9:00-21:00，也可在商城「我的 - 联系客服」留言。\n" + SITE_URL + "/wechat_demo.html";
                } else {
                    replyContent = "点击链接进入在线商城：\n" + SITE_URL + "/wechat_demo.html";
                }
            } else if (StrUtil.isNotBlank(content) && (content.contains("关于") || content.contains("成员"))) {
                replyContent = MEMBERS;
            } else if (StrUtil.isNotBlank(content) && content.contains("商品")) {
                replyContent = "电子商城精选好物已上架，点击链接浏览：" + SITE_URL + "/wechat_demo.html";
            } else {
                replyContent = "你好，感谢留言！本公众号由基于 Spring Boot 的电子商城提供支持，回复\"商品\"获取更多信息。";
            }
            return textReply(fromUserName, toUserName, replyContent);
        } catch (Exception e) {
            return "success";
        }
    }

    private Map<String, String> parseXml(String xml) {
        Map<String, String> map = new HashMap<>();
        try {
            javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
            factory.setExpandEntityReferences(false);
            org.w3c.dom.Document doc = factory.newDocumentBuilder()
                    .parse(new java.io.ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            org.w3c.dom.NodeList nodes = doc.getDocumentElement().getChildNodes();
            for (int i = 0; i < nodes.getLength(); i++) {
                org.w3c.dom.Node node = nodes.item(i);
                if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                    map.put(node.getNodeName(), node.getTextContent());
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private String textReply(String to, String from, String content) {
        return "<xml><ToUserName><![CDATA[" + to + "]]></ToUserName>"
                + "<FromUserName><![CDATA[" + from + "]]></FromUserName>"
                + "<CreateTime>" + System.currentTimeMillis() / 1000 + "</CreateTime>"
                + "<MsgType><![CDATA[text]]></MsgType>"
                + "<Content><![CDATA[" + content + "]]></Content></xml>";
    }

    // ============ 3. access_token ============
    @GetMapping("/token")
    public Result accessToken() {
        return Result.success(getAccessToken());
    }

    private String getAccessToken() {
        if (System.currentTimeMillis() < accessTokenExpireAt && StrUtil.isNotBlank(cachedAccessToken)) {
            return cachedAccessToken;
        }
        String url = WX_API + "/cgi-bin/token?grant_type=client_credential&appid=" + APPID + "&secret=" + APPSECRET;
        JSONObject json = JSONUtil.parseObj(HttpUtil.get(url, 10000));
        cachedAccessToken = json.getStr("access_token");
        accessTokenExpireAt = System.currentTimeMillis() + (json.getLong("expires_in", 7200L) - 200) * 1000;
        return cachedAccessToken;
    }

    // ============ 4. 自定义菜单 ============
    @PostMapping("/menu")
    public Result createMenu(@RequestBody(required = false) String baseUrl) {
        String token = getAccessToken();
        String url = WX_API + "/cgi-bin/menu/create?access_token=" + token;
        String home = StrUtil.isNotBlank(baseUrl) ? baseUrl.trim() : SITE_URL;
        String menu;
        if ("click".equalsIgnoreCase(home)) {
            // 测试号未配网页授权域名时使用：全部为点击菜单，由 /msg 回复带链接文本
            menu = "{"
                    + "\"button\":["
                    + "{\"type\":\"click\",\"name\":\"进入商城\",\"key\":\"SHOP_HOME\"},"
                    + "{\"type\":\"click\",\"name\":\"热门商品\",\"key\":\"HOT_GOODS\"},"
                    + "{\"name\":\"更多\",\"sub_button\":["
                    + "{\"type\":\"click\",\"name\":\"我的订单\",\"key\":\"MY_ORDER\"},"
                    + "{\"type\":\"click\",\"name\":\"联系客服\",\"key\":\"CONTACT\"},"
                    + "{\"type\":\"click\",\"name\":\"关于\",\"key\":\"ABOUT\"}"
                    + "]}"
                    + "]}";
        } else {
            menu = "{"
                    + "\"button\":["
                    + "{\"type\":\"view\",\"name\":\"商城首页\",\"url\":\"" + home + "/wechat_demo.html\"},"
                    + "{\"type\":\"view\",\"name\":\"个人中心\",\"url\":\"" + home + "/api/wechat/oauth/authorize\"},"
                    + "{\"name\":\"更多\",\"sub_button\":["
                    + "{\"type\":\"click\",\"name\":\"热门商品\",\"key\":\"HOT_GOODS\"},"
                    + "{\"type\":\"click\",\"name\":\"联系客服\",\"key\":\"CONTACT\"},"
                    + "{\"type\":\"click\",\"name\":\"关于\",\"key\":\"ABOUT\"}"
                    + "]}"
                    + "]}";
        }
        String resp = HttpUtil.post(url, menu, 10000);
        return Result.success(JSONUtil.parseObj(resp));
    }

    // ============ 5. 网页授权：生成授权 URL 与回调换取 openid ============
    @GetMapping("/oauth/authorize")
    public void authorize(@RequestParam(value = "redirect", required = false) String redirect,
                          @RequestParam(value = "base", required = false) String base,
                          javax.servlet.http.HttpServletRequest request,
                          javax.servlet.http.HttpServletResponse response) throws java.io.IOException {
        String host = request.getHeader("Host");
        String defaultBase = "https://" + (host == null ? "localhost:9191" : host);
        String basePath = StrUtil.isNotBlank(base) ? base : defaultBase;
        String redirectUri = StrUtil.isNotBlank(redirect) ? redirect : basePath + "/api/wechat/oauth/callback";
        String encode = cn.hutool.core.net.URLEncodeUtil.encode(redirectUri, java.nio.charset.StandardCharsets.UTF_8);
        String authUrl = "https://open.weixin.qq.com/connect/oauth2/authorize"
                + "?appid=" + APPID
                + "&redirect_uri=" + encode
                + "&response_type=code&scope=snsapi_userinfo&state=emMall#wechat_redirect";
        response.sendRedirect(authUrl);
    }

    @GetMapping("/oauth/callback")
    public Result oauthCallback(@RequestParam("code") String code) {
        String url = WX_API + "/sns/oauth2/access_token?appid=" + APPID + "&secret=" + APPSECRET
                + "&code=" + code + "&grant_type=authorization_code";
        JSONObject json = JSONUtil.parseObj(HttpUtil.get(url, 10000));
        if (StrUtil.isNotBlank(json.getStr("openid"))) {
            JSONObject data = new JSONObject();
            data.set("openid", json.getStr("openid"));
            data.set("access_token", json.getStr("access_token"));
            data.set("scope", json.getStr("scope"));
            return Result.success(data);
        }
        return Result.error("400", "授权失败：" + json);
    }

    // ============ 6. JSSDK 签名 ============
    @GetMapping("/jssdk/config")
    public Result jssdkConfig(@RequestParam("url") String url) {
        String jsapiTicket = getJsapiTicket();
        String nonceStr = cn.hutool.core.util.RandomUtil.randomString(16);
        long timestamp = System.currentTimeMillis() / 1000;
        String signSrc = "jsapi_ticket=" + jsapiTicket + "&noncestr=" + nonceStr
                + "&timestamp=" + timestamp + "&url=" + url;
        String signature = SecureUtil.sha1(signSrc);
        JSONObject data = new JSONObject();
        data.set("appId", APPID);
        data.set("timestamp", timestamp);
        data.set("nonceStr", nonceStr);
        data.set("signature", signature);
        data.set("jsapi_ticket", jsapiTicket);
        return Result.success(data);
    }

    private String getJsapiTicket() {
        if (System.currentTimeMillis() < jsapiTicketExpireAt && StrUtil.isNotBlank(cachedJsapiTicket)) {
            return cachedJsapiTicket;
        }
        String url = WX_API + "/cgi-bin/ticket/getticket?access_token=" + getAccessToken() + "&type=jsapi";
        JSONObject json = JSONUtil.parseObj(HttpUtil.get(url, 10000));
        cachedJsapiTicket = json.getStr("ticket");
        jsapiTicketExpireAt = System.currentTimeMillis() + (json.getLong("expires_in", 7200L) - 200) * 1000;
        return cachedJsapiTicket;
    }
}
