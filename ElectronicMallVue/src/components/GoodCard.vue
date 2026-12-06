<template>
    <router-link class="good-card" :to="'/goodview/' + good.id">
        <div class="gc-img">
            <img :src="baseApi + good.imgs" :alt="good.name" />
        </div>
        <div class="gc-info">
            <div class="gc-name">{{ good.name }}</div>
            <div class="gc-bottom">
                <span class="gc-price"><i>￥</i>{{ good.price }}</span>
                <span class="gc-tag">现货</span>
            </div>
        </div>
    </router-link>
</template>

<script>
export default {
    name: "GoodCard",
    props: {
        good: { type: Object, required: true },
        baseApi: { type: String, default: "" },
    },
};
</script>

<style scoped>
.good-card {
    display: block;
    background: #ffffff;
    border: 1px solid #f0f0f0;
    border-radius: 14px;
    overflow: hidden;
    transition: box-shadow 0.25s, transform 0.25s;
    text-decoration: none;
}
.good-card:hover {
    box-shadow: 0 10px 24px rgba(0, 0, 0, 0.1);
    transform: translateY(-4px);
}
.gc-img {
    width: 100%;
    aspect-ratio: 3 / 4;
    background: #f4f5f7;
    overflow: hidden;
}
.gc-img img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: center;
    display: block;
    transition: transform 0.35s;
}
.good-card:hover .gc-img img {
    transform: scale(1.04);
}
.gc-info {
    padding: 10px 12px 12px;
}
.gc-name {
    font-size: 15px;
    font-weight: 600;
    color: #2b2b2b;
    line-height: 1.35;
    height: 41px;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
}
.gc-bottom {
    margin-top: 8px;
    display: flex;
    align-items: baseline;
    justify-content: space-between;
}
.gc-price {
    color: #ff4142;
    font-size: 19px;
    font-weight: 700;
}
.gc-price i {
    font-style: normal;
    font-size: 13px;
    margin-right: 1px;
}
.gc-tag {
    color: #24c7c4;
    background: #eaf9f8;
    border-radius: 8px;
    padding: 2px 8px;
    font-size: 11px;
}
</style>
