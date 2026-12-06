<template>
    <div>
        <search @search="handleSearch"></search>

        <div class="main-box">
            <div class="top-area">
                <!-- 类别菜单 -->
                <div class="good-menu">
                    <div class="menu-title">全部分类</div>
                    <ul v-for="(item, index) in icons" :key="index">
                        <li>
                            <i class="iconfont" v-html="item.value"></i>
                            <span
                                v-for="(category, index2) in item.categories"
                                :key="index2"
                            >
                                <router-link
                                    :to="{
                                        path: '/goodlist',
                                        query: { categoryId: category.id },
                                    }"
                                    >{{ category.name }}</router-link
                                >
                                <span
                                    class="slash"
                                    v-if="index2 != item.categories.length - 1"
                                    >/</span
                                >
                            </span>
                        </li>
                    </ul>
                </div>
                <!-- 轮播图 -->
                <el-carousel class="banner" height="420px" :interval="4000">
                    <el-carousel-item
                        v-for="carousel in carousels"
                        :key="carousel.id"
                    >
                        <router-link :to="'/goodview/' + carousel.goodId">
                            <img class="banner-img" :src="baseApi + carousel.img" />
                        </router-link>
                    </el-carousel-item>
                </el-carousel>

                <!-- 服务保障 -->
                <div class="features">
                    <div class="feature">
                        <i class="el-icon-circle-check"></i>
                        <div>
                            <b>正品保障</b>
                            <p>官方渠道直供</p>
                        </div>
                    </div>
                    <div class="feature">
                        <i class="el-icon-truck"></i>
                        <div>
                            <b>极速发货</b>
                            <p>48 小时内出库</p>
                        </div>
                    </div>
                    <div class="feature">
                        <i class="el-icon-refresh-left"></i>
                        <div>
                            <b>七天无理由</b>
                            <p>不满意可退换</p>
                        </div>
                    </div>
                    <div class="feature">
                        <i class="el-icon-wallet"></i>
                        <div>
                            <b>满 99 包邮</b>
                            <p>全国大部分地区</p>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 推荐商品 -->
            <div class="section-title">
                <span class="bar"></span>推荐商品
                <router-link class="more" to="/goodlist">查看全部 →</router-link>
            </div>

            <div class="grid">
                <good-card
                    v-for="item in good"
                    :key="item.id"
                    :good="item"
                    :base-api="baseApi"
                />
            </div>
        </div>
    </div>
</template>

<script>
import search from "../../components/Search";
import GoodCard from "../../components/GoodCard";
export default {
    name: "TopView",
    data() {
        return {
            //轮播图
            carousels: [],
            //推荐商品
            good: [],
            baseApi: this.$store.state.baseApi,
            //分类icon，每个icon包含id、value、categories对象数组.category：id，name
            icons: [],
            //搜索内容
            searchText: "",
        };
    },
    components: {
        search,
        GoodCard,
    },
    created() {
        this.request.get("/api/good").then((res) => {
            if (res.code === "200") {
                this.good = res.data;
            } else {
                this.$message.error(res.msg);
            }
        });
        this.request.get("/api/icon").then((res) => {
            if (res.code === "200") {
                this.icons = res.data;
            }
        });
        this.request.get("/api/carousel").then((res) => {
            if (res.code === "200") {
                this.carousels = res.data;
            }
        });
    },
    methods: {
        handleSearch(text) {
            this.searchText = text;
            this.$router.push({
                path: "/goodList",
                query: { searchText: this.searchText },
            });
        },
    },
};
</script>

<style scoped>
.main-box {
    max-width: 1280px;
    background-color: white;
    border-radius: 24px;
    padding: 24px 32px 32px;
    margin: 12px auto;
}
.top-area {
    display: flex;
    gap: 24px;
    align-items: stretch;
}
.good-menu {
    width: 240px;
    flex: 0 0 240px;
    background: #f7fafb;
    border-radius: 16px;
    padding: 16px 18px;
}
.menu-title {
    font-size: 15px;
    font-weight: 700;
    color: #2b2b2b;
    margin-bottom: 10px;
}
.good-menu ul {
    margin: 0;
    padding: 0;
}
.good-menu li {
    list-style: none;
    padding: 10px 6px;
    border-radius: 10px;
    font-size: 15px;
    color: #6c6969;
    line-height: 1.4;
    transition: background 0.2s;
}
.good-menu li:hover {
    background: #eaf9f8;
}
.good-menu li .iconfont {
    margin-right: 8px;
    color: #3aa7a4;
}
.good-menu li a {
    font-size: 15px;
    color: #6c6969;
    text-decoration: none;
    transition: color 0.2s;
}
.good-menu li a:hover {
    color: #12b6b3;
}
.slash {
    color: #c8cdd2;
    margin: 0 3px;
}
.banner {
    width: 340px;
    flex: 0 0 340px;
    border-radius: 16px;
    overflow: hidden;
}
.banner-img {
    width: 100%;
    height: 100%;
    object-fit: contain;
    background: #f2f3f5;
    display: block;
}
.features {
    flex: 1;
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
}
.feature {
    display: flex;
    align-items: center;
    gap: 12px;
    background: #f7fafb;
    border-radius: 14px;
    padding: 18px 20px;
}
.feature i {
    font-size: 26px;
    color: #24c7c4;
}
.feature b {
    display: block;
    font-size: 15px;
    color: #2b2b2b;
}
.feature p {
    margin: 4px 0 0;
    font-size: 12px;
    color: #9aa0a6;
}
.section-title {
    display: flex;
    align-items: center;
    font-size: 20px;
    font-weight: 700;
    color: #2b2b2b;
    margin: 32px 0 18px;
}
.section-title .bar {
    width: 4px;
    height: 18px;
    background: #24c7c4;
    border-radius: 2px;
    margin-right: 8px;
}
.section-title .more {
    margin-left: auto;
    font-size: 13px;
    color: #9aa0a6;
    text-decoration: none;
    font-weight: 400;
}
.section-title .more:hover {
    color: #12b6b3;
}
.grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
}
@media screen and (max-width: 1000px) {
    .grid {
        grid-template-columns: repeat(2, 1fr);
    }
}
</style>
