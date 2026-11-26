<template>
  <view class="health-record-page">
    <sqx-nav-bar title="健康档案" />

    <view class="record-body">
      <!-- 基础信息 · 对齐原型 12_健康档案 -->
      <sqx-card padding="lg" :radius="24" margin="24rpx 24rpx 0" class="form-card">
        <view class="form-card__title">
          <view class="form-card__icon" aria-hidden="true">
            <u-icon name="account-fill" color="#1DB954" :size="18" />
          </view>
          <text class="form-card__title-text">基础信息</text>
        </view>

        <view class="input-group">
          <view class="input-label">姓名</view>
          <view class="input-wrap">
            <u-input v-model="form.name" placeholder="请输入姓名" :customStyle="inputStyle" clearable />
          </view>
        </view>

        <view class="input-row">
          <view class="input-group input-group--half">
            <view class="input-label">年龄</view>
            <view class="input-wrap">
              <u-input
                v-model="form.age"
                placeholder="请输入年龄"
                type="text"
                maxlength="3"
                :customStyle="inputStyle"
                @update:modelValue="onAgeInput"
              />
            </view>
          </view>
          <view class="input-group input-group--half">
            <view class="input-label">性别</view>
            <view class="input-wrap">
              <u-input v-model="form.gender" placeholder="男/女" :customStyle="inputStyle" />
            </view>
          </view>
        </view>

        <view class="input-group">
          <view class="input-label">联系电话</view>
          <view class="input-wrap">
            <u-input v-model="form.phone" placeholder="请输入联系电话" type="number" maxlength="11" :customStyle="inputStyle" />
          </view>
        </view>
      </sqx-card>

      <!-- 健康状况 -->
      <sqx-card padding="lg" :radius="24" margin="20rpx 24rpx 0" class="form-card">
        <view class="form-card__title">
          <view class="form-card__icon" aria-hidden="true">
            <u-icon name="heart-fill" color="#1DB954" :size="18" />
          </view>
          <text class="form-card__title-text">健康状况</text>
        </view>

        <view class="input-group">
          <view class="input-label">既往病史（可多选）</view>
          <view class="tag-group">
            <view
              v-for="tag in diseaseOptions"
              :key="tag"
              :class="['disease-tag', form.chronicDiseases.includes(tag) && 'disease-tag--active']"
              @click="toggleDisease(tag)"
            >{{ tag }}</view>
            <view class="disease-tag disease-tag--add" @click="openCustomDiseaseInput">+ 添加</view>
          </view>
          <view v-if="showCustomDiseaseInput" class="custom-disease-row">
            <view class="input-wrap custom-disease-row__input">
              <u-input
                v-model="customDiseaseInput"
                placeholder="输入其他病史，如：慢阻肺"
                maxlength="20"
                :focus="showCustomDiseaseInput"
                :customStyle="inputStyle"
                @confirm="addCustomDisease"
              />
            </view>
            <view class="custom-disease-row__btn" @click="addCustomDisease">确定</view>
            <view class="custom-disease-row__cancel" @click="cancelCustomDisease">取消</view>
          </view>
        </view>
      </sqx-card>
    </view>

    <view class="footer-bar">
      <view :class="['btn-primary', saving && 'disabled']" @click="saveProfile">
        {{ saving ? '保存中...' : '保存修改' }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import {
  apiGetHealthProfile,
  apiSaveHealthProfile,
  apiGetUserInfo,
} from '@/api/index.js'
import { checkLogin, showToast } from '@/utils/index.js'
import { buildProfileSavePayload, mergeHealthIdentityFromUser, sanitizeIntegerInput, sanitizeMeasureInput } from '@/utils/health.js'
import { normalizeUserInfo } from '@/utils/user.js'
import { SHELL_TOKENS } from '@/styles/shell-tokens.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'

const inputStyle = {
  background: 'transparent',
  borderRadius: '0',
  border: 'none',
  height: '88rpx',
  fontSize: '28rpx',
  color: SHELL_TOKENS.textBody,
}

const form = reactive({
  name: '',
  age: '',
  gender: '',
  bloodType: '',
  height: '',
  weight: '',
  allergies: '',
  phone: '',
  avatar: '',
  chronicDiseases: [],
})

const PRESET_DISEASES = ['高血压', '冠心病', '糖尿病', '哮喘', '关节炎']
const diseaseOptions = ref([...PRESET_DISEASES])
const showCustomDiseaseInput = ref(false)
const customDiseaseInput = ref('')

const saving = ref(false)

const syncDiseaseOptions = (diseases = []) => {
  const customs = (diseases || []).filter((d) => d && !PRESET_DISEASES.includes(d))
  diseaseOptions.value = [...PRESET_DISEASES, ...customs]
}

const toggleDisease = (tag) => {
  const idx = form.chronicDiseases.indexOf(tag)
  if (idx > -1) form.chronicDiseases.splice(idx, 1)
  else form.chronicDiseases.push(tag)
}

const openCustomDiseaseInput = () => {
  showCustomDiseaseInput.value = true
  customDiseaseInput.value = ''
}

const cancelCustomDisease = () => {
  showCustomDiseaseInput.value = false
  customDiseaseInput.value = ''
}

const addCustomDisease = () => {
  const name = (customDiseaseInput.value || '').trim()
  if (!name) return showToast('请输入病史名称')
  if (!diseaseOptions.value.includes(name)) {
    diseaseOptions.value.push(name)
  }
  if (!form.chronicDiseases.includes(name)) {
    form.chronicDiseases.push(name)
  } else {
    showToast('已添加过该病史')
  }
  cancelCustomDisease()
}

const onAgeInput = (v) => { form.age = sanitizeIntegerInput(v) }

const loadProfile = async () => {
  try {
    const [healthRes, userRes] = await Promise.all([apiGetHealthProfile(), apiGetUserInfo()])
    const user = userRes?.code === 0 && userRes.data ? normalizeUserInfo(userRes.data) : null
    let d = healthRes.code === 0 && healthRes.data ? healthRes.data : {}
    if (user) {
      d = mergeHealthIdentityFromUser(d, user)
    }
    if (healthRes.code === 0 || user) {
      form.name = d.name || ''
      form.age = sanitizeIntegerInput(d.age != null && d.age !== '' ? String(d.age) : '')
      form.gender = d.gender || ''
      form.bloodType = d.bloodType || ''
      form.height = sanitizeMeasureInput(d.height != null ? String(d.height) : '')
      form.weight = sanitizeMeasureInput(d.weight != null ? String(d.weight) : '')
      form.allergies = d.allergies || ''
      form.phone = d.phone || d.userPhone || user?.phone || ''
      form.avatar = d.avatar || user?.avatar || ''
      form.chronicDiseases = d.diseases || []
      syncDiseaseOptions(form.chronicDiseases)
    }
  } catch (e) {
    console.error(e)
  }
}

const saveProfile = async () => {
  if (saving.value) return
  if (!form.name.trim()) return showToast('请输入姓名')
  if (!form.age) return showToast('请输入年龄')
  if (!form.gender) return showToast('请选择性别')
  saving.value = true
  try {
    const res = await apiSaveHealthProfile(buildProfileSavePayload(form))
    if (res.code === 0) {
      showToast('保存成功', 'success')
      setTimeout(() => {
        const pages = getCurrentPages()
        if (pages.length > 1) {
          uni.navigateBack()
        } else {
          uni.switchTab({ url: '/pages/index/index' })
        }
      }, 800)
    } else {
      showToast(res.msg || '保存失败')
    }
  } catch (e) {
    showToast('网络异常，请重试')
  } finally {
    saving.value = false
  }
}

onShow(() => {
  if (!checkLogin()) return
  loadProfile()
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.health-record-page {
  min-height: 100vh;
  background: $sqx-bg-page;
  box-sizing: border-box;
  padding-bottom: calc(144rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(144rpx + env(safe-area-inset-bottom));
}

.input-row {
  display: flex;
  gap: 20rpx;
}

.input-group--half {
  flex: 1;
  min-width: 0;
}

.record-body {
  padding-bottom: $sqx-gap-section;
  box-sizing: border-box;
}

/* form inputs（对齐 realname 样板） */
.input-group {
  margin-bottom: 28rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.input-label {
  font-size: 28rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;

  &.required::before {
    content: '*';
    color: $sqx-danger;
    margin-right: 4rpx;
  }
}

.input-wrap {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 0 24rpx;
  min-height: 88rpx;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.input-wrap :deep(.u-input__content__field-wrapper__field) {
  font-size: 28rpx;
  color: $sqx-text-body;
}

.textarea-wrap {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 16rpx 24rpx;
  box-sizing: border-box;

  :deep(.u-textarea__field) {
    font-size: 28rpx;
    color: $sqx-text-body;
    line-height: 1.5;
  }

  :deep(.u-textarea__count) {
    font-size: 26rpx;
    color: $sqx-text-secondary;
  }
}

.gender-group {
  display: flex;
  gap: 20rpx;
}

.gender-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 32rpx;
  border-radius: $sqx-radius-pill;
  border: 2rpx solid $sqx-divider;
  color: $sqx-text-secondary;
  font-size: 28rpx;
  font-weight: 500;
  transition: background 0.2s, color 0.2s, border-color 0.2s, box-shadow 0.2s;
  box-sizing: border-box;

  &:active:not(.gender-btn--active) {
    background: rgba(29, 185, 84, 0.08);
  }

  &--active {
    background: $sqx-brand;
    border-color: $sqx-brand;
    color: #fff;
    font-weight: 700;
    box-shadow: 0 2rpx 8rpx rgba(29, 185, 84, 0.35);
  }

  &--female {
    background: #FF6B9D;
    border-color: #FF6B9D;
    box-shadow: 0 2rpx 8rpx rgba(255, 107, 157, 0.35);
  }
}

.blood-type-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.blood-type-chip {
  padding: 10rpx 24rpx;
  border-radius: $sqx-radius-pill;
  border: 1rpx solid rgba(29, 185, 84, 0.25);
  color: $sqx-text-body;
  font-size: 26rpx;
  font-weight: 500;
  box-sizing: border-box;
  transition: background 0.2s, color 0.2s, border-color 0.2s, box-shadow 0.2s;

  &:active:not(.blood-type-chip--active) {
    background: rgba(29, 185, 84, 0.12);
  }

  &--active {
    border-color: $sqx-brand;
    color: $sqx-brand;
    background: $sqx-brand-light;
    font-weight: 600;
    box-shadow: 0 2rpx 8rpx rgba(29, 185, 84, 0.22);
  }
}

/* block: basic-info · 区块标题图标井 */
.form-card__title {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: $sqx-gap-section;
  line-height: 1.4;
}

.form-card__icon {
  width: 48rpx;
  height: 48rpx;
  border-radius: 14rpx;
  background: $sqx-brand-light;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-sizing: border-box;
}

.form-card__title-text {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.3;
  letter-spacing: 0.5rpx;
}

.section-subtitle {
  font-size: 28rpx;
  color: $sqx-text-secondary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.tag-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.disease-tag {
  padding: 12rpx 28rpx;
  border-radius: $sqx-radius-pill;
  border: 1rpx solid $sqx-border;
  color: $sqx-text-secondary;
  font-size: 26rpx;
  font-weight: 500;
  box-sizing: border-box;
  background: #fff;

  &--active {
    border-color: $sqx-brand;
    color: #fff;
    background: $sqx-brand;
    font-weight: 600;
  }

  &--add {
    border-style: dashed;
    color: $sqx-brand;
    border-color: $sqx-brand;
    background: $sqx-brand-light;
  }
}

.custom-disease-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 16rpx;
}

.custom-disease-row__input {
  flex: 1;
  min-width: 0;
}

.custom-disease-row__btn {
  flex-shrink: 0;
  padding: 12rpx 24rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand;
  color: #fff;
  font-size: 26rpx;
  font-weight: 600;
}

.custom-disease-row__cancel {
  flex-shrink: 0;
  padding: 12rpx 16rpx;
  color: $sqx-text-secondary;
  font-size: 26rpx;
  font-weight: 500;
}

.footer-bar {
  box-shadow: $sqx-shadow-footer;
}

.footer-bar .btn-primary {
  transition: opacity 0.2s;

  &:not(.disabled):active {
    opacity: 0.88;
  }
}

.footer-bar .btn-primary.disabled {
  opacity: 0.6;
  background: $sqx-brand;
}
</style>
