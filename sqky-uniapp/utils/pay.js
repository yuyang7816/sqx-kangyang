import { apiWxPay, apiAliPay, apiWalletPay } from '@/api/index.js'
import { showToast } from '@/utils/index.js'

/**
 * 当前端对应的微信支付场景：
 * ma=小程序 / mp=微信内公众号 / h5=浏览器H5 / app=App
 * 与微信 trade_type（JSAPI/APP/MWEB）分离，由后端按场景选 AppId + openid。
 */
export function resolveWxPayScene() {
  // #ifdef MP-WEIXIN
  return 'ma'
  // #endif
  // #ifdef APP-PLUS
  return 'app'
  // #endif
  // #ifdef H5
  if (isWechatBrowser()) {
    return 'mp'
  }
  return 'h5'
  // #endif
  return 'ma'
}

/** @deprecated 请用 resolveWxPayScene */
export function resolveWxTradeType() {
  const scene = resolveWxPayScene()
  if (scene === 'app') return 'APP'
  if (scene === 'h5') return 'H5'
  return 'JSAPI'
}

/** 是否微信内置浏览器（公众号 H5） */
export function isWechatBrowser() {
  // #ifdef H5
  return typeof navigator !== 'undefined' && /MicroMessenger/i.test(navigator.userAgent || '')
  // #endif
  // #ifndef H5
  return false
  // #endif
}

/** 是否微信小程序 */
export function isMpWeixin() {
  // #ifdef MP-WEIXIN
  return true
  // #endif
  // #ifndef MP-WEIXIN
  return false
  // #endif
}

/** 是否 H5 */
export function isH5() {
  // #ifdef H5
  return true
  // #endif
  // #ifndef H5
  return false
  // #endif
}

/** 是否 App */
export function isAppPlus() {
  // #ifdef APP-PLUS
  return true
  // #endif
  // #ifndef APP-PLUS
  return false
  // #endif
}

/**
 * 订单支付可用方式：
 * - 小程序：微信、零钱
 * - 微信内置浏览器（公众号 JSAPI）：微信、零钱
 * - 普通 H5 浏览器：支付宝、零钱
 * - APP：微信、支付宝、零钱
 */
export function listOrderPayMethods() {
  const list = []
  // #ifdef MP-WEIXIN
  list.push({ name: '微信支付', value: 'wx' })
  // #endif
  // #ifdef H5
  if (isWechatBrowser()) {
    list.push({ name: '微信支付', value: 'wx' })
  } else {
    list.push({ name: '支付宝', value: 'ali' })
  }
  // #endif
  // #ifdef APP-PLUS
  list.push({ name: '微信支付', value: 'wx' })
  list.push({ name: '支付宝', value: 'ali' })
  // #endif
  list.push({ name: '零钱支付', value: 'wallet' })
  return list
}

/**
 * 零钱充值可用方式（不可用零钱自付）：
 * - 小程序 / 微信内置：微信
 * - 普通 H5：支付宝
 * - APP：微信、支付宝
 */
export function listRechargePayMethods() {
  const list = []
  // #ifdef MP-WEIXIN
  list.push({
    value: 'wxpay',
    name: '微信支付',
    desc: '拉起微信收银台付款',
    icon: 'weixin-circle-fill',
    color: '#07C160',
    bg: 'rgba(7,193,96,0.1)',
  })
  // #endif
  // #ifdef H5
  if (isWechatBrowser()) {
    list.push({
      value: 'wxpay',
      name: '微信支付',
      desc: '公众号内微信支付',
      icon: 'weixin-circle-fill',
      color: '#07C160',
      bg: 'rgba(7,193,96,0.1)',
    })
  } else {
    list.push({
      value: 'alipay',
      name: '支付宝支付',
      desc: '跳转支付宝收银台付款',
      icon: 'zhifubao-circle-fill',
      color: '#1677FF',
      bg: 'rgba(22,119,255,0.1)',
    })
  }
  // #endif
  // #ifdef APP-PLUS
  list.push({
    value: 'wxpay',
    name: '微信支付',
    desc: '拉起微信收银台付款',
    icon: 'weixin-circle-fill',
    color: '#07C160',
    bg: 'rgba(7,193,96,0.1)',
  })
  list.push({
    value: 'alipay',
    name: '支付宝支付',
    desc: '拉起支付宝收银台付款',
    icon: 'zhifubao-circle-fill',
    color: '#1677FF',
    bg: 'rgba(22,119,255,0.1)',
  })
  // #endif
  return list
}

/**
 * 弹出支付方式选择并拉起支付（未付款可再次进入）。
 * @returns {Promise<boolean>}
 */
export function chooseAndPay(orderId, options = {}) {
  const {
    successUrl = '/pages/order/index?status=2',
    cancelUrl = '/pages/order/index?status=1',
    methods = listOrderPayMethods(),
  } = options

  if (!orderId) {
    showToast('订单号无效')
    return Promise.resolve(false)
  }
  if (!methods.length) {
    showToast('当前环境暂无可用支付方式')
    return Promise.resolve(false)
  }

  if (methods.length === 1) {
    return invokePayByMethod(methods[0].value, orderId, { successUrl, cancelUrl })
  }

  return new Promise((resolve) => {
    uni.showActionSheet({
      itemList: methods.map((m) => m.name),
      success: async (res) => {
        const method = methods[res.tapIndex]
        if (!method) {
          resolve(false)
          return
        }
        const ok = await invokePayByMethod(method.value, orderId, { successUrl, cancelUrl })
        resolve(ok)
      },
      fail: () => resolve(false),
    })
  })
}

export async function invokePayByMethod(method, orderId, options = {}) {
  const { successUrl, cancelUrl } = options
  if (method === 'wx' || method === 'wxpay' || method === '微信支付') {
    return requestWxPay(orderId, { successUrl, cancelUrl })
  }
  if (method === 'ali' || method === 'alipay' || method === '支付宝') {
    const returnUrl = buildAliReturnUrl(successUrl)
    return requestAliPay(orderId, { successUrl, returnUrl })
  }
  return requestWalletPay(orderId, { successUrl })
}

function buildAliReturnUrl(successUrl) {
  // #ifdef H5
  if (typeof window !== 'undefined' && successUrl) {
    const path = successUrl.startsWith('/') ? successUrl : `/${successUrl}`
    return `${window.location.origin}/#${path}`
  }
  // #endif
  return ''
}

/**
 * 统一微信支付入口（真实支付，不走 mock）
 * @param {string} orderId 订单号
 * @param {{ successUrl?: string, cancelUrl?: string, payScene?: string }} options 跳转配置
 */
export async function requestWxPay(orderId, options = {}) {
  const {
    successUrl = '/pages/order/index?status=2',
    cancelUrl = '/pages/order/index?status=1',
    payScene = resolveWxPayScene(),
  } = options

  if (!orderId) {
    showToast('订单号无效')
    return false
  }

  try {
    const payRes = await apiWxPay(orderId, payScene)
    if (payRes.code !== 0) {
      showToast(payRes.msg || '发起支付失败，请在订单中重新支付')
      if (cancelUrl) {
        setTimeout(() => uni.reLaunch({ url: cancelUrl }), 1500)
      }
      return false
    }

    const payData = payRes.data || {}

    // #ifdef MP-WEIXIN
    return invokeMpPayment(payData, successUrl)
    // #endif

    // #ifdef APP-PLUS
    return invokeAppWxPayment(payData, successUrl)
    // #endif

    // #ifdef H5
    if (payScene === 'mp') {
      return invokeMpJsapiPayment(payData, successUrl)
    }
    return invokeH5Payment(payData)
    // #endif

    showToast('当前环境暂不支持微信支付')
    return false
  } catch (e) {
    showToast(e?.msg || e?.errMsg || e?.message || '支付请求失败')
    return false
  }
}

function invokeMpPayment(payData, successUrl) {
  return new Promise((resolve) => {
    uni.requestPayment({
      ...payData,
      success: () => {
        showToast('支付成功', 'success')
        setTimeout(() => uni.reLaunch({ url: successUrl }), 800)
        resolve(true)
      },
      fail: () => {
        showToast('支付已取消，订单保留在待付款')
        resolve(false)
      },
    })
  })
}

function invokeAppWxPayment(payData, successUrl) {
  return new Promise((resolve) => {
    uni.requestPayment({
      provider: 'wxpay',
      orderInfo: payData,
      success: () => {
        showToast('支付成功', 'success')
        setTimeout(() => uni.reLaunch({ url: successUrl }), 800)
        resolve(true)
      },
      fail: () => {
        showToast('支付已取消，订单保留在待付款')
        resolve(false)
      },
    })
  })
}

/** 公众号内 H5：WeixinJSBridge JSAPI 支付 */
function invokeMpJsapiPayment(payData, successUrl) {
  return new Promise((resolve) => {
    const payload = {
      appId: payData.appId || payData.appid,
      timeStamp: String(payData.timeStamp || payData.timestamp || ''),
      nonceStr: payData.nonceStr || payData.noncestr,
      package: payData.package || payData.packageValue,
      signType: payData.signType || payData.sign_type || 'MD5',
      paySign: payData.paySign || payData.paysign,
    }
    if (!payload.appId || !payload.paySign) {
      showToast('公众号支付参数不完整')
      resolve(false)
      return
    }
    const doPay = () => {
      // eslint-disable-next-line no-undef
      WeixinJSBridge.invoke('getBrandWCPayRequest', payload, (res) => {
        const msg = res?.err_msg || ''
        if (msg === 'get_brand_wcpay_request:ok') {
          showToast('支付成功', 'success')
          setTimeout(() => uni.reLaunch({ url: successUrl }), 800)
          resolve(true)
          return
        }
        showToast('支付已取消，订单保留在待付款')
        resolve(false)
      })
    }
    // eslint-disable-next-line no-undef
    if (typeof WeixinJSBridge === 'undefined') {
      document.addEventListener('WeixinJSBridgeReady', doPay, false)
    } else {
      doPay()
    }
  })
}

function invokeH5Payment(payData) {
  const mwebUrl = payData.mwebUrl || payData.mweb_url || payData.h5Url
  if (mwebUrl) {
    window.location.href = mwebUrl
    return true
  }
  showToast('未返回 H5 支付链接')
  return false
}

/**
 * 支付宝：H5 返回表单自动提交；APP 走 uni.requestPayment(alipay)
 */
export async function requestAliPay(orderId, options = {}) {
  const {
    successUrl = '/pages/order/index?status=2',
    returnUrl = '',
    payScene = isAppPlus() ? 'app' : 'h5',
  } = options
  if (!orderId) {
    showToast('订单号无效')
    return false
  }
  try {
    const payRes = await apiAliPay(orderId, returnUrl || undefined, payScene)
    if (payRes.code !== 0) {
      showToast(payRes.msg || '发起支付宝失败')
      return false
    }
    const data = payRes.data || {}

    // #ifdef APP-PLUS
    const orderInfo = data.orderInfo || data.payHtml
    if (!orderInfo || typeof orderInfo !== 'string') {
      showToast('支付宝参数为空')
      return false
    }
    return new Promise((resolve) => {
      uni.requestPayment({
        provider: 'alipay',
        orderInfo,
        success: () => {
          showToast('支付成功', 'success')
          if (successUrl) {
            setTimeout(() => uni.reLaunch({ url: successUrl }), 800)
          }
          resolve(true)
        },
        fail: () => {
          showToast('支付已取消，订单保留在待付款')
          resolve(false)
        },
      })
    })
    // #endif

    // #ifdef H5
    const html = data.payHtml
    if (!html) {
      showToast('支付宝参数为空')
      return false
    }
    const div = document.createElement('div')
    div.innerHTML = html
    document.body.appendChild(div)
    const form = div.querySelector('form')
    if (form) {
      form.submit()
      return true
    }
    showToast('支付宝表单解析失败')
    return false
    // #endif

    showToast('当前环境暂不支持支付宝')
    return false
  } catch (e) {
    showToast(e?.msg || e?.errMsg || '支付宝请求失败')
    return false
  }
}

/** 零钱支付（同步完成） */
export async function requestWalletPay(orderId, options = {}) {
  const { successUrl = '/pages/order/index?status=2' } = options
  if (!orderId) {
    showToast('订单号无效')
    return false
  }
  try {
    const res = await apiWalletPay(orderId)
    if (res.code !== 0) {
      showToast(res.msg || '零钱支付失败')
      return false
    }
    showToast('支付成功', 'success')
    if (successUrl) {
      setTimeout(() => uni.reLaunch({ url: successUrl }), 800)
    }
    return true
  } catch (e) {
    showToast(e?.msg || e?.errMsg || '零钱支付失败')
    return false
  }
}
