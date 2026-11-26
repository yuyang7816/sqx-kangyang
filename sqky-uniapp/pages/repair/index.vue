<template>
  <view class="repair-page">
    <sqx-nav-bar title="社区报修">
      <template v-if="!isStaffUser" #right>
        <view class="nav-record-btn" @click="goRepairList">报修记录</view>
      </template>
    </sqx-nav-bar>

    <view v-if="isStaffUser" class="staff-gate">
      <sqx-empty
        use-uicon
        icon="setting"
        text="员工请在员工中心处理报修工单"
        btn-text="前往报修工单"
        @action="goStaffRepair"
      />
    </view>

    <template v-else>
    <scroll-view scroll-y class="repair-scroll" :show-scrollbar="false">
      <view class="form-body">
        <view class="form-card">
          <!-- 报修类型：表单一览，等高校换行，避免顶栏横滑长短参差 -->
          <view class="field">
            <text class="field__label required">报修类型</text>
            <view class="type-grid">
              <view
                v-for="item in repairTypes"
                :key="item.value"
                :class="['type-chip', form.repairType === item.value && 'type-chip--on']"
                @click="form.repairType = item.value"
              >{{ item.label }}</view>
            </view>
          </view>

          <view class="field">
            <text class="field__label required">报修位置</text>
            <view class="field__control">
              <u-input
                v-model="form.location"
                placeholder="如：3号楼1单元电梯"
                :customStyle="inputStyle"
                clearable
              />
            </view>
          </view>

          <view class="field">
            <view class="field__label-row">
              <text class="field__label required">问题描述</text>
              <text class="field__count">{{ form.description.length }}/200</text>
            </view>
            <view class="field__control field__control--area">
              <textarea
                class="field__textarea"
                v-model="form.description"
                placeholder="请说明故障位置与现象，便于快速处理"
                placeholder-class="field__placeholder"
                maxlength="200"
                :auto-height="true"
                :show-confirm-bar="false"
              />
            </view>
          </view>

          <view class="field">
            <view class="field__label-row">
              <text class="field__label">现场照片</text>
              <text class="field__hint">最多 4 张</text>
            </view>
            <view class="photo-grid">
              <view v-for="(img, idx) in form.images" :key="idx" class="photo-item">
                <sqx-image class="photo-item__img" :src="img" :urls="form.images" mode="aspectFill" />
                <view class="photo-item__del" @click.stop="removeImage(idx)">
                  <u-icon name="close" size="20" color="#fff" />
                </view>
              </view>
              <view
                v-if="form.images.length < 4"
                class="photo-add"
                @click="chooseImage"
              >
                <u-icon name="camera" size="40" :color="iconMuted" />
                <text class="photo-add__text">添加</text>
              </view>
            </view>
          </view>

          <view class="field field--last">
            <text class="field__label required">联系电话</text>
            <view class="field__control">
              <u-input
                v-model="form.contactPhone"
                type="number"
                placeholder="便于师傅联系您"
                maxlength="11"
                :customStyle="inputStyle"
                clearable
              />
            </view>
          </view>
        </view>

        <view class="safe-bottom" />
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="btn-submit" :class="{ disabled: submitting }" @click="onSubmit">
        <u-loading-icon v-if="submitting" color="#fff" size="32" />
        <text v-else>提交报修</text>
      </view>
    </view>
    </template>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { apiRepairTypes, apiSubmitRepair } from '@/api/index.js'
import { showToast, chooseAndUploadImages, checkLogin } from '@/utils/index.js'
import { isServiceStaff } from '@/utils/user.js'
import { useStore } from '@/store/index.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const isStaffUser = computed(() => isServiceStaff(store.userInfo))
const repairTypes = ref([])
const form = reactive({
  repairType: '',
  description: '',
  images: [],
  location: store.userInfo?.address || '',
  contactPhone: store.userInfo?.phone || '',
})
const submitting = ref(false)
const iconMuted = SHELL_TOKENS.textSecondary

const inputStyle = {
  background: 'transparent',
  borderRadius: '0',
  border: 'none',
  height: '88rpx',
  fontSize: '28rpx',
  color: SHELL_TOKENS.textBody,
}

const loadRepairTypes = async () => {
  try {
    const res = await apiRepairTypes()
    if (res.code === 0 && Array.isArray(res.data) && res.data.length) {
      repairTypes.value = res.data.map((item) => ({
        label: item.label || item.name || item.code,
        value: item.code || item.value,
      }))
      if (!form.repairType) form.repairType = repairTypes.value[0].value
    } else {
      repairTypes.value = []
      showToast(res.msg || '报修类型加载失败')
    }
  } catch (e) {
    repairTypes.value = []
    showToast('报修类型加载失败')
  }
}

onLoad(() => {
  uni.setNavigationBarTitle({ title: '社区报修' })
  if (!checkLogin()) {
    uni.navigateBack()
    return
  }
  if (isStaffUser.value) return
  loadRepairTypes()
})

const chooseImage = async () => {
  if (form.images.length >= 4) {
    showToast('最多上传4张图片')
    return
  }
  try {
    const remaining = 4 - form.images.length
    const paths = await chooseAndUploadImages(remaining)
    form.images = [...form.images, ...paths].slice(0, 4)
  } catch (e) {}
}

const removeImage = (idx) => {
  form.images.splice(idx, 1)
}

const validate = () => {
  if (!form.repairType) {
    showToast('请选择报修类型')
    return false
  }
  if (!form.location.trim()) {
    showToast('请输入报修位置')
    return false
  }
  if (!form.description.trim()) {
    showToast('请输入问题描述')
    return false
  }
  if (!form.contactPhone.trim()) {
    showToast('请输入联系电话')
    return false
  }
  if (!/^1[3-9]\d{9}$/.test(form.contactPhone)) {
    showToast('请输入正确的手机号')
    return false
  }
  return true
}

const onSubmit = async () => {
  if (isStaffUser.value) {
    showToast('员工请在员工中心处理报修')
    return
  }
  if (submitting.value) return
  if (!validate()) return
  submitting.value = true
  try {
    const res = await apiSubmitRepair({
      repairType: form.repairType,
      description: form.description.trim(),
      images: form.images,
      location: form.location.trim(),
      contactPhone: form.contactPhone.trim(),
    })
    if (res.code === 0) {
      showToast('报修提交成功', 'success')
      setTimeout(() => {
        uni.navigateTo({ url: '/pages/repair/list' })
      }, 1500)
    } else {
      showToast(res.msg || '提交失败，请重试')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  } finally {
    submitting.value = false
  }
}

const goRepairList = () => {
  if (isStaffUser.value) return
  uni.navigateTo({ url: '/pages/repair/list' })
}

const goStaffRepair = () => {
  uni.navigateTo({ url: '/pages/staff/repair' })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.repair-page {
  height: 100vh;
  background: $sqx-bg-page;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.staff-gate {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx $sqx-gap-page;
  box-sizing: border-box;
}

.nav-record-btn {
  margin-right: 8rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  height: $sqx-btn-h-sm;
  min-width: 136rpx;
  padding: 0 $sqx-btn-px-sm;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border: 1rpx solid rgba(29, 185, 84, 0.28);
  font-size: $sqx-btn-fs-sm;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  flex-shrink: 0;

  &:active {
    opacity: 0.85;
  }
}

.repair-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
}

.form-body {
  padding: $sqx-gap-page;
  padding-bottom: 24rpx;
  box-sizing: border-box;
}

.form-card {
  background: $sqx-bg-card;
  border-radius: $sqx-radius-xl;
  padding: 28rpx 28rpx 8rpx;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
}

.field {
  margin-bottom: 28rpx;
}

.field--last {
  margin-bottom: 20rpx;
}

.field__label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14rpx;
}

.field__label {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.4;
  margin-bottom: 14rpx;

  .field__label-row & {
    margin-bottom: 0;
  }

  &.required::before {
    content: '*';
    color: $sqx-danger;
    margin-right: 6rpx;
  }
}

.field__count,
.field__hint {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  line-height: 1.4;
}

.type-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  padding: 20rpx;
  border: 1rpx solid #E8E8E8;
  border-radius: $sqx-radius-xl;
  box-sizing: border-box;
}

.type-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  /* 略大于 sm：当前 2～4 字类型可排满首行 5 个；文案变长则自然换行 */
  height: 52rpx;
  padding: 0 16rpx;
  border-radius: $sqx-radius-round;
  background: $sqx-bg-page;
  color: $sqx-text-body;
  font-size: 26rpx;
  font-weight: 500;
  line-height: 1;
  border: 2rpx solid transparent;
  white-space: nowrap;
  flex-shrink: 0;

  &:active:not(.type-chip--on) {
    background: rgba(29, 185, 84, 0.1);
  }
}

.type-chip--on {
  background: $sqx-brand-light;
  color: $sqx-brand-dark;
  border-color: $sqx-brand;
  font-weight: 600;
}

.field__control {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 0 24rpx;
  min-height: 88rpx;
  display: flex;
  align-items: center;
  box-sizing: border-box;

  &:focus-within {
    border-color: rgba(29, 185, 84, 0.45);
  }
}

.field__control--area {
  align-items: stretch;
  padding: 20rpx 24rpx;
  min-height: 200rpx;
}

.field__textarea {
  width: 100%;
  min-height: 160rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
  line-height: 1.6;
  box-sizing: border-box;
}

.field__placeholder {
  color: $sqx-text-placeholder;
}

.field__control :deep(.u-input__content__field-wrapper__field) {
  font-size: 28rpx;
  color: $sqx-text-body;
}

.photo-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.photo-item {
  position: relative;
  width: 152rpx;
  height: 152rpx;
  border-radius: $sqx-radius-md;
  overflow: hidden;
  background: $sqx-bg-page;
}

.photo-item__img {
  width: 100%;
  height: 100%;
  display: block;
}

.photo-item__del {
  position: absolute;
  top: 6rpx;
  right: 6rpx;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.photo-add {
  width: 152rpx;
  height: 152rpx;
  border-radius: $sqx-radius-md;
  border: 2rpx dashed $sqx-divider;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  background: $sqx-bg-page;
  box-sizing: border-box;

  &:active {
    border-color: $sqx-brand;
    background: $sqx-brand-light;
  }
}

.photo-add__text {
  font-size: 24rpx;
  color: $sqx-text-placeholder;
  line-height: 1;
}

.safe-bottom {
  height: calc(140rpx + constant(safe-area-inset-bottom));
  height: calc(140rpx + env(safe-area-inset-bottom));
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  box-shadow: $sqx-shadow-footer;
  box-sizing: border-box;
}

.btn-submit {
  width: 100%;
  height: $sqx-btn-h-lg;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: $sqx-btn-fs-lg;
  color: #fff;
  border-radius: $sqx-radius-round;
  background: $sqx-brand-gradient;
  font-weight: 700;
  box-shadow: 0 4rpx 16rpx rgba(29, 185, 84, 0.22);

  &:not(.disabled):active {
    opacity: 0.9;
  }
}

.btn-submit.disabled {
  opacity: 0.55;
}
</style>
