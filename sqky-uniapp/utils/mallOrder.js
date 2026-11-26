/** 商城/订单 API 字段归一化（对齐 server VO） */

export function extractPageList(data) {
  if (!data) return []
  return data.list || data.records || (Array.isArray(data) ? data : [])
}

export function mapOrderItem(item = {}) {
  return {
    id: item.productId || item.id,
    productId: item.productId || item.id,
    name: item.productName || item.name || '',
    image: item.productImage || item.image || '',
    sku: item.specLabel || item.sku || '',
    price: item.price,
    quantity: item.quantity,
  }
}

export function mapOrderListItem(order = {}) {
  return {
    ...order,
    items: (order.items || []).map(mapOrderItem),
  }
}

export function mapOrderDetail(detail = {}) {
  return {
    ...detail,
    createdAt: detail.createTime || detail.createdAt,
    items: (detail.items || []).map(mapOrderItem),
  }
}

export function mapFavoriteItem(item = {}) {
  return {
    ...item,
    name: item.targetTitle || item.name || '',
    title: item.targetTitle || item.title || '',
    image: item.targetImage || item.image || '',
    cover: item.targetImage || item.cover || '',
  }
}

export function mapProductItem(p = {}) {
  return {
    ...p,
    image: p.image || p.coverImage || '',
  }
}

export function cartTotalQty(items = []) {
  return items.reduce((sum, i) => sum + (Number(i.quantity) || 0), 0)
}

/** 购物车项字段归一化，含失效态推断（对齐 server 扩展字段） */
export function mapCartItem(item = {}) {
  const invalid =
    item.invalid === true ||
    item.valid === false ||
    item.status === 0 ||
    item.productStatus === 0 ||
    item.available === false ||
    (item.stock != null && Number(item.stock) <= 0)

  let invalidReason = item.invalidReason || ''
  if (invalid && !invalidReason) {
    if (item.status === 0 || item.productStatus === 0) invalidReason = '商品已下架'
    else if (item.stock != null && Number(item.stock) <= 0) invalidReason = '库存不足'
    else invalidReason = '商品失效'
  }

  const serverChecked = item.checked
  const checked =
    invalid
      ? false
      : serverChecked === 1 || serverChecked === true || serverChecked == null

  return {
    ...item,
    invalid,
    invalidReason,
    checked,
  }
}
