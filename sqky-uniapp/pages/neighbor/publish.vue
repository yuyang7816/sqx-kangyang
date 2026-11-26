<template>
  <view class="publish-page">
    <sqx-nav-bar title="发布信息" />

    <view class="block-type-picker">
      <sqx-chip-scroll
        :items="typeOptions"
        :active-key="form.type"
        label-key="label"
        value-key="value"
        @change="onTypeChange"
      />
    </view>

    <view class="form-body">
      <view v-if="realnameTip" class="info-banner" @click="goRealname">
        <u-icon name="info-circle-fill" color="var(--sqx-brand)" size="36" />
        <text class="info-banner__text">{{ realnameTip }}</text>
        <u-icon v-if="!isVerified" name="arrow-right" color="var(--sqx-brand-dark)" size="28" />
      </view>

<!--      <view v-if="aiAuditEnabled" class="audit-tip">-->
<!--      <u-icon name="checkmark-circle" size="28" color="var(&#45;&#45;sqx-brand)" />-->
<!--        <text class="audit-tip__text">开启智能审核后，内容合规将自动发布</text>-->
<!--      </view>-->

      <view class="form-card">
        <view class="field">
          <view class="field__head">
            <text class="field__label required">标题</text>
            <text class="field__counter">{{ form.title.length }}/50</text>
          </view>
          <view class="field__control">
            <u-input
              v-model="form.title"
              placeholder="一句话说清你要发布的内容"
              maxlength="50"
              :customStyle="inputStyle"
              clearable
            />
          </view>
        </view>

        <view class="field-divider" />

        <view class="field">
          <view class="field__head">
            <text class="field__label required">详细描述</text>
            <text class="field__counter">{{ form.description.length }}/500</text>
          </view>
          <view class="field__textarea">
            <textarea
              class="form-textarea"
              v-model="form.description"
              placeholder="补充成色、取货方式、联系时段等，方便邻居更快对接"
              placeholder-class="textarea-placeholder"
              maxlength="500"
              auto-height
            />
          </view>
        </view>

        <view v-if="form.type !== 'help'" class="field-divider" />

        <view v-if="form.type !== 'help'" class="field">
          <view class="field__head">
            <text class="field__label">价格</text>
            <text class="field__hint">不填则显示「面议」</text>
          </view>
          <view class="field__control field__control--price">
            <text class="price-prefix">¥</text>
            <u-input
              v-model="form.price"
              type="digit"
              placeholder="0.00"
              :customStyle="priceInputStyle"
            />
          </view>
        </view>

        <view class="field-divider" />

        <view class="field field--last">
          <view class="field__head">
            <text class="field__label">上传图片</text>
            <text class="field__hint">{{ form.images.length }}/6</text>
          </view>
          <view class="image-grid">
            <view class="image-item" v-for="(img, idx) in form.images" :key="idx">
              <sqx-image class="image-item__preview" :src="img" :urls="form.images" mode="aspectFill" />
              <view class="image-item__delete" @click.stop="removeImage(idx)">
                <u-icon name="close" size="12" color="#fff" />
              </view>
            </view>
            <view
              v-if="form.images.length < 6"
              class="image-add"
              @click="chooseImage"
            >
              <u-icon name="camera" size="44" :color="iconMuted" />
              <text class="image-add__text">添加图片</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="footer-placeholder" />

    <view class="footer-bar">
      <view class="submit-btn" :class="{ 'submit-btn--disabled': submitting }" @click="onSubmit">
        <view v-if="submitting" class="submit-btn__loading">
          <u-loading-icon color="#fff" size="28" />
          <text class="submit-btn__loading-text">{{ submitHint }}</text>
        </view>
        <view v-else class="submit-btn__inner">
          <text class="submit-btn__text">发布</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { apiNeighborPublish, apiDictItems, apiGetSysConfig, DICT_TYPE } from '@/api/index.js'
import { showToast, chooseAndUploadImages, checkLogin, checkRealname } from '@/utils/index.js'
import { fetchAndSaveUserInfo, isRealnamePending, isRealnameVerified } from '@/utils/user.js'
import { normalizeDictItems } from '@/utils/communityLife.js'
import { useStore } from '@/store/index.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'
import SqxChipScroll from '@/components/sqx-chip-scroll/sqx-chip-scroll.vue'

const store = useStore()

const typeOptions = ref([
  { label: '闲置', value: 'secondhand' },
  { label: '求助', value: 'help' },
  { label: '分享', value: 'rent' },
])

async function loadNeighborTypes() {
  try {
    const res = await apiDictItems(DICT_TYPE.NEIGHBOR)
    if (res?.code === 0 && res.data?.length) {
      typeOptions.value = normalizeDictItems(res.data)
      if (!typeOptions.value.some((t) => t.value === form.type)) {
        form.type = typeOptions.value[0]?.value || 'secondhand'
      }
    }
  } catch (e) {}
}

const form = reactive({
  type: 'secondhand',
  title: '',
  description: '',
  price: '',
  images: [],
})

const submitting = ref(false)
const aiAuditEnabled = ref(false)
const realnameStatus = ref(store.userInfo?.realnameStatus ?? 0)
const iconMuted = SHELL_TOKENS.textSecondary

const submitHint = computed(() =>
  aiAuditEnabled.value ? '智能审核中，请稍候' : '提交中…'
)

const inputStyle = {
  background: 'transparent',
  borderRadius: '0',
  border: 'none',
  height: '88rpx',
  fontSize: '28rpx',
  color: SHELL_TOKENS.textBody,
}

const priceInputStyle = {
  ...inputStyle,
  flex: 1,
}

const isVerified = computed(() =>
  isRealnameVerified({ realnameStatus: realnameStatus.value })
)

const realnameTip = computed(() => {
  const s = realnameStatus.value
  if (isRealnameVerified({ realnameStatus: s })) return ''
  if (isRealnamePending({ realnameStatus: s })) {
    return '实名认证审核中，审核通过后可发布邻里信息'
  }
  return '发布邻里信息需先完成实名认证'
})

onLoad(() => {
  uni.setNavigationBarTitle({ title: '发布信息' })
  if (!checkLogin()) {
    uni.navigateBack()
    return
  }
  loadNeighborTypes()
  loadAiAuditSwitch()
})

async function loadAiAuditSwitch() {
  try {
    const res = await apiGetSysConfig('baiduyun_kaiguan')
    const val = String(res?.data?.value ?? res?.data ?? '').trim()
    aiAuditEnabled.value = res?.code === 0 && val === '1'
  } catch (e) {
    aiAuditEnabled.value = false
  }
}

onShow(async () => {
  const info = await fetchAndSaveUserInfo()
  if (info) realnameStatus.value = info.realnameStatus ?? 0
})

const onTypeChange = ({ value }) => {
  form.type = value
  if (value === 'help') form.price = ''
}

const goRealname = () => {
  if (isVerified.value || isRealnamePending({ realnameStatus: realnameStatus.value })) return
  uni.navigateTo({ url: '/pages/auth/realname' })
}

const chooseImage = async () => {
  if (form.images.length >= 6) {
    showToast('最多上传6张图片')
    return
  }
  try {
    const remaining = 6 - form.images.length
    const paths = await chooseAndUploadImages(remaining)
    form.images = [...form.images, ...paths].slice(0, 6)
  } catch (e) {}
}

const removeImage = (idx) => {
  form.images.splice(idx, 1)
}

const validate = () => {
  if (!form.title.trim()) {
    showToast('请输入标题')
    return false
  }
  if (form.title.length > 50) {
    showToast('标题不能超过50字')
    return false
  }
  if (!form.description.trim()) {
    showToast('请输入详细描述')
    return false
  }
  if (form.description.length > 500) {
    showToast('描述不能超过500字')
    return false
  }
  return true
}

const onSubmit = async () => {
  if (submitting.value) return
  if (!checkLogin()) return
  if (!checkRealname()) return
  if (!validate()) return
  submitting.value = true
  try {
    const res = await apiNeighborPublish(form)
    if (res.code === 0) {
      const autoPublished = !!(res.data && (res.data.autoPublished || res.data.auditStatus === 1))
      showToast(autoPublished ? '发布成功' : '提交成功，等待审核', 'success')
      setTimeout(() => uni.navigateBack(), 1500)
    } else {
      showToast(res.msg || '发布失败，请重试')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.publish-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
  padding-bottom: calc(144rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(144rpx + env(safe-area-inset-bottom));
}

.block-type-picker {
  margin-top: 4rpx;
  padding: 16rpx 0 8rpx;
  position: sticky;
  top: 0;
  z-index: 10;
  background: $sqx-bg-page;
}

.form-body {
  padding: 8rpx $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  box-sizing: border-box;
}

.info-banner,
.audit-tip {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 20rpx 24rpx;
  border-radius: $sqx-radius-lg;
  background: $sqx-brand-light;
  box-sizing: border-box;
}

.info-banner:active {
  opacity: 0.88;
}

.info-banner__text,
.audit-tip__text {
  flex: 1;
  font-size: 24rpx;
  color: $sqx-brand-dark;
  line-height: 1.5;
}

.form-card {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  box-shadow: $sqx-shadow-card;
  padding: 8rpx 28rpx 28rpx;
  box-sizing: border-box;
}

.field {
  padding-top: 24rpx;

  &--last {
    padding-bottom: 0;
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 14rpx;
  }

  &__label {
    font-size: 28rpx;
    font-weight: 700;
    color: $sqx-text-primary;
    line-height: 1.3;

    &.required::before {
      content: '*';
      color: $sqx-danger;
      margin-right: 4rpx;
    }
  }

  &__counter,
  &__hint {
    font-size: 24rpx;
    color: $sqx-text-secondary;
    line-height: 1.3;
  }

  &__control {
    background: $sqx-bg-page;
    border: 2rpx solid transparent;
    border-radius: $sqx-radius-md;
    padding: 0 24rpx;
    min-height: 88rpx;
    display: flex;
    align-items: center;
    box-sizing: border-box;
    transition: border-color 0.2s, background 0.2s;

    &--price {
      gap: 8rpx;
    }

    &:focus-within {
      border-color: rgba(29, 185, 84, 0.4);
      background: #fff;
    }
  }

  &__textarea {
    background: $sqx-bg-page;
    border: 2rpx solid transparent;
    border-radius: $sqx-radius-md;
    padding: 20rpx 24rpx;
    box-sizing: border-box;
    transition: border-color 0.2s, background 0.2s;

    &:focus-within {
      border-color: rgba(29, 185, 84, 0.4);
      background: #fff;
    }
  }
}

.field-divider {
  height: 1rpx;
  margin-top: 24rpx;
  background: $sqx-border;
}

.field__control :deep(.u-input__content__field-wrapper__field) {
  font-size: 28rpx;
  color: $sqx-text-body;
}

.price-prefix {
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-orange;
  flex-shrink: 0;
}

.form-textarea {
  width: 100%;
  min-height: 220rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.65;
  box-sizing: border-box;
}

.textarea-placeholder {
  color: $sqx-text-placeholder;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.image-item {
  position: relative;
  width: 168rpx;
  height: 168rpx;
  border-radius: $sqx-radius-md;
  overflow: hidden;
  background: $sqx-bg-page;

  &__preview {
    width: 100%;
    height: 100%;
  }

  &__delete {
    position: absolute;
    top: 6rpx;
    right: 6rpx;
    width: 28rpx;
    height: 28rpx;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.45);
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.image-add {
  width: 168rpx;
  height: 168rpx;
  border-radius: $sqx-radius-md;
  border: 2rpx dashed $sqx-divider;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  background: $sqx-bg-page;
  box-sizing: border-box;

  &:active {
    border-color: $sqx-brand;
    background: $sqx-brand-light;
  }

  &__text {
    font-size: 22rpx;
    color: $sqx-text-placeholder;
    line-height: 1.3;
  }
}

.footer-placeholder {
  height: calc(136rpx + constant(safe-area-inset-bottom));
  height: calc(136rpx + env(safe-area-inset-bottom));
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: $sqx-shadow-footer;
  box-sizing: border-box;
}

.submit-btn {
  width: 100%;
  height: 96rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-gradient;
  box-shadow: 0 4rpx 16rpx rgba(29, 185, 84, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;

  &:not(.submit-btn--disabled):active {
    opacity: 0.92;
  }

  &--disabled {
    opacity: 0.72;
  }

  &__inner {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__text {
    font-size: 32rpx;
    font-weight: 700;
    color: #fff;
    line-height: 1;
    letter-spacing: 2rpx;
  }

  &__loading {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12rpx;
  }

  &__loading-text {
    font-size: 28rpx;
    font-weight: 600;
    color: #fff;
    line-height: 1;
  }
}
</style>
