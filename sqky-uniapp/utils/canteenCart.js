/** 食堂餐单：按「日期」统一一份；条目带 mealType，结算时再按餐次提交 */

export const CANTEEN_CART_KEY = 'canteenCart'
export const CANTEEN_CHECKOUT_KEY = 'canteenCheckout'

export const MEAL_TYPE_LABEL = {
  breakfast: '早餐',
  lunch: '午餐',
  dinner: '晚餐',
}

function emptyBags() {
  return { bags: {} }
}

function dateKey(mealDate) {
  return mealDate || ''
}

/** 兼容旧版：单袋 / 按餐次分袋 → 按日期合并 */
function loadCartStore() {
  const raw = uni.getStorageSync(CANTEEN_CART_KEY)
  if (!raw || typeof raw !== 'object') return emptyBags()

  if (raw.bags && typeof raw.bags === 'object') {
    const bags = {}
    let migrated = false
    Object.keys(raw.bags).forEach((k) => {
      const items = Array.isArray(raw.bags[k]) ? raw.bags[k] : []
      if (!items.length) return
      // 旧 key: date__mealType
      if (k.includes('__')) {
        migrated = true
        const [d, t] = k.split('__')
        const dk = dateKey(d)
        if (!bags[dk]) bags[dk] = []
        items.forEach((it) => {
          bags[dk].push({ ...it, mealType: it.mealType || t || 'lunch' })
        })
      } else {
        bags[k] = items.map((it) => ({
          ...it,
          mealType: it.mealType || 'lunch',
        }))
      }
    })
    const store = { bags }
    if (migrated) uni.setStorageSync(CANTEEN_CART_KEY, store)
    return store
  }

  // legacy: { mealDate, mealType, items }
  if (raw.mealDate || Array.isArray(raw.items)) {
    const dk = dateKey(raw.mealDate)
    const bags = {}
    if (dk && Array.isArray(raw.items) && raw.items.length) {
      bags[dk] = raw.items.map((it) => ({
        ...it,
        mealType: it.mealType || raw.mealType || 'lunch',
      }))
    }
    const store = { bags }
    uni.setStorageSync(CANTEEN_CART_KEY, store)
    return store
  }

  return emptyBags()
}

function persistCartStore(store) {
  uni.setStorageSync(CANTEEN_CART_KEY, store)
  return store
}

/** 读取某日全部餐单（早/午/晚合在一起） */
export function loadCanteenCart(mealDate) {
  const store = loadCartStore()
  const items = store.bags[dateKey(mealDate)]
  return {
    mealDate: mealDate || '',
    items: Array.isArray(items) ? items.map((i) => ({ ...i })) : [],
  }
}

export function saveCanteenCart(mealDate, items) {
  const store = loadCartStore()
  const key = dateKey(mealDate)
  const list = Array.isArray(items) ? items : []
  if (!list.length) {
    delete store.bags[key]
  } else {
    store.bags[key] = list
  }
  persistCartStore(store)
  return { mealDate: mealDate || '', items: list }
}

/** 清空：传日期清当天；不传全清 */
export function clearCanteenCart(mealDate) {
  if (mealDate != null && mealDate !== '') {
    saveCanteenCart(mealDate, [])
    return
  }
  uni.removeStorageSync(CANTEEN_CART_KEY)
}

/** 下单成功后，从当日餐单移除已结算条目 */
export function removeCheckoutItemsFromCart(mealDate, mealType, checkoutItems) {
  const cart = loadCanteenCart(mealDate)
  if (!cart.items.length) return
  const removeKeys = new Set(
    (checkoutItems || []).map((i) => itemMatchKey({ ...i, mealType: i.mealType || mealType })),
  )
  const next = cart.items.filter((i) => {
    const key = itemMatchKey(i)
    if (removeKeys.has(key)) return false
    // 兼容未带 mealType 的旧数据：同餐次同菜也清掉
    if (
      mealType &&
      (i.mealType || mealType) === mealType &&
      (checkoutItems || []).some(
        (c) => String(c.id) === String(i.id) && (c.specLabel || '') === (i.specLabel || ''),
      )
    ) {
      return false
    }
    return true
  })
  saveCanteenCart(mealDate, next)
}

export function getCartItems(mealDate) {
  return loadCanteenCart(mealDate).items
}

/** @deprecated 使用 getCartItems；保留别名避免漏改 */
export function getSameMealCartItems(mealDate, _mealType) {
  return getCartItems(mealDate)
}

export function countCanteenCartItems(mealDate) {
  return getCartItems(mealDate).reduce((sum, i) => sum + (i.qty || 0), 0)
}

export function itemMatchKey(item) {
  return `${item?.id || ''}__${item?.specLabel || ''}__${item?.mealType || ''}`
}

/** 合并一项到当日餐单（写入 mealType） */
export function mergeCanteenCartItem(mealDate, mealType, item) {
  const typed = { ...item, mealType: mealType || item.mealType || 'lunch' }
  const items = [...getCartItems(mealDate)]
  const key = itemMatchKey(typed)
  const found = items.find((i) => itemMatchKey(i) === key)
  if (found) {
    found.qty = (found.qty || 0) + (typed.qty || 1)
  } else {
    items.push(typed)
  }
  saveCanteenCart(mealDate, items)
  return items
}

export function writeCanteenCheckout(mealDate, mealTypeOrBatches, items) {
  // 多餐次：writeCanteenCheckout(date, [{ mealType, items }, ...])
  if (Array.isArray(mealTypeOrBatches)) {
    const batches = mealTypeOrBatches
      .filter((b) => b?.mealType && Array.isArray(b.items) && b.items.length)
      .map((b) => ({
        mealType: b.mealType,
        items: b.items.map((i) => ({ ...i, mealType: i.mealType || b.mealType })),
      }))
    uni.setStorageSync(CANTEEN_CHECKOUT_KEY, {
      mealDate,
      batches,
      mealType: batches[0]?.mealType,
      items: batches.flatMap((b) => b.items),
    })
    return
  }
  const mealType = mealTypeOrBatches
  const list = Array.isArray(items) ? items : []
  uni.setStorageSync(CANTEEN_CHECKOUT_KEY, {
    mealDate,
    mealType,
    items: list,
    batches: list.length ? [{ mealType, items: list }] : [],
  })
}

/** 按餐次分组，供结算弹层使用 */
export function buildMealSettleOptions(allItems, preferredMealType) {
  const picked = pickCheckoutItems(allItems, preferredMealType)
  const order = ['breakfast', 'lunch', 'dinner']
  return order
    .filter((t) => picked.groups?.[t]?.length)
    .map((t) => {
      const items = picked.groups[t]
      const count = items.reduce((s, i) => s + (i.qty || 0), 0)
      const amount = items.reduce(
        (s, i) => s + (Number(i.price) || 0) * (i.qty || 0),
        0,
      )
      return {
        mealType: t,
        label: MEAL_TYPE_LABEL[t] || t,
        items,
        count,
        amount,
      }
    })
}

/** 结算用：同餐次可整单；混餐次返回分组供用户选择 */
export function pickCheckoutItems(allItems, preferredMealType) {
  const list = Array.isArray(allItems) ? allItems : []
  if (!list.length) return { mealType: preferredMealType, items: [], mixed: false, groups: {} }

  const groups = {}
  list.forEach((i) => {
    const t = i.mealType || preferredMealType || 'lunch'
    if (!groups[t]) groups[t] = []
    groups[t].push(i)
  })
  const types = Object.keys(groups)
  if (types.length === 1) {
    return { mealType: types[0], items: groups[types[0]], mixed: false, groups }
  }
  return {
    mealType: preferredMealType || types[0],
    items: groups[preferredMealType] || [],
    mixed: true,
    groups,
  }
}
