<template>
  <view class="gallery">
    <swiper
      v-if="urls.length > 1"
      class="gallery__swiper"
      :style="{ height: swiperHeight + 'px' }"
      circular
      :indicator-dots="true"
      indicator-color="rgba(0,0,0,0.15)"
      indicator-active-color="#1DB954"
      @change="onChange"
    >
      <swiper-item v-for="(url, i) in urls" :key="`${url}-${i}`">
        <view class="gallery__slide">
          <image
            class="gallery__img"
            :src="url"
            mode="widthFix"
            @load="(e) => onLoad(e, i)"
            @click.stop="onPreview(i)"
          />
        </view>
      </swiper-item>
    </swiper>
    <image
      v-else-if="urls.length === 1"
      class="gallery__img"
      :src="urls[0]"
      mode="widthFix"
      @click.stop="onPreview(0)"
    />
    <view v-else class="gallery__empty">
      <slot />
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { previewImages } from '@/utils/previewImage.js'

const props = defineProps({
  /** 图片 URL 列表 */
  urls: { type: Array, default: () => [] },
  /** 是否允许点击预览 */
  preview: { type: Boolean, default: true },
})

const emit = defineEmits(['change'])

const current = ref(0)
/** 多图 swiper 高度（px），按当前图真实比例计算，保证完整展示 */
const swiperHeight = ref(Math.round((uni.getSystemInfoSync?.().windowWidth || 375)))

watch(
  () => props.urls,
  () => {
    current.value = 0
  },
)

function onChange(e) {
  current.value = e?.detail?.current || 0
  emit('change', current.value)
}

function onLoad(e, index) {
  const w = Number(e?.detail?.width || 0)
  const h = Number(e?.detail?.height || 0)
  if (!w || !h) return
  // 仅用当前可见图（或首图）更新高度，避免闪动
  if (index !== 0 && index !== current.value) return
  const winW = uni.getSystemInfoSync?.().windowWidth || 375
  const next = Math.round((h / w) * winW)
  // 限制极端长图，仍保证主体完整可见
  swiperHeight.value = Math.min(Math.max(next, 200), Math.round(winW * 1.6))
}

function onPreview(index) {
  if (!props.preview || !props.urls?.length) return
  previewImages(props.urls, index)
}
</script>

<style lang="scss" scoped>
.gallery {
  width: 100%;
  min-height: 280rpx;
  background: #f0f2f5;
  overflow: hidden;
}

.gallery__swiper {
  width: 100%;
  min-height: 280rpx;
}

.gallery__slide {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}

.gallery__img {
  width: 100%;
  min-height: 280rpx;
  display: block;
  vertical-align: top;
  background: #f0f2f5;
}

.gallery__empty {
  width: 100%;
  min-height: 420rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}
</style>
