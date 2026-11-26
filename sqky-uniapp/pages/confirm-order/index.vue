<template>
  <view class="page-container has-fixed-footer">
  <sqx-nav-bar title="确认订单" />

    <view v-if="orderItems.length || isRepay" class="form-body">
    <!-- block: fulfill · canteen pickup only（暂不支持配送到家） -->
    <sqx-card
      v-if="isCanteen && !isRepay"
      padding="md"
      :radius="20"
      class="section-card block-fulfill"
    >
      <view class="block-title">取餐方式</view>
      <view class="fulfill-tip">
        <text class="fulfill-tip__title">到店核销取餐</text>
        <text class="fulfill-tip__desc">支付后凭核销码到食堂找员工核销取菜</text>
      </view>
    </sqx-card>

    <!-- block: address · address-card -->
    <sqx-card
      v-if="needAddress"
      padding="md"
      :radius="20"
      class="section-card block-address"
      @click="selectAddress"
    >
      <view v-if="address" class="addr-row">
        <view class="addr-icon">
          <u-icon name="map-fill" color="var(--sqx-brand)" size="22" />
        </view>
        <view class="addr-info">
          <view class="addr-name-phone">
            <text class="addr-name">{{ address.name }}</text>
            <text class="addr-phone">{{ address.phone }}</text>
          </view>
          <view class="addr-detail">{{ address.fullAddress }}</view>
        </view>
        <u-icon name="arrow-right" color="var(--sqx-text-placeholder, #bbb)" size="36" />
      </view>
      <view v-else class="addr-empty">
        <view class="addr-icon">
          <u-icon name="map-fill" color="var(--sqx-brand)" size="22" />
        </view>
        <text class="addr-empty-text">添加收货地址</text>
        <u-icon name="arrow-right" color="var(--sqx-text-placeholder, #bbb)" size="36" />
      </view>
    </sqx-card>

    <!-- block: items · order-item-list -->
    <sqx-card
      v-if="orderItems.length"
      padding="md"
      :radius="20"
      class="section-card block-items"
    >
      <view class="block-title">{{ orderTitle }}</view>
      <view
        v-for="(item, idx) in orderItems"
        :key="`${item.id}-${item.mealType || ''}-${idx}`"
        class="order-item"
      >
        <view class="item-img">
          <sqx-image :src="item.image || DEFAULT_PLACEHOLDER" mode="aspectFill" />
        </view>
        <view class="item-info">
          <view class="item-name">{{ item.name }}</view>
          <view v-if="item.sku" class="item-sku">{{ item.sku }}</view>
          <view class="item-pq">
            <text class="item-price">¥{{ formatPrice(item.price) }}</text>
            <text class="item-qty">x{{ item.quantity }}</text>
          </view>
        </view>
      </view>
    </sqx-card>

    <!-- block: remark · textarea -->
    <sqx-card
      v-if="!isRepay"
      padding="md"
      :radius="20"
      class="section-card block-remark"
    >
      <view class="block-title">买家备注</view>
      <u-textarea
        v-model="remark"
        placeholder="选填，给商家留言..."
        :maxlength="200"
        border="none"
        class="remark-textarea"
      />
    </sqx-card>

    <!-- block: price-detail · price-breakdown -->
    <sqx-card
      v-if="orderItems.length || isRepay"
      padding="md"
      :radius="20"
      class="section-card block-price-detail"
    >
      <view class="price-row">
        <text class="price-label">商品合计</text>
        <text class="price-val">¥{{ goodsTotal }}</text>
      </view>
      <view v-if="!isCanteen" class="price-row">
        <text class="price-label">运费</text>
        <text class="price-val">¥{{ shipping }}</text>
      </view>
      <view class="price-row price-row--total">
        <text class="price-label price-label--bold">实付</text>
        <text class="total-price">¥{{ payTotal }}</text>
      </view>
    </sqx-card>

    <view class="footer-placeholder" />
    </view>

    <view v-else-if="!isRepay" class="block-items-empty">
      <sqx-empty
        icon="📦"
        text="暂无商品，请返回重新选择"
        btn-text="返回"
        @action="goBack"
      />
    </view>

    <!-- block: submit · pay-bar -->
    <view class="block-submit pay-bar">
      <view class="pay-bar__total">
        <text class="pay-bar__label">实付</text>
        <text class="pay-bar__amount">¥{{ payTotal }}</text>
      </view>
      <view
        :class="['pay-bar__btn', submitting ? 'pay-bar__btn--disabled' : '']"
        @click="submitOrder"
      >
        {{ submitBtnText }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { DEFAULT_PLACEHOLDER } from '@/common/assets'
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import {
  apiAddressDefault,
  apiCreateOrder,
  apiOrderDetail,
  apiProductDetail,
  apiGroupBuyDetail,
  apiServiceItems,
  apiCartList,
} from '@/api/index.js'
import { formatPrice, showToast, checkRealname } from '@/utils/index.js'
import {
  formatAddressVo,
  consumeOrderAddressPick,
  consumeAddressDefaultRevision,
} from '@/utils/user.js'
import { showApiError } from '@/common/mock.js'
import { chooseAndPay, listOrderPayMethods, invokePayByMethod } from '@/utils/pay.js'
import { useStore } from '@/store/index.js'
import { clearCanteenCart, removeCheckoutItemsFromCart, MEAL_TYPE_LABEL } from '@/utils/canteenCart.js'

const store = useStore()
const address = ref(null)
const orderItems = ref([])
const remark = ref('')
const submitting = ref(false)
const orderType = ref('product')
const isRepay = ref(false)
const pendingPay = ref(false)
const preOrderId = ref('')
const canteenBatches = ref([])
/** 待付款重试时以后端实付为准 */
const repayPayAmount = ref(null)
const repayGoodsAmount = ref(null)
const repayShippingAmount = ref(null)
let params = {}
/** 用户已手动选过地址后，不再被「设默认」覆盖 */
let addressTouched = false
let lastDefaultRev = 0

const isCanteen = computed(() => orderType.value === 'canteen')

const needAddress = computed(() => {
  if (isRepay.value) return false
  if (isCanteen.value) return false
  return ['product', 'mall', 'groupbuy', 'cart', 'seckill'].includes(orderType.value)
})

const orderTitle = computed(() => {
  if (orderType.value === 'canteen') {
    const n = canteenBatches.value.length
    return n > 1 ? `餐品清单（${n}个餐次）` : '餐品清单'
  }
  const map = {
    service: '服务预约',
    groupbuy: '拼团商品',
    product: '商品清单',
    mall: '商品清单',
  }
  return map[orderType.value] || '商品清单'
})

const submitBtnText = computed(() => {
  if (submitting.value) return '提交中...'
  if (isRepay.value || pendingPay.value) return '立即支付'
  if (orderType.value === 'canteen' && canteenBatches.value.length > 1) {
    return `提交并支付（${canteenBatches.value.length}笔）`
  }
  return '提交订单'
})

/** 支付前二次确认（防误触扣款） */
const confirmPayBeforeWx = (amount) => new Promise((resolve) => {
  uni.showModal({
    title: '确认支付',
    content: `应付 ¥${amount}，是否确认支付？`,
    confirmText: '确认支付',
    cancelText: '取消',
    success: (res) => resolve(!!res.confirm),
  })
})

const goBack = () => {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/index/index' }) })
}

onLoad(async (options) => {
  params = { ...options }
  orderType.value = options.orderType || options.type || 'product'
  isRepay.value = orderType.value === 'repay'
  pendingPay.value = options.pendingPay === '1'
  preOrderId.value = options.orderId || options.bookingId || ''

  if (isRepay.value && preOrderId.value) {
    await loadRepayOrder(preOrderId.value)
    return
  }

  if (needAddress.value) {
    try {
      const addrRes = await apiAddressDefault()
      if (addrRes.code === 0 && addrRes.data) address.value = formatAddressVo(addrRes.data)
    } catch (e) {
      showApiError('地址加载失败')
    }
  }

  await loadOrderItems(options)
})

onShow(async () => {
  if (!needAddress.value || isRepay.value) return

  const picked = consumeOrderAddressPick()
  if (picked) {
    address.value = picked
    addressTouched = true
    return
  }

  if (addressTouched) return

  const { changed, rev } = consumeAddressDefaultRevision(lastDefaultRev)
  if (!changed) return
  lastDefaultRev = rev
  try {
    const addrRes = await apiAddressDefault()
    if (addrRes.code === 0 && addrRes.data) {
      address.value = formatAddressVo(addrRes.data)
    }
  } catch (e) {}
})

/** 待付款重试：拉取订单详情填充商品与金额，可再次支付 */
async function loadRepayOrder(orderId) {
  try {
    const res = await apiOrderDetail(orderId)
    if (res.code !== 0 || !res.data) {
      showApiError(res.msg || '订单加载失败')
      return
    }
    const d = res.data
    if (Number(d.status) !== 1) {
      showToast('订单已非待付款，请返回订单列表')
      setTimeout(() => {
        uni.redirectTo({ url: '/pages/order/index' })
      }, 1200)
      return
    }
    if (d.orderType) {
      orderType.value = d.orderType
    }
    repayPayAmount.value = d.payAmount != null ? Number(d.payAmount) : null
    repayGoodsAmount.value = d.goodsAmount != null ? Number(d.goodsAmount) : null
    repayShippingAmount.value = d.shippingAmount != null ? Number(d.shippingAmount) : null
    orderItems.value = (d.items || []).map((i) => ({
      id: i.productId,
      productId: i.productId,
      name: i.productName,
      image: i.productImage,
      price: Number(i.price) || 0,
      sku: i.specLabel || '',
      quantity: Number(i.quantity) || 1,
    }))
    if (d.remark) remark.value = d.remark
  } catch (e) {
    showApiError('订单信息加载失败')
  }
}

async function loadOrderItems(options) {
  const type = orderType.value
  try {
    if (type === 'cart' && options.cartIds) {
      const cartIds = String(options.cartIds).split(',').map(Number)
      const res = await apiCartList()
      if (res.code === 0) {
        orderItems.value = (res.data || [])
          .filter(i => cartIds.includes(i.id))
          .map(i => ({
            id: i.productId,
            productId: i.productId,
            skuId: i.skuId,
            name: i.name,
            image: i.image,
            price: i.price,
            sku: i.sku,
            quantity: i.quantity,
          }))
      } else {
        showApiError(res.msg || '购物车加载失')
      }
    } else if ((type === 'product' || type === 'mall') && options.productId) {
      const res = await apiProductDetail(options.productId)
      if (res.code === 0) {
        const data = res.data || {}
        const images = data.images?.length ? data.images : (data.coverImage ? [data.coverImage] : [])
        orderItems.value = [{
          id: options.productId,
          productId: Number(options.productId),
          name: data.name,
          image: images[0],
          price: data.price,
          sku: options.skuId ? data.skus?.find(s => String(s.id) === String(options.skuId))?.specLabel : '',
          quantity: Number(options.qty) || 1,
          skuId: options.skuId ? Number(options.skuId) : undefined,
        }]
      } else {
        showApiError(res.msg || '商品加载失败')
      }
    } else if (type === 'groupbuy' && options.groupId) {
      const res = await apiGroupBuyDetail(options.groupId)
      if (res.code === 0) {
        const d = res.data
        orderItems.value = [{
          id: d.productId || d.id,
          groupId: d.id,
          name: d.name,
          image: d.image,
          price: d.groupPrice,
          quantity: Number(options.qty) || 1,
        }]
      } else {
        showApiError(res.msg || '拼团信息加载失败')
      }
    } else if (type === 'seckill' && options.groupId) {
      const res = await apiGroupBuyDetail(options.groupId)
      if (res.code === 0) {
        const d = res.data
        if (d.type && d.type !== 'seckill') {
          showApiError('该活动不是秒杀活动')
          return
        }
        orderItems.value = [{
          id: d.productId || d.id,
          groupId: d.id,
          name: (d.name || d.productName || '秒杀商品') + '（秒杀',
          image: d.image,
          price: d.seckillPrice,
          quantity: Number(options.qty) || 1,
        }]
        params.groupId = d.id
      } else {
        showApiError(res.msg || '秒杀活动加载失败')
      }
    } else if (type === 'seckill' && options.productId) {
      // 兼容旧入口：groupId 时仍尝试商品详情（后端会因缺活动ID拒绝'
      const res = await apiProductDetail(options.productId)
      if (res.code === 0) {
        const price = Number(options.price) || res.data.seckillPrice || res.data.price
        orderItems.value = [{
          id: options.productId,
          name: res.data.name + '（秒杀',
          image: res.data.images?.[0],
          price,
          quantity: Number(options.qty) || 1,
        }]
      } else {
        showApiError(res.msg || '秒杀商品加载失败')
      }
    } else if (type === 'canteen') {
      const checkout = uni.getStorageSync('canteenCheckout') || {}
      const batches =
        Array.isArray(checkout.batches) && checkout.batches.length
          ? checkout.batches
          : checkout.items?.length
            ? [{ mealType: checkout.mealType || 'lunch', items: checkout.items }]
            : []
      canteenBatches.value = batches
      orderItems.value = batches.flatMap((b) =>
        (b.items || []).map((i) => ({
          id: i.id,
          name: i.name,
          image: i.image,
          price: i.price,
          quantity: i.qty || i.quantity || 1,
          sku: MEAL_TYPE_LABEL[b.mealType] || b.mealType,
          mealType: b.mealType,
        })),
      )
      params.mealDate = checkout.mealDate || options.mealDate
      params.mealType = batches[0]?.mealType || checkout.mealType || options.mealType
    } else if (type === 'service') {
      const checkout = uni.getStorageSync('serviceCheckout') || {}
      const serviceId = options.serviceId || checkout.serviceId
      params.serviceId = serviceId
      params.slotId = options.slotId || checkout.slotId
      params.bookDate = options.bookDate || checkout.bookDate
      if (checkout.remark) remark.value = checkout.remark

      if (checkout.serviceName) {
        orderItems.value = [{
          id: checkout.serviceId,
          name: checkout.serviceName,
          image: checkout.serviceIcon,
          price: checkout.servicePrice,
          quantity: 1,
          sku: [checkout.bookDate, checkout.slotLabel].filter(Boolean).join(' '),
        }]
      } else if (serviceId) {
        const res = await apiServiceItems(store.userInfo?.communityId)
        if (res.code === 0) {
          const svc = (res.data || []).find(s => String(s.id) === String(serviceId))
          if (svc) {
            orderItems.value = [{
              id: svc.id,
              name: svc.name,
              image: svc.icon,
              price: svc.price,
              quantity: 1,
            }]
          }
        }
      }
    }
  } catch (e) {
    showApiError('订单信息加载失败')
  }
}

const goodsTotal = computed(() => {
  if (isRepay.value && repayGoodsAmount.value != null) {
    return Number(repayGoodsAmount.value).toFixed(2)
  }
  return orderItems.value.reduce((a, b) => a + b.price * b.quantity, 0).toFixed(2)
})
const shipping = computed(() => {
  if (isRepay.value && repayShippingAmount.value != null) {
    return Number(repayShippingAmount.value).toFixed(2)
  }
  if (orderType.value === 'service') return '0.00'
  if (orderType.value === 'canteen') return '0.00'
  return Number(goodsTotal.value) > 99 ? '0.00' : '8.00'
})

/**
 * 按端选择支付方式后拉起：
 * 微信内置浏览器→公众号微信+零钱；普通 H5→支付宝+零钱；APP→微信+支付宝+零钱；小程序→微信+零钱。
 * 异步回调：/app/base/pay/notify/{wx|ali} → OrderPayNotifyService。
 */
async function pickPayMethod() {
  const methods = listOrderPayMethods()
  if (!methods.length) {
    showToast('当前环境暂无可用支付方式')
    return null
  }
  if (methods.length === 1) return methods[0].value
  return new Promise((resolve) => {
    uni.showActionSheet({
      itemList: methods.map((m) => m.name),
      success: (res) => resolve(methods[res.tapIndex]?.value || null),
      fail: () => resolve(null),
    })
  })
}

async function invokePlatformPay(orderId, amount, { skipConfirm = false, payMethod = null } = {}) {
  if (!skipConfirm) {
    const ok = await confirmPayBeforeWx(amount)
    if (!ok) return false
  }
  const urls = {
    successUrl: '/pages/order/index?status=2',
    cancelUrl: '/pages/order/index?status=1',
  }
  if (payMethod) {
    return invokePayByMethod(payMethod, orderId, urls)
  }
  return chooseAndPay(orderId, urls)
}
const payTotal = computed(() => {
  if (isRepay.value && repayPayAmount.value != null) {
    return Math.max(0, Number(repayPayAmount.value)).toFixed(2)
  }
  const total = Number(goodsTotal.value) + Number(shipping.value)
  return Math.max(0, total).toFixed(2)
})

const selectAddress = () => {
  const sid = address.value?.id ? `&selectedId=${encodeURIComponent(address.value.id)}` : ''
  uni.navigateTo({
    url: `/pages/address/index?from=order${sid}`,
    events: {
      selectAddr: (addr) => {
        address.value = formatAddressVo(addr)
        addressTouched = true
      },
    },
  })
}

const submitOrder = async () => {
  if (!checkRealname()) return

  if (isRepay.value) {
    const orderId = params.orderId || params.bookingId || preOrderId.value
    if (!orderId) return showToast('订单号无效')
    submitting.value = true
    try {
      await invokePlatformPay(orderId, payTotal.value)
    } finally {
      submitting.value = false
    }
    return
  }

  // 拼团详情页已 POST /app/groupbuy/join 创建待支付单，此处仅支付不再 create
  if (pendingPay.value && preOrderId.value) {
    if (needAddress.value && !address.value) return showToast('请选择收货地址')
    submitting.value = true
    try {
      await invokePlatformPay(preOrderId.value, payTotal.value)
    } finally {
      submitting.value = false
    }
    return
  }

  if (needAddress.value && !address.value) return showToast('请选择收货地址')
  if (orderItems.value.length === 0 && !['service'].includes(orderType.value)) {
    return showToast('商品信息异常')
  }
  if (orderType.value === 'service' && (!params.serviceId || !params.slotId)) {
    return showToast('预约信息不完整，请重新选择')
  }
  if (orderType.value === 'seckill' && !(params.groupId || orderItems.value[0]?.groupId)) {
    return showToast('秒杀活动信息缺失，请从活动页重新进入')
  }

  submitting.value = true
  try {
    // 食堂多餐次：按餐次拆成多笔订单，确认一次后依次支付
    if (orderType.value === 'canteen' && canteenBatches.value.length > 1) {
      const created = []
      for (const batch of canteenBatches.value) {
        const batchItems = batch.items || []
        const batchAmount = batchItems
          .reduce((s, i) => s + (Number(i.price) || 0) * (i.qty || i.quantity || 1), 0)
          .toFixed(2)
        const res = await apiCreateOrder({
          type: 'canteen',
          remark: remark.value,
          mealDate: params.mealDate,
          mealType: batch.mealType,
          fulfillType: 'pickup',
          dishItems: batchItems.map((i) => ({
            dishId: i.id,
            quantity: i.qty || i.quantity || 1,
          })),
          items: batchItems.map((i) => ({
            productId: i.id,
            quantity: i.qty || i.quantity || 1,
            qty: i.qty || i.quantity || 1,
          })),
        })
        if (res.code !== 0) {
          showToast(res.msg || `${MEAL_TYPE_LABEL[batch.mealType] || ''}下单失败`)
          return
        }
        const orderId = res.data?.orderId
        if (!orderId) {
          showToast('下单成功但未返回订单')
          return
        }
        created.push({ orderId, amount: batchAmount, mealType: batch.mealType })
      }

      const checkout = uni.getStorageSync('canteenCheckout') || {}
      uni.removeStorageSync('canteenCheckout')
      canteenBatches.value.forEach((batch) => {
        removeCheckoutItemsFromCart(checkout.mealDate || params.mealDate, batch.mealType, batch.items)
      })

      const confirmed = await confirmPayBeforeWx(payTotal.value)
      if (!confirmed) {
        showToast('订单已创建，请到订单列表支付')
        uni.redirectTo({ url: '/pages/order/index' })
        return
      }

      const payMethod = await pickPayMethod()
      if (!payMethod) {
        showToast('订单已创建，请到订单列表支付')
        uni.redirectTo({ url: '/pages/order/index' })
        return
      }

      for (let i = 0; i < created.length; i++) {
        const row = created[i]
        if (created.length > 1) {
          showToast(`支付第 ${i + 1}/${created.length} 笔（${MEAL_TYPE_LABEL[row.mealType] || ''}）`)
        }
        const ok = await invokePlatformPay(row.orderId, row.amount, {
          skipConfirm: true,
          payMethod,
        })
        if (!ok) {
          showToast('部分订单待支付，请到订单列表继续')
          uni.redirectTo({ url: '/pages/order/index' })
          return
        }
      }
      return
    }

    const createType = orderType.value === 'cart' ? 'product' : orderType.value
    // createJoinInline：groupbuy 无默认地址时，POST /app/order/create type=groupbuy 内含参团（GroupMember），join 接口共用 createOrderFromBo
    const orderData = {
      type: createType,
      addressId: address.value?.id,
      remark: remark.value,
      groupId: params.groupId || orderItems.value[0]?.groupId,
      serviceId: params.serviceId ? Number(params.serviceId) : undefined,
      slotId: params.slotId ? Number(params.slotId) : undefined,
      bookDate: params.bookDate,
      mealDate: params.mealDate,
      mealType: params.mealType,
      fulfillType: createType === 'canteen' ? 'pickup' : undefined,
      items: orderItems.value.map(i => ({
        productId: i.productId || i.id,
        skuId: i.skuId,
        quantity: i.quantity,
        qty: i.quantity,
      })),
      dishItems: createType === 'canteen'
        ? orderItems.value.map(i => ({ dishId: i.id, quantity: i.quantity }))
        : undefined,
      cartIds: params.cartIds ? String(params.cartIds).split(',').map(Number) : undefined,
      quantity: Number(params.qty) || undefined,
    }

    const res = await apiCreateOrder(orderData)
    if (res.code !== 0) {
      showToast(res.msg || '下单失败')
      return
    }

    const orderId = res.data?.orderId
    if (!orderId) {
      showToast('下单成功但未返回订单')
      return
    }

    if (orderType.value === 'canteen') {
      const checkout = uni.getStorageSync('canteenCheckout') || {}
      uni.removeStorageSync('canteenCheckout')
      if (checkout.mealDate) {
        const batches =
          Array.isArray(checkout.batches) && checkout.batches.length
            ? checkout.batches
            : [{ mealType: checkout.mealType, items: checkout.items || [] }]
        batches.forEach((batch) => {
          removeCheckoutItemsFromCart(checkout.mealDate, batch.mealType, batch.items)
        })
      } else {
        clearCanteenCart()
      }
    }
    if (orderType.value === 'service') {
      uni.removeStorageSync('serviceCheckout')
    }

    const ok = await invokePlatformPay(orderId, payTotal.value)
    if (!ok) return
  } catch (e) {
    showApiError('提交订单失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container {
  min-height: 100vh;
  box-sizing: border-box;
}

.form-body {
  padding: 16rpx $sqx-gap-page $sqx-gap-page;
  display: flex;
  flex-direction: column;
  gap: $sqx-gap-section;
  box-sizing: border-box;
}

.section-card {
  margin: 0;
  width: 100%;
  box-sizing: border-box;
}

.block-title {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.fulfill-tip {
  padding: 20rpx 16rpx;
  border-radius: 16rpx;
  border: 2rpx solid $sqx-brand;
  background: $sqx-brand-light;
}

.fulfill-tip__title {
  display: block;
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
}

.fulfill-tip__desc {
  display: block;
  font-size: 22rpx;
  color: $sqx-text-secondary;
  line-height: 1.4;
}

.has-fixed-footer {
  padding-bottom: 0;
}

/* address-card */
.addr-row,
.addr-empty {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
}

.addr-icon {
  width: 56rpx;
  height: 56rpx;
  background: $sqx-brand-light;
  border-radius: $sqx-radius-round;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 4rpx;
}

.addr-info {
  flex: 1;
  min-width: 0;
}

.addr-name-phone {
  display: flex;
  gap: 16rpx;
  align-items: center;
  margin-bottom: 8rpx;
}

.addr-name {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-text-primary;
}

.addr-phone {
  font-size: 26rpx;
  color: $sqx-text-secondary;
}

.addr-detail {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.addr-empty-text {
  flex: 1;
  font-size: 28rpx;
  color: $sqx-text-body;
}

/* order-item-list */
.order-item {
  display: flex;
  gap: 16rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $sqx-border;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  &:first-of-type {
    padding-top: 0;
  }
}

.item-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
  background: $sqx-bg-page;
}

.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-name {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-text-primary;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-sku {
  font-size: 26rpx;
  color: $sqx-text-secondary;
  margin-bottom: 12rpx;
}

.item-pq {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price {
  font-size: 28rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.item-qty {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.block-items-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: $sqx-gap-page;
}

/* remark textarea */
.remark-textarea {
  background: $sqx-bg-page;
  border: 2rpx solid $sqx-border;
  border-radius: $sqx-radius-md;
  padding: 16rpx;
  box-sizing: border-box;

  :deep(.u-textarea__field) {
    font-size: 26rpx;
    color: $sqx-text-body;
    line-height: 1.6;
  }

  :deep(.u-textarea__count) {
    font-size: 26rpx;
    color: $sqx-text-secondary;
  }
}

/* price-breakdown */
.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12rpx 0;
}

.price-row--total {
  border-top: 2rpx solid $sqx-border;
  margin-top: 12rpx;
  padding-top: 20rpx;
}

.price-label {
  font-size: 26rpx;
  color: $sqx-text-secondary;

  &--bold {
    font-weight: bold;
    color: $sqx-text-body;
  }
}

.price-val {
  font-size: 26rpx;
  color: $sqx-text-body;

  &--discount {
    color: $sqx-brand;
  }
}

.total-price {
  font-size: 34rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.footer-placeholder {
  height: calc(128rpx + constant(safe-area-inset-bottom));
  height: calc(128rpx + env(safe-area-inset-bottom));
  flex-shrink: 0;
}

/* pay-bar */
.pay-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: $sqx-bg-card;
  display: flex;
  align-items: center;
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  gap: 16rpx;
  border-top: 1rpx solid $sqx-border;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
  z-index: 99;
}

.pay-bar__total {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.pay-bar__label {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

.pay-bar__amount {
  font-size: 32rpx;
  font-weight: bold;
  color: $sqx-orange;
}

.pay-bar__btn {
  width: 240rpx;
  height: 88rpx;
  background: $sqx-brand;
  color: #fff;
  font-size: 28rpx;
  font-weight: bold;
  border-radius: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  &--disabled {
    opacity: 0.6;
  }
}
</style>
