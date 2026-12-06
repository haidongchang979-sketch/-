<template>
    <div>
        <search @search="handleSearch"></search>
        <div class="main-box">
            <div class="section-title">
                <span class="bar"></span>商品分类
            </div>

            <!-- 分类标签 -->
            <div class="chips">
                <span
                    class="chip"
                    :class="{ active: !categoryId }"
                    @click="selectAll"
                    >全部</span
                >
                <span
                    v-for="category in allCategories"
                    :key="category.id"
                    class="chip"
                    :class="{ active: categoryId == category.id }"
                    @click="load(category.id)"
                    >{{ category.name }}</span
                >
            </div>

            <!-- 商品网格 -->
            <div class="grid" v-if="good.length">
                <good-card
                    v-for="item in good"
                    :key="item.id"
                    :good="item"
                    :base-api="baseApi"
                />
            </div>
            <div class="empty" v-else>暂无相关商品</div>

            <!-- 分页 -->
            <div class="block pagination">
                <el-pagination
                    background
                    :hide-on-single-page="false"
                    :current-page="currentPage"
                    :page-size="pageSize"
                    layout="total, prev, pager, next"
                    :total="total"
                    @current-change="handleCurrentPage"
                >
                </el-pagination>
            </div>
        </div>
    </div>
</template>

<script>
import search from "../../../components/Search";
import GoodCard from "../../../components/GoodCard";
export default {
    name: "GoodList",
    data() {
        return {
            //分类icon，每个icon包含id、value、categories对象数组.category：id，name
            icons: [],
            total: 0,
            pageSize: 12,
            currentPage: 1,
            //选择的分类
            categoryId: Number,
            //搜索的内容
            searchText: "",
            good: [],
            baseApi: this.$store.state.baseApi,
        };
    },
    components: {
        search,
        GoodCard,
    },
    computed: {
        allCategories() {
            let list = [];
            this.icons.forEach((icon) => {
                if (icon.categories) {
                    list = list.concat(icon.categories);
                }
            });
            return list;
        },
    },
    created() {
        //二者一般不同时存在
        this.searchText = this.$route.query.searchText;
        this.categoryId = this.$route.query.categoryId;

        this.loadCategories();
        this.load();
    },
    methods: {
        loadCategories() {
            this.request.get("/api/icon").then((res) => {
                if (res.code === "200") {
                    this.icons = res.data;
                }
            });
        },
        selectAll() {
            this.categoryId = undefined;
            this.currentPage = 1;
            this.$router.push({ path: "/goodlist" });
            this.load();
        },
        handleCurrentPage(currentPage) {
            this.currentPage = currentPage;
            this.load();
        },
        handleSearch(text) {
            this.searchText = text;
            this.load();
        },
        load(categoryId) {
            if (categoryId != undefined) {
                this.categoryId = categoryId;

                this.$router.push({
                    path: "/goodlist",
                    query: { categoryId: this.categoryId },
                });
            }
            this.request
                .get("/api/good/page", {
                    params: {
                        pageNum: this.currentPage,
                        pageSize: this.pageSize,
                        searchText: this.searchText,
                        categoryId: this.categoryId,
                    },
                })
                .then((res) => {
                    if (res.code === "200") {
                        this.total = res.data.total;
                        this.good = res.data.records;
                    }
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
.section-title {
    display: flex;
    align-items: center;
    font-size: 20px;
    font-weight: 700;
    color: #2b2b2b;
    margin-bottom: 14px;
}
.section-title .bar {
    width: 4px;
    height: 18px;
    background: #24c7c4;
    border-radius: 2px;
    margin-right: 8px;
}
.chips {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    padding-bottom: 18px;
    border-bottom: 1px dashed #ececec;
}
.chip {
    padding: 6px 16px;
    border-radius: 16px;
    background: #f4f6f8;
    color: #666;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    user-select: none;
}
.chip:hover {
    color: #12b6b3;
    background: #eaf9f8;
}
.chip.active {
    background: #24c7c4;
    color: #fff;
    font-weight: 600;
}
.grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-top: 24px;
}
.empty {
    text-align: center;
    color: #999;
    padding: 60px 0;
    font-size: 15px;
}
.pagination {
    text-align: center;
    margin-top: 28px;
}
.black {
    color: black;
}
.grey {
    color: grey;
}
@media screen and (max-width: 1000px) {
    .grid {
        grid-template-columns: repeat(2, 1fr);
    }
}
</style>
