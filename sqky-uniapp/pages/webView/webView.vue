<template>
  <view style="height:100vh;">
  <sqx-nav-bar title="详情" />

    <view v-if="!url" class="webview-empty">
      <text class="webview-empty__text">链接无效或已失效</text>
    </view>
    <!-- #ifdef H5 -->
    <iframe v-else :src="url" style="width:100%;height:100%;border:none;" />
    <!-- #endif -->
    <!-- #ifndef H5 -->
    <web-view v-else :src="url" />
    <!-- #endif -->
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const url = ref('')
onLoad((options) => {
  let targetUrl = options.url ? decodeURIComponent(options.url) : ''
  let navTitle = options.title ? decodeURIComponent(options.title) : ''
  // #ifdef H5
  if (!targetUrl && typeof window !== 'undefined') {
    const params = new URLSearchParams(window.location.search)
    if (params.get('url')) targetUrl = decodeURIComponent(params.get('url'))
    if (params.get('title')) navTitle = decodeURIComponent(params.get('title'))
  }
  // #endif
  url.value = targetUrl
  if (navTitle) uni.setNavigationBarTitle({ title: navTitle })
})
</script>

<style scoped>
.webview-empty {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 28rpx;
}
</style>
