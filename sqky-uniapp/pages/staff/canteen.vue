<template>
  <view class="page">
    <sqx-nav-bar title="食堂排菜">
      <template #right>
        <view v-if="tab !== 'order'" class="nav-action-btn" @click="onNavAction">{{ navActionText }}</view>
      </template>
    </sqx-nav-bar>

    <view class="tabs">
      <text :class="['tab', tab === 'daily' && 'tab--on']" @click="switchTab('daily')">每日排菜</text>
      <text :class="['tab', tab === 'dish' && 'tab--on']" @click="switchTab('dish')">菜品库</text>
      <text :class="['tab', tab === 'order' && 'tab--on']" @click="switchTab('order')">订单核销</text>
    </view>

    <view class="scroll">
      <template v-if="tab === 'daily'">
        <view class="toolbar">
          <picker mode="date" :value="menuDate" @change="onMenuDateChange">
            <view class="toolbar__input">{{ menuDate || '选择日期' }}</view>
          </picker>
          <text class="mini-btn" @click="openDaily">排菜</text>
        </view>
        <view
          v-for="item in dailyList"
          :key="item.id"
          class="card card--manage"
          hover-class="card--active"
          @click="goDishDetail(item.dishId)"
        >
          <view class="card__body-row">
            <view v-if="dishCover(item)" class="card__thumb card__thumb--square" @click.stop>
              <sqx-image
                class="card__thumb-img"
                :src="dishCover(item)"
                :urls="[dishCover(item)]"
                mode="aspectFill"
              />
            </view>
            <view class="card__main">
              <text class="card__title">{{ item.dishName || item.name || ('菜品#' + item.dishId) }}</text>
              <text class="card__meta">{{ item.menuDate }} · {{ mealLabel(item.mealType) }}</text>
            </view>
          </view>
          <view class="card__footer" @click.stop>
            <view class="btn danger" @click="removeDaily(item)">删除</view>
          </view>
        </view>
        <view v-if="!loading && !dailyList.length" class="empty">
          <text>暂无排菜</text>
          <view class="empty__btn" @click="openDaily">去排菜</view>
        </view>
      </template>

      <template v-else-if="tab === 'dish'">
        <view
          v-for="item in dishList"
          :key="item.id"
          class="card card--manage"
          hover-class="card--active"
          @click="goDishDetail(item.id)"
        >
          <view class="card__body-row">
            <view v-if="dishCover(item)" class="card__thumb card__thumb--square" @click.stop>
              <sqx-image
                class="card__thumb-img"
                :src="dishCover(item)"
                :urls="[dishCover(item)]"
                mode="aspectFill"
              />
            </view>
            <view class="card__main">
              <view class="card__head">
                <text class="card__title">{{ item.name }}</text>
                <sqx-tag
                  :text="item.status === 0 ? '已下架' : '上架中'"
                  :type="item.status === 0 ? 'gray' : 'green'"
                  size="md"
                />
              </view>
              <text class="card__meta">{{ mealLabel(item.mealType) }} · ¥{{ item.price }}</text>
            </view>
          </view>
          <view class="card__footer" @click.stop>
            <view class="btn danger" @click="removeDish(item)">下架</view>
          </view>
        </view>
        <view v-if="!loading && !dishList.length" class="empty">
          <text>暂无菜品</text>
          <view class="empty__btn" @click="openDish">新增菜品</view>
        </view>
      </template>

      <template v-else>
        <view v-if="pendingOrders.length" class="batch-bar">
          <text class="batch-bar__text">待核销 {{ pendingOrders.length }} 单</text>
          <text class="batch-bar__btn" @click="batchVerify">一键核销全部</text>
        </view>
        <view class="toolbar">
          <input v-model="voucherInput" class="toolbar__input" placeholder="输入核销码快速核销" />
          <text class="mini-btn" @click="verifyByCode">核销</text>
        </view>
        <view
          v-for="item in orderList"
          :key="item.id || item.orderNo"
          class="card card--manage"
          hover-class="card--active"
          @click="openOrderDetail(item)"
        >
          <view class="card__body-row">
            <view
              v-if="orderDishCover(item)"
              class="card__thumb card__thumb--square"
              @click.stop="previewOrderDishes(item, orderDishCover(item))"
            >
              <sqx-image
                class="card__thumb-img"
                :src="orderDishCover(item)"
                mode="aspectFill"
                :preview="false"
              />
              <view v-if="orderDishImages(item).length > 1" class="card__thumb-badge">
                {{ orderDishImages(item).length }}
              </view>
            </view>
            <view v-else class="card__avatar">
              <sqx-image
                class="card__avatar-img"
                :src="item.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view class="card__main">
              <view class="card__head">
                <text class="card__title">{{ item.dishSummary || item.orderNo }}</text>
                <sqx-tag
                  :text="item.voucherStatus === 1 ? '已核销' : '待核销'"
                  :type="item.voucherStatus === 1 ? 'gray' : 'orange'"
                  size="md"
                />
              </view>
              <text class="card__meta">{{ item.userName || '用户' }} · {{ item.orderNo }}</text>
              <text class="card__meta">{{ item.mealDate || '' }} · {{ mealLabel(item.mealType) }}</text>
              <text v-if="item.voucherCode" class="card__meta">核销码 {{ item.voucherCode }}</text>
            </view>
          </view>
          <view
            v-if="item.voucherStatus !== 1"
            class="card__footer"
            @click.stop
          >
            <view class="btn ghost" @click="verify(item)">取餐核销</view>
          </view>
        </view>
        <view v-if="!loading && !orderList.length" class="empty">暂无订单</view>
      </template>

      <view v-if="loading" class="empty">加载中...</view>
      <view class="safe-bottom" />
    </view>

    <!-- 新增菜品 -->
    <sqx-sheet v-model:show="showDish" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">新增菜品</text>
        <view class="sheet__body sheet__body--form">
          <view class="field">
            <text class="field__label">菜品名称 <text class="req">*</text></text>
            <input
              v-model="dishForm.name"
              class="field__input"
              placeholder="请输入菜品名称"
              maxlength="40"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">分类 <text class="req">*</text></text>
            <view class="chips">
              <text
                v-for="c in DISH_CATEGORY_OPTIONS"
                :key="c.value"
                :class="['chip', dishForm.category === c.value && 'chip--on']"
                @click="dishForm.category = c.value"
              >{{ c.label }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">餐次 <text class="req">*</text></text>
            <view class="chips">
              <text
                v-for="m in MEAL_OPTIONS"
                :key="m.value"
                :class="['chip', dishForm.mealType === m.value && 'chip--on']"
                @click="dishForm.mealType = m.value"
              >{{ m.label }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">价格 <text class="req">*</text></text>
            <input
              v-model="dishForm.price"
              class="field__input"
              type="digit"
              placeholder="如：12.00"
              :adjust-position="true"
              hold-keyboard
            />
          </view>
          <view class="field">
            <text class="field__label">菜品图 <text class="field__hint">选填</text></text>
            <view class="cover-upload">
              <view v-if="dishForm.coverImage" class="cover-upload__item">
                <sqx-image
                  class="cover-upload__img"
                  :src="dishForm.coverImage"
                  :urls="[dishForm.coverImage]"
                  mode="aspectFill"
                />
                <view class="cover-upload__del" @click.stop="dishForm.coverImage = ''">
                  <u-icon name="close" size="20" color="#fff" />
                </view>
              </view>
              <view v-else class="cover-upload__add" @click="chooseDishCover">
                <u-icon name="camera" size="40" color="#999" />
                <text class="cover-upload__add-text">上传图片</text>
              </view>
            </view>
          </view>
        </view>
        <view class="sheet__footer">
          <view class="btn-primary" :class="{ disabled: submitting }" @click="submitDish">保存</view>
        </view>
      </view>
    </sqx-sheet>

    <!-- 排菜 -->
    <sqx-sheet v-model:show="showDaily" :round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">新增排菜</text>
        <view class="sheet__body">
          <view class="field">
            <text class="field__label">供应日期 <text class="req">*</text></text>
            <picker mode="date" :value="dailyForm.menuDate" @change="onDailyDateChange">
              <view class="field__picker">
                <text class="on">{{ dailyForm.menuDate || '选择日期' }}</text>
                <u-icon name="calendar" size="18" color="#999" />
              </view>
            </picker>
          </view>
          <view class="field">
            <text class="field__label">餐次 <text class="req">*</text></text>
            <view class="chips">
              <text
                v-for="m in MEAL_OPTIONS"
                :key="m.value"
                :class="['chip', dailyForm.mealType === m.value && 'chip--on']"
                @click="onDailyMealChange(m.value)"
              >{{ m.label }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">选择菜品 <text class="req">*</text></text>
            <view class="field__picker" @click="openDishPicker">
              <text :class="selectedDishSummary ? 'on' : 'ph'">
                {{ selectedDishSummary || '点击从菜品库多选' }}
              </text>
              <u-icon name="arrow-right" size="16" color="#999" />
            </view>
          </view>
        </view>
        <view class="sheet__footer">
          <view class="btn-primary" :class="{ disabled: submitting }" @click="submitDaily">保存</view>
        </view>
      </view>
    </sqx-sheet>

    <!-- 菜品选择器（多选） -->
    <u-popup v-model:show="showDishPicker" mode="bottom" round="20" :closeable="true">
      <view class="sheet">
        <text class="sheet__title">选择菜品</text>
        <scroll-view scroll-y class="sheet__body sheet__body--list">
          <view
            v-for="d in pickerDishes"
            :key="d.id"
            :class="[
              'dish-pick',
              isPickerSelected(d.id) && 'dish-pick--on',
              isDishScheduled(d.id) && 'dish-pick--disabled',
            ]"
            @click="togglePickDish(d)"
          >
            <view
              :class="[
                'dish-pick__check',
                isPickerSelected(d.id) && 'dish-pick__check--on',
                isDishScheduled(d.id) && 'dish-pick__check--disabled',
              ]"
            >
              <u-icon
                v-if="isPickerSelected(d.id) || isDishScheduled(d.id)"
                name="checkmark"
                size="14"
                color="#fff"
              />
            </view>
            <view v-if="dishCover(d)" class="dish-pick__thumb">
              <sqx-image
                class="dish-pick__thumb-img"
                :src="dishCover(d)"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view class="dish-pick__main">
              <text class="dish-pick__name">{{ d.name }}</text>
              <text class="dish-pick__meta">
                {{ mealLabel(d.mealType) }} · ¥{{ d.price }}
                <text v-if="isDishScheduled(d.id)" class="dish-pick__tag">已排</text>
              </text>
            </view>
          </view>
          <view v-if="!pickerDishes.length" class="empty">暂无菜品，请先在菜品库添加</view>
        </scroll-view>
        <view class="sheet__footer">
          <view
            class="btn-primary"
            :class="{ disabled: !pickerSelectedIds.length }"
            @click="confirmPickDishes"
          >
            确定（已选 {{ pickerSelectedIds.length }}）
          </view>
        </view>
      </view>
    </u-popup>

    <!-- 订单详情 -->
    <u-popup v-model:show="showOrder" mode="bottom" round="20" :closeable="true">
      <view class="sheet" v-if="orderDetail">
        <text class="sheet__title">订单详情</text>
        <scroll-view scroll-y class="sheet__body">
          <view class="field" style="display:flex;align-items:center;gap:16rpx">
            <view class="card__avatar">
              <sqx-image
                class="card__avatar-img"
                :src="orderDetail.userAvatar || defaultAvatar"
                mode="aspectFill"
                :preview="false"
              />
            </view>
            <view>
              <text class="field__label">下单用户</text>
              <text class="card__meta">{{ orderDetail.userName || '用户' }}</text>
            </view>
          </view>
          <view class="field">
            <text class="field__label">订单号</text>
            <text class="card__meta">{{ orderDetail.orderNo }}</text>
          </view>
          <view class="field">
            <text class="field__label">菜品</text>
            <view v-if="orderDetailItems.length" class="order-dishes">
              <view
                v-for="(dish, idx) in orderDetailItems"
                :key="idx"
                class="order-dish"
              >
                <view
                  v-if="dish.productImage"
                  class="order-dish__thumb"
                  @click.stop="previewOrderDishes(orderDetail, dish.productImage)"
                >
                  <sqx-image
                    class="order-dish__thumb-img"
                    :src="dish.productImage"
                    mode="aspectFill"
                    :preview="false"
                  />
                </view>
                <view v-else class="order-dish__thumb order-dish__thumb--empty">
                  <u-icon name="photo" size="28" color="#bbb" />
                </view>
                <view class="order-dish__main">
                  <text class="order-dish__name">{{ dish.productName || '菜品' }}</text>
                  <text class="order-dish__meta">
                    x{{ dish.quantity || 1 }}
                    <text v-if="dish.price != null"> · ¥{{ dish.price }}</text>
                  </text>
                </view>
              </view>
            </view>
            <text v-else class="card__desc">{{ orderDetail.dishSummary || '-' }}</text>
          </view>
          <view class="field">
            <text class="field__label">用餐</text>
            <text class="card__meta">{{ orderDetail.mealDate }} · {{ mealLabel(orderDetail.mealType) }}</text>
          </view>
          <view class="field">
            <text class="field__label">核销码</text>
            <text class="card__meta">{{ orderDetail.voucherCode || '暂无' }}</text>
          </view>
          <view class="field">
            <text class="field__label">状态</text>
            <text class="card__meta">{{ orderDetail.voucherStatus === 1 ? '已核销' : '待核销' }}</text>
          </view>
          <view class="field">
            <text class="field__label">实付</text>
            <text class="card__meta">¥{{ orderDetail.payAmount ?? '-' }}</text>
          </view>
        </scroll-view>
        <view class="sheet__footer" v-if="orderDetail.voucherStatus !== 1">
          <view class="btn-primary" @click="verify(orderDetail)">取餐核销</view>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  apiStaffDishPage,
  apiStaffDishSave,
  apiStaffDishDelete,
  apiStaffDailyPage,
  apiStaffDailySave,
  apiStaffDailyDelete,
  apiStaffCanteenOrderPage,
  apiStaffCanteenVerify,
  apiDictItems,
  DICT_TYPE,
} from '@/api/index.js'
import { showToast, chooseAndUploadImages } from '@/utils/index.js'
import {
  confirmAction,
  confirmAboveSheets,
  confirmDelete,
  extractPageList,
  firstMediaUrl,
  formatDateOnly,
  MEAL_OPTIONS as MEAL_FALLBACK,
  DISH_CATEGORY_OPTIONS as DISH_FALLBACK,
  mealLabel as resolveMealLabel,
} from '@/utils/staff.js'
import { normalizeDictItems } from '@/utils/communityLife.js'
import { previewAboveSheets } from '@/utils/previewImage.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import { PAGE_LIMIT, withListLoading } from '@/composables/usePagedList.js'

const defaultAvatar = useDefaultAvatar()
const MEAL_OPTIONS = ref([...MEAL_FALLBACK])
const DISH_CATEGORY_OPTIONS = ref([...DISH_FALLBACK])
const tab = ref('daily')
const loading = ref(false)
const submitting = ref(false)
const page = ref(1)
const noMore = ref(false)
const dishList = ref([])
const dailyList = ref([])
const orderList = ref([])
const menuDate = ref('')
const voucherInput = ref('')
const verifying = ref(false)
const showDish = ref(false)
const showDaily = ref(false)
const showDishPicker = ref(false)
const showOrder = ref(false)
const pickerDishes = ref([])
/** 选择器中当前勾选的菜品 id */
const pickerSelectedIds = ref([])
/** 同日同餐次已排菜品 id，用于防重复 */
const scheduledDishIds = ref([])
const orderDetail = ref(null)
/** 详情弹层因预览临时关闭后，需在 onShow 里恢复 */
const reopenOrderAfterPreview = ref(null)
const dishForm = reactive({ name: '', category: 'hot', mealType: 'lunch', price: '', coverImage: '' })
const dailyForm = reactive({ menuDate: '', mealType: 'lunch', dishes: [] })

const navActionText = computed(() => (tab.value === 'dish' ? '加菜品' : '排菜'))
const pendingOrders = computed(() => orderList.value.filter((i) => i.voucherStatus !== 1))
const orderDetailItems = computed(() => {
  const items = orderDetail.value?.items
  return Array.isArray(items) ? items : []
})
const selectedDishSummary = computed(() => {
  const list = dailyForm.dishes || []
  if (!list.length) return ''
  if (list.length === 1) return list[0].name
  const names = list.map((d) => d.name).filter(Boolean)
  if (names.length <= 2) return names.join('、')
  return `已选 ${list.length} 道：${names.slice(0, 2).join('、')}…`
})

function mealLabel(v) {
  return resolveMealLabel(v, MEAL_OPTIONS.value)
}

function dishCover(item) {
  return firstMediaUrl(item)
}

function orderDishImages(item) {
  const items = Array.isArray(item?.items) ? item.items : []
  return items.map((d) => d?.productImage).filter(Boolean)
}

function orderDishCover(item) {
  return orderDishImages(item)[0] || ''
}

async function previewOrderDishes(item, current) {
  const imgs = orderDishImages(item)
  if (!imgs.length) return
  reopenOrderAfterPreview.value = previewAboveSheets(showOrder, imgs, current || imgs[0])
}

async function loadDictOptions() {
  try {
    const [mealRes, dishRes] = await Promise.all([
      apiDictItems(DICT_TYPE.MEAL),
      apiDictItems(DICT_TYPE.DISH),
    ])
    if (mealRes?.code === 0 && mealRes.data?.length) {
      MEAL_OPTIONS.value = normalizeDictItems(mealRes.data)
    }
    if (dishRes?.code === 0 && dishRes.data?.length) {
      DISH_CATEGORY_OPTIONS.value = normalizeDictItems(dishRes.data)
    }
  } catch (e) {}
}

function onNavAction() {
  if (tab.value === 'dish') openDish()
  else openDaily()
}

async function load(reset = false) {
  if (loading.value) return
  if (reset) {
    page.value = 1
    noMore.value = false
    if (tab.value === 'daily') dailyList.value = []
    if (tab.value === 'dish') dishList.value = []
    if (tab.value === 'order') orderList.value = []
  }
  if (noMore.value) return
  loading.value = true
  try {
    await withListLoading(async () => {
      let res
      if (tab.value === 'daily') {
        res = await apiStaffDailyPage({
          page: page.value,
          limit: PAGE_LIMIT,
          menuDate: menuDate.value || undefined,
        })
      } else if (tab.value === 'dish') {
        res = await apiStaffDishPage({ page: page.value, limit: PAGE_LIMIT })
      } else {
        res = await apiStaffCanteenOrderPage({
          page: page.value,
          limit: PAGE_LIMIT,
          fulfillType: 'pickup',
        })
      }
      if (res?.code !== 0) {
        showToast(res?.msg || '加载失败')
        return
      }
      const rows = extractPageList(res)
      if (tab.value === 'daily') dailyList.value = reset ? rows : dailyList.value.concat(rows)
      if (tab.value === 'dish') dishList.value = reset ? rows : dishList.value.concat(rows)
      if (tab.value === 'order') orderList.value = reset ? rows : orderList.value.concat(rows)
      if (rows.length < PAGE_LIMIT) noMore.value = true
      else page.value += 1
    })
  } finally {
    loading.value = false
  }
}

function switchTab(v) {
  tab.value = v
  load(true)
}
function onMore() {
  load(false)
}

function onMenuDateChange(e) {
  menuDate.value = e.detail.value
  load(true)
}

function goDishDetail(id) {
  if (!id) return
  uni.navigateTo({ url: `/pages/canteen/dish?id=${id}&from=staff` })
}

function openOrderDetail(item) {
  orderDetail.value = item
  showOrder.value = true
}

function openDish() {
  Object.assign(dishForm, { name: '', category: 'hot', mealType: 'lunch', price: '', coverImage: '' })
  showDish.value = true
}

async function chooseDishCover() {
  try {
    const urls = await chooseAndUploadImages(1)
    if (urls?.[0]) dishForm.coverImage = urls[0]
  } catch (e) {}
}

function openDaily() {
  Object.assign(dailyForm, {
    menuDate: menuDate.value || formatDateOnly(),
    mealType: 'lunch',
    dishes: [],
  })
  scheduledDishIds.value = []
  showDaily.value = true
}

function onDailyDateChange(e) {
  dailyForm.menuDate = e.detail.value
  pruneSelectedAgainstSchedule()
}

function onDailyMealChange(mealType) {
  dailyForm.mealType = mealType
  pruneSelectedAgainstSchedule()
}

function dishIdKey(id) {
  return id == null ? '' : String(id)
}

function isDishScheduled(id) {
  const key = dishIdKey(id)
  return scheduledDishIds.value.some((x) => dishIdKey(x) === key)
}

function isPickerSelected(id) {
  const key = dishIdKey(id)
  return pickerSelectedIds.value.some((x) => dishIdKey(x) === key)
}

/** 拉取同日同餐次已排菜品，用于去重 */
async function refreshScheduledDishIds() {
  if (!dailyForm.menuDate || !dailyForm.mealType) {
    scheduledDishIds.value = []
    return
  }
  try {
    const res = await apiStaffDailyPage({
      page: 1,
      limit: 200,
      menuDate: dailyForm.menuDate,
      mealType: dailyForm.mealType,
    })
    const rows = extractPageList(res)
    scheduledDishIds.value = rows.map((r) => r.dishId).filter((id) => id != null)
  } catch (e) {
    scheduledDishIds.value = []
  }
}

/** 日期/餐次变更后，去掉已与排菜表重复的已选菜 */
async function pruneSelectedAgainstSchedule() {
  await refreshScheduledDishIds()
  const before = dailyForm.dishes.length
  dailyForm.dishes = dailyForm.dishes.filter((d) => !isDishScheduled(d.id))
  if (before > dailyForm.dishes.length) {
    showToast('已移除与当前餐次重复的菜品')
  }
}

async function openDishPicker() {
  if (!dailyForm.menuDate) return showToast('请先选择供应日期')
  if (!dailyForm.mealType) return showToast('请先选择餐次')
  const [dishRes] = await Promise.all([
    apiStaffDishPage({ pageNum: 1, pageSize: 100, status: 1 }),
    refreshScheduledDishIds(),
  ])
  pickerDishes.value = extractPageList(dishRes)
  pickerSelectedIds.value = (dailyForm.dishes || [])
    .map((d) => d.id)
    .filter((id) => id != null && !isDishScheduled(id))
  showDishPicker.value = true
}

function togglePickDish(d) {
  if (!d?.id) return
  if (isDishScheduled(d.id)) {
    showToast('该菜品在当前日期餐次已排过')
    return
  }
  const key = dishIdKey(d.id)
  const idx = pickerSelectedIds.value.findIndex((x) => dishIdKey(x) === key)
  if (idx >= 0) {
    pickerSelectedIds.value.splice(idx, 1)
    return
  }
  pickerSelectedIds.value.push(d.id)
}

function confirmPickDishes() {
  const idSet = new Set(pickerSelectedIds.value.map(dishIdKey))
  const selected = pickerDishes.value.filter((d) => idSet.has(dishIdKey(d.id)))
  // 去重：选择器内同一 id 只保留一次
  const seen = new Set()
  const unique = []
  for (const d of selected) {
    const key = dishIdKey(d.id)
    if (seen.has(key) || isDishScheduled(d.id)) continue
    seen.add(key)
    unique.push({ id: d.id, name: d.name })
  }
  if (!unique.length) {
    showToast('请至少选择一道菜品')
    return
  }
  dailyForm.dishes = unique
  showDishPicker.value = false
}

async function submitDish() {
  if (submitting.value) return
  if (!dishForm.name.trim()) return showToast('请填写菜品名称')
  if (!dishForm.category) return showToast('请选择分类')
  if (!dishForm.mealType) return showToast('请选择餐次')
  if (dishForm.price === '' || Number.isNaN(Number(dishForm.price))) return showToast('请填写价格')
  submitting.value = true
  try {
    const res = await apiStaffDishSave({
      name: dishForm.name.trim(),
      category: dishForm.category,
      mealType: dishForm.mealType,
      price: Number(dishForm.price),
      coverImage: dishForm.coverImage || undefined,
      // 与封面同步写入轮播，详情页只读 images 时也能展示
      images: dishForm.coverImage ? JSON.stringify([dishForm.coverImage]) : undefined,
      status: 1,
    })
    if (res?.code !== 0) {
      showToast(res?.msg || '保存失败')
      return
    }
    showToast('已保存')
    showDish.value = false
    tab.value = 'dish'
    load(true)
  } finally {
    submitting.value = false
  }
}

async function submitDaily() {
  if (submitting.value) return
  if (!dailyForm.menuDate) return showToast('请选择日期')
  const dishes = dailyForm.dishes || []
  if (!dishes.length) return showToast('请选择菜品')
  // 提交前再校验一次，避免弹层期间他人已排或切换餐次后残留
  await refreshScheduledDishIds()
  const uniqueMap = new Map()
  let hasDuplicate = false
  for (const d of dishes) {
    const key = dishIdKey(d.id)
    if (!key) continue
    if (isDishScheduled(d.id) || uniqueMap.has(key)) {
      hasDuplicate = true
      continue
    }
    uniqueMap.set(key, d)
  }
  const toSave = [...uniqueMap.values()]
  dailyForm.dishes = toSave
  if (!toSave.length) {
    return showToast(hasDuplicate ? '所选菜品均已排过，请重新选择' : '请选择菜品')
  }
  submitting.value = true
  try {
    let success = 0
    let lastMsg = ''
    for (const d of toSave) {
      const res = await apiStaffDailySave({
        menuDate: dailyForm.menuDate,
        mealType: dailyForm.mealType || 'lunch',
        dishId: Number(d.id),
      })
      if (res?.code === 0) {
        success += 1
        continue
      }
      lastMsg = res?.msg || '排菜失败'
      // 后端重复校验：跳过并继续其余菜品
      if (String(lastMsg).includes('已存在')) continue
    }
    if (!success) {
      showToast(lastMsg || '排菜失败')
      return
    }
    showToast(toSave.length === 1 ? '已排菜' : `已排菜 ${success}/${toSave.length}`)
    showDaily.value = false
    tab.value = 'daily'
    menuDate.value = dailyForm.menuDate
    load(true)
  } finally {
    submitting.value = false
  }
}

async function removeDish(item) {
  const ok = await confirmDelete(item.name || '该菜品')
  if (!ok) return
  const res = await apiStaffDishDelete({ id: item.id })
  showToast(res?.code === 0 ? '已下架' : (res?.msg || '失败'))
  if (res?.code === 0) load(true)
}

async function removeDaily(item) {
  const name = item.dishName || item.name || '该排菜'
  const ok = await confirmDelete(name)
  if (!ok) return
  const res = await apiStaffDailyDelete({ id: item.id })
  showToast(res?.code === 0 ? '已删除' : (res?.msg || '失败'))
  if (res?.code === 0) load(true)
}

async function verify(item) {
  if (verifying.value) return
  // 订单详情 popup 层级高于 native modal，须先关再确认
  const ok = await confirmAboveSheets(showOrder, {
    title: '取餐核销',
    content: `确认核销订单 ${item.orderNo}？`,
    confirmText: '核销',
  })
  if (!ok) return
  verifying.value = true
  try {
    const res = await apiStaffCanteenVerify({
      orderNo: item.orderNo,
      voucherCode: item.voucherCode,
    })
    if (res?.code === 0) {
      showToast('核销成功')
      await load(true)
      return
    }
    // 重复点击时后端可能返回已核销：按成功处理，避免「成功后又失败」
    if (String(res?.msg || '').includes('已核销')) {
      showToast('核销成功')
      await load(true)
      return
    }
    showToast(res?.msg || '核销失败')
  } finally {
    verifying.value = false
  }
}

async function verifyByCodeValue(code) {
  if (verifying.value) return
  verifying.value = true
  try {
    const res = await apiStaffCanteenVerify({ voucherCode: code })
    if (res?.code === 0 || String(res?.msg || '').includes('已核销')) {
      showToast('核销成功')
      voucherInput.value = ''
      if (tab.value === 'order') await load(true)
      return
    }
    showToast(res?.msg || '核销失败')
  } finally {
    verifying.value = false
  }
}

async function verifyByCode() {
  const code = voucherInput.value.trim()
  if (!code) return showToast('请输入核销码')
  await verifyByCodeValue(code)
}

async function batchVerify() {
  if (verifying.value) return
  const rows = pendingOrders.value
  if (!rows.length) return showToast('没有待核销订单')
  const ok = await confirmAction({
    title: '一键核销',
    content: `将核销当前列表中 ${rows.length} 笔待核销订单，是否继续？`,
    confirmText: '全部核销',
  })
  if (!ok) return
  verifying.value = true
  let success = 0
  try {
    for (const item of rows) {
      const res = await apiStaffCanteenVerify({
        orderNo: item.orderNo,
        voucherCode: item.voucherCode,
      })
      if (res?.code === 0 || String(res?.msg || '').includes('已核销')) success += 1
    }
    showToast(`已核销 ${success}/${rows.length}`)
    await load(true)
  } finally {
    verifying.value = false
  }
}

onMounted(() => {
  menuDate.value = formatDateOnly()
  loadDictOptions()
  load(true)
})

onShow(() => {
  const reopen = reopenOrderAfterPreview.value
  if (typeof reopen !== 'function') return
  reopenOrderAfterPreview.value = null
  reopen()
})

onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';
@import '@/styles/staff-pages.scss';

.order-dishes {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-top: 8rpx;
}

.order-dish {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 12rpx;
  border-radius: 14rpx;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

.order-dish__thumb {
  width: 96rpx;
  height: 96rpx;
  border-radius: 12rpx;
  overflow: hidden;
  flex-shrink: 0;
  background: #fff;
}

.order-dish__thumb--empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #eef1f4;
}

.order-dish__thumb-img {
  width: 100%;
  height: 100%;
  display: block;
  pointer-events: none;
}

.order-dish__main {
  flex: 1;
  min-width: 0;
}

.order-dish__name {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: $sqx-text-primary;
  line-height: 1.35;
}

.order-dish__meta {
  display: block;
  margin-top: 6rpx;
  font-size: 24rpx;
  color: $sqx-text-secondary;
}

.card__thumb-badge {
  position: absolute;
  right: 8rpx;
  bottom: 8rpx;
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 8rpx;
  border-radius: $sqx-radius-round;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 20rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}
</style>
