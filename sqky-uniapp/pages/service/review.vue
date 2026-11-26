<template>
  <view class="review-page">
  <sqx-nav-bar title="服务评价" />

    <view class="service-name">{{ serviceName || '上门服务' }}</view>
    <view class="score-block">
      <text class="label">服务评分</text>
      <u-rate v-model="score" activeColor="#FF9500" :size="28" />
    </view>
    <view class="content-block">
      <text class="label">评价内容</text>
      <textarea
        v-model="content"
        class="textarea"
        maxlength="200"
        placeholder="说说本次服务体验（选填）"
      />
    </view>
    <view class="footer">
      <view class="btn" @click="submit">提交评价</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiServiceReview, apiServiceReviewDetail, apiOrderDetail } from '@/api/index.js'
import { showToast } from '@/utils/index.js'

const orderId = ref('')
const serviceName = ref('')
const score = ref(5)
const content = ref('')
const submitting = ref(false)

/** onLoad 并行拉订单详情与评价详情，有历史评价则回显星级与内容 */
onLoad(async (opts) => {
  orderId.value = opts.orderId || ''
  if (!orderId.value) return
  try {
    const [orderRes, reviewRes] = await Promise.all([
      apiOrderDetail(orderId.value),
      apiServiceReviewDetail(orderId.value),
    ])
    if (orderRes.code === 0 && orderRes.data?.items?.[0]) {
      serviceName.value = orderRes.data.items[0].productName || orderRes.data.items[0].name || ''
    }
    if (reviewRes.code === 0 && reviewRes.data) {
      const review = reviewRes.data
      if (review.serviceName) serviceName.value = review.serviceName
      if (review.score != null) score.value = review.score
      if (review.content != null) content.value = review.content
    }
  } catch (e) {
    showToast('加载失败，请稍后重试')
  }
})

const submit = async () => {
  if (submitting.value) return
  if (!score.value || score.value < 1) {
    showToast('请选择评分')
    return
  }
  submitting.value = true
  try {
    const res = await apiServiceReview({
      orderId: orderId.value,
      score: score.value,
      content: content.value,
    })
    if (res.code === 0) {
      showToast('评价成功', 'success')
      setTimeout(() => uni.navigateBack(), 800)
    } else {
      showToast(res.msg || '评价失败')
    }
  } catch (e) {
    showToast('评价失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.review-page {
  min-height: 100vh;
  background: #f5f7f9;
  padding: 32rpx;
}
.service-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #222;
  margin-bottom: 32rpx;
}
.score-block,
.content-block {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
}
.label {
  display: block;
  font-size: 28rpx;
  color: #666;
  margin-bottom: 20rpx;
}
.textarea {
  width: 100%;
  min-height: 200rpx;
  font-size: 28rpx;
  color: #333;
}
.footer {
  margin-top: 48rpx;
}
.btn {
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #1db954;
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
}
</style>
