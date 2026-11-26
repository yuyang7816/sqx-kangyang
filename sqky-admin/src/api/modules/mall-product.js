import { createPageApi } from '@/api/admin'

/** 商城商品 CRUD */
export const mallProductApi = createPageApi('admin/mall/product')

/** 商品分类 CRUD */
export const mallCategoryApi = createPageApi('admin/mall/category')

/** 商品 SKU CRUD */
export const mallSkuApi = createPageApi('admin/mall/sku')
