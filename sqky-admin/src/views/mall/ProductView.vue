<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichHtmlEditor from '@/components/common/RichHtmlEditor.vue'
import TableImage from '@/components/common/TableImage.vue'
import { mallCategoryApi, mallProductApi, mallSkuApi } from '@/api/modules/mall-product'
import {
  getSystemConfigListApi,
  refreshSystemConfigApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const ASSURANCE_CONFIG_KEY = 'mall_product_assurances'
const DEFAULT_ASSURANCES = ['正品保证', '7天无理由', '社区极速配送']

const activeTab = ref('product')

// ---------- 服务保障（sys_config.mall_product_assurances） ----------
const assuranceLoading = ref(false)
const assuranceSaving = ref(false)
const assuranceConfigId = ref(null)
const assuranceParamMeta = reactive({ paramType: 'common', paramTypeDesc: '通用配置' })
const assuranceTags = ref([...DEFAULT_ASSURANCES])
const assuranceInput = ref('')

function flattenConfigList(groups = []) {
  const all = []
  groups.forEach((group) => {
    if (group.paramType) {
      assuranceParamMeta.paramType = group.paramType
      assuranceParamMeta.paramTypeDesc = group.paramTypeDesc || group.paramType
    }
    ;(group.sysConfigEntityList || group.list || []).forEach((item) => {
      all.push(item)
      if (item.paramType) {
        assuranceParamMeta.paramType = item.paramType
        assuranceParamMeta.paramTypeDesc = item.paramTypeDesc || item.paramType
      }
    })
  })
  return all
}

function parseAssurances(raw) {
  if (!raw) return [...DEFAULT_ASSURANCES]
  try {
    const parsed = typeof raw === 'string' ? JSON.parse(raw) : raw
    if (!Array.isArray(parsed)) return [...DEFAULT_ASSURANCES]
    const list = parsed.map((s) => String(s || '').trim()).filter(Boolean)
    return list.length ? list : [...DEFAULT_ASSURANCES]
  } catch (e) {
    return [...DEFAULT_ASSURANCES]
  }
}

/** 商品上的保障列表：空字段用 []（表单再默认全选），不回落全站默认 */
function parseProductAssurances(raw) {
  if (raw == null || raw === '') return []
  try {
    const parsed = typeof raw === 'string' ? JSON.parse(raw) : raw
    if (!Array.isArray(parsed)) return []
    return parsed.map((s) => String(s || '').trim()).filter(Boolean)
  } catch (e) {
    return []
  }
}

async function loadAssurances() {
  assuranceLoading.value = true
  try {
    const groups = await getSystemConfigListApi()
    const hit = flattenConfigList(groups).find((c) => c.paramKey === ASSURANCE_CONFIG_KEY)
    if (hit) {
      assuranceConfigId.value = hit.id
      assuranceTags.value = parseAssurances(hit.paramValue)
      if (hit.paramType) assuranceParamMeta.paramType = hit.paramType
      if (hit.paramTypeDesc) assuranceParamMeta.paramTypeDesc = hit.paramTypeDesc
    } else {
      assuranceConfigId.value = null
      assuranceTags.value = [...DEFAULT_ASSURANCES]
    }
  } catch (error) {
    showError(error?.msg || error?.message || '加载服务保障失败')
    assuranceTags.value = [...DEFAULT_ASSURANCES]
  } finally {
    assuranceLoading.value = false
  }
}

function consumeAssuranceInput() {
  const text = String(assuranceInput.value || '').trim()
  if (!text) return true
  if (assuranceTags.value.includes(text)) {
    showError('标签已存在')
    return false
  }
  assuranceTags.value = [...assuranceTags.value, text]
  assuranceInput.value = ''
  return true
}

function removeAssuranceTag(index) {
  assuranceTags.value = assuranceTags.value.filter((_, i) => i !== index)
}

async function saveAssurances() {
  if (!consumeAssuranceInput()) return
  const tags = assuranceTags.value.map((s) => String(s || '').trim()).filter(Boolean)
  if (!tags.length) {
    showError('请至少保留一个服务保障标签')
    return
  }
  assuranceSaving.value = true
  try {
    const payload = {
      paramKey: ASSURANCE_CONFIG_KEY,
      paramValue: JSON.stringify(tags),
      status: '1',
      remark: '商城商品详情页服务保障标签，JSON 字符串数组',
      paramType: assuranceParamMeta.paramType,
      paramTypeDesc: assuranceParamMeta.paramTypeDesc,
    }
    if (assuranceConfigId.value) {
      await updateSystemConfigApi({ ...payload, id: assuranceConfigId.value })
    } else {
      await saveSystemConfigApi(payload)
    }
    await refreshSystemConfigApi()
    showSuccess('服务保障已保存')
    await loadAssurances()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    assuranceSaving.value = false
  }
}

// ---------- 商品 ----------
const productLoading = ref(false)
const productDialogVisible = ref(false)
const productDialogLoading = ref(false)
const productFormRef = ref()
const productData = ref([])
const productSelectOptions = ref([])
const productTotal = ref(0)
const productPageNum = ref(1)
const productPageSize = ref(10)
const productEditingId = ref(null)
const categoryOptions = ref([])

const productFilters = reactive({
  productCode: '',
  name: '',
  categoryCode: '',
  status: '',
})

const productForm = reactive({
  productCode: '',
  categoryCode: '',
  categoryName: '',
  name: '',
  coverImage: '',
  images: '[]',
  price: 0,
  originPrice: 0,
  stock: 0,
  detailHtml: '',
  specJson: '[]',
  assurances: [],
  status: 1,
})

const productImagesModel = computed({
  get() {
    try {
      const arr = JSON.parse(productForm.images || '[]')
      return Array.isArray(arr) ? arr.filter(Boolean).join(',') : ''
    } catch {
      return ''
    }
  },
  set(v) {
    const arr = String(v || '')
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
    productForm.images = JSON.stringify(arr)
  },
})

// ---------- 分类 ----------
const categoryLoading = ref(false)
const categoryDialogVisible = ref(false)
const categoryDialogLoading = ref(false)
const categoryFormRef = ref()
const categoryData = ref([])
const categoryTotal = ref(0)
const categoryPageNum = ref(1)
const categoryPageSize = ref(10)
const categoryEditingId = ref(null)

const categoryFilters = reactive({
  categoryCode: '',
  categoryName: '',
  status: '',
})

const categoryForm = reactive({
  categoryCode: '',
  categoryName: '',
  sort: 0,
  status: 1,
})

// ---------- SKU ----------
const skuLoading = ref(false)
const skuDialogVisible = ref(false)
const skuDialogLoading = ref(false)
const skuFormRef = ref()
const skuData = ref([])
const skuTotal = ref(0)
const skuPageNum = ref(1)
const skuPageSize = ref(10)
const skuEditingId = ref(null)

const skuFilters = reactive({
  productCode: '',
})

const skuForm = reactive({
  skuCode: '',
  productCode: '',
  specLabel: '',
  skuKey: '',
  price: 0,
  stock: 0,
})

async function loadCategories() {
  const data = await mallCategoryApi.page({ page: 1, limit: 200, status: 1 })
  categoryOptions.value = data.list || []
}

async function loadProducts() {
  productLoading.value = true
  try {
    const data = await mallProductApi.page({
      page: productPageNum.value,
      limit: productPageSize.value,
      productCode: productFilters.productCode || undefined,
      name: productFilters.name || undefined,
      categoryCode: productFilters.categoryCode || undefined,
      status: productFilters.status === '' ? undefined : Number(productFilters.status),
    })
    productData.value = data.list
    productTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载商品失败')
  } finally {
    productLoading.value = false
  }
}

function resetProductFilters() {
  Object.assign(productFilters, { productCode: '', name: '', categoryCode: '', status: '' })
  productPageNum.value = 1
  loadProducts()
}

async function openProductCreate() {
  productEditingId.value = null
  if (!assuranceTags.value.length) await loadAssurances()
  Object.assign(productForm, {
    productCode: '', categoryCode: '', categoryName: '', name: '', coverImage: '',
    images: '[]', price: 0, originPrice: 0, stock: 0, detailHtml: '', specJson: '[]',
    assurances: [...assuranceTags.value],
    status: 1,
  })
  productDialogVisible.value = true
}

async function openProductEdit(row) {
  productEditingId.value = row.id
  productDialogVisible.value = true
  productDialogLoading.value = true
  try {
    if (!assuranceTags.value.length) await loadAssurances()
    const data = await mallProductApi.info(row.id)
    Object.assign(productForm, data)
    if (!productForm.images) productForm.images = '[]'
    if (Array.isArray(productForm.images)) {
      productForm.images = JSON.stringify(productForm.images)
    }
    const selected = parseProductAssurances(data?.assurances)
    productForm.assurances = selected.length ? selected : [...assuranceTags.value]
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
    productDialogVisible.value = false
  } finally {
    productDialogLoading.value = false
  }
}

function onProductCategoryChange(code) {
  const cat = categoryOptions.value.find((item) => item.categoryCode === code)
  productForm.categoryName = cat?.categoryName || ''
}

async function submitProduct() {
  const valid = await validateForm(productFormRef)
  if (!valid) return
  productDialogLoading.value = true
  try {
    const selected = Array.isArray(productForm.assurances)
      ? productForm.assurances.map((s) => String(s || '').trim()).filter(Boolean)
      : parseProductAssurances(productForm.assurances)
    const payload = {
      ...productForm,
      assurances: JSON.stringify(selected),
    }
    if (productEditingId.value) {
      await mallProductApi.update({ ...payload, id: productEditingId.value })
      showSuccess('更新成功')
    } else {
      await mallProductApi.save(payload)
      showSuccess('创建成功')
    }
    productDialogVisible.value = false
    await loadProducts()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    productDialogLoading.value = false
  }
}

async function removeProduct(row) {
  await confirmAction('确认删除该商品吗？')
  await mallProductApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadProducts()
}

async function loadCategoryList() {
  categoryLoading.value = true
  try {
    const data = await mallCategoryApi.page({
      page: categoryPageNum.value,
      limit: categoryPageSize.value,
      categoryCode: categoryFilters.categoryCode || undefined,
      categoryName: categoryFilters.categoryName || undefined,
      status: categoryFilters.status === '' ? undefined : Number(categoryFilters.status),
    })
    categoryData.value = data.list
    categoryTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载分类失败')
  } finally {
    categoryLoading.value = false
  }
}

function resetCategoryFilters() {
  Object.assign(categoryFilters, { categoryCode: '', categoryName: '', status: '' })
  categoryPageNum.value = 1
  loadCategoryList()
}

function openCategoryCreate() {
  categoryEditingId.value = null
  Object.assign(categoryForm, { categoryCode: '', categoryName: '', sort: 0, status: 1 })
  categoryDialogVisible.value = true
}

async function openCategoryEdit(row) {
  categoryEditingId.value = row.id
  categoryDialogVisible.value = true
  categoryDialogLoading.value = true
  try {
    const data = await mallCategoryApi.info(row.id)
    Object.assign(categoryForm, data)
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
    categoryDialogVisible.value = false
  } finally {
    categoryDialogLoading.value = false
  }
}

async function submitCategory() {
  const valid = await validateForm(categoryFormRef)
  if (!valid) return
  categoryDialogLoading.value = true
  try {
    if (categoryEditingId.value) {
      await mallCategoryApi.update({ ...categoryForm, id: categoryEditingId.value })
      showSuccess('更新成功')
    } else {
      await mallCategoryApi.save(categoryForm)
      showSuccess('创建成功')
    }
    categoryDialogVisible.value = false
    await loadCategoryList()
    await loadCategories()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    categoryDialogLoading.value = false
  }
}

async function removeCategory(row) {
  await confirmAction('确认删除该分类吗？')
  await mallCategoryApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadCategoryList()
  await loadCategories()
}

async function loadSkus() {
  skuLoading.value = true
  try {
    const data = await mallSkuApi.page({
      page: skuPageNum.value,
      limit: skuPageSize.value,
      productCode: skuFilters.productCode || undefined,
    })
    skuData.value = data.list
    skuTotal.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载SKU失败')
  } finally {
    skuLoading.value = false
  }
}

function resetSkuFilters() {
  Object.assign(skuFilters, { productCode: '' })
  skuPageNum.value = 1
  loadSkus()
}

async function openSkuCreate() {
  skuEditingId.value = null
  Object.assign(skuForm, { skuCode: '', productCode: '', specLabel: '', skuKey: '', price: 0, stock: 0 })
  try {
    const data = await mallProductApi.page({ page: 1, limit: 500, status: 1 })
    productSelectOptions.value = data.list || []
  } catch {
    productSelectOptions.value = productData.value || []
  }
  skuDialogVisible.value = true
}

async function openSkuEdit(row) {
  skuEditingId.value = row.id
  skuDialogVisible.value = true
  skuDialogLoading.value = true
  try {
    const data = await mallSkuApi.info(row.id)
    Object.assign(skuForm, data)
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
    skuDialogVisible.value = false
  } finally {
    skuDialogLoading.value = false
  }
}

async function submitSku() {
  const valid = await validateForm(skuFormRef)
  if (!valid) return
  skuDialogLoading.value = true
  try {
    if (skuEditingId.value) {
      await mallSkuApi.update({ ...skuForm, id: skuEditingId.value })
      showSuccess('更新成功')
    } else {
      await mallSkuApi.save(skuForm)
      showSuccess('创建成功')
    }
    skuDialogVisible.value = false
    await loadSkus()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    skuDialogLoading.value = false
  }
}

async function removeSku(row) {
  await confirmAction('确认删除该SKU吗？')
  await mallSkuApi.delete({ id: row.id })
  showSuccess('删除成功')
  await loadSkus()
}

onMounted(async () => {
  await loadCategories()
  await loadProducts()
  await loadCategoryList()
  await loadSkus()
  await loadAssurances()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>商品管理</strong></template>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="商品" name="product">
        <div class="tab-toolbar">
          <el-form inline class="filter-form tab-toolbar__filters" @submit.prevent="productPageNum = 1; loadProducts()">
            <el-form-item label="商品名称"><el-input v-model="productFilters.name" clearable placeholder="商品名称" /></el-form-item>
            <el-form-item label="分类">
              <el-select v-model="productFilters.categoryCode" clearable filterable placeholder="全部" style="width: 160px">
                <el-option v-for="item in categoryOptions" :key="item.categoryCode" :label="item.categoryName" :value="item.categoryCode" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="productFilters.status" clearable style="width: 100px">
                <el-option label="上架" :value="1" /><el-option label="下架" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit">查询</el-button>
              <el-button @click="resetProductFilters">重置</el-button>
            </el-form-item>
          </el-form>
          <el-button type="primary" class="tab-toolbar__create" @click="openProductCreate">新增商品</el-button>
        </div>
        <el-table v-loading="productLoading" :data="productData" border>
          <el-table-column label="封面" width="88">
            <template #default="{ row }">
              <TableImage :src="row.coverImage" :size="48" />
            </template>
          </el-table-column>
          <el-table-column prop="name" label="商品名称" min-width="140" />
          <el-table-column prop="categoryName" label="分类" width="100" />
          <el-table-column prop="price" label="售价" width="90" />
          <el-table-column prop="stock" label="库存" width="80" />
          <el-table-column prop="sold" label="已售" width="80" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">{{ row.status === 1 ? '上架' : '下架' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openProductEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeProduct(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <BasePagination
          :current-page="productPageNum" :page-size="productPageSize" :total="productTotal"
          @update:current-page="productPageNum = $event; loadProducts()"
          @update:page-size="productPageSize = $event; productPageNum = 1; loadProducts()"
        />
      </el-tab-pane>

      <el-tab-pane label="分类" name="category">
        <div class="tab-toolbar">
          <el-form inline class="filter-form tab-toolbar__filters" @submit.prevent="categoryPageNum = 1; loadCategoryList()">
            <el-form-item label="分类名称"><el-input v-model="categoryFilters.categoryName" clearable placeholder="分类名称" /></el-form-item>
            <el-form-item label="状态">
              <el-select v-model="categoryFilters.status" clearable style="width: 100px">
                <el-option label="启用" :value="1" /><el-option label="停用" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit">查询</el-button>
              <el-button @click="resetCategoryFilters">重置</el-button>
            </el-form-item>
          </el-form>
          <el-button type="primary" class="tab-toolbar__create" @click="openCategoryCreate">新增分类</el-button>
        </div>
        <el-table v-loading="categoryLoading" :data="categoryData" border>
          <el-table-column prop="categoryName" label="分类名称" min-width="140" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCategoryEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeCategory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <BasePagination
          :current-page="categoryPageNum" :page-size="categoryPageSize" :total="categoryTotal"
          @update:current-page="categoryPageNum = $event; loadCategoryList()"
          @update:page-size="categoryPageSize = $event; categoryPageNum = 1; loadCategoryList()"
        />
      </el-tab-pane>

      <el-tab-pane label="SKU/库存" name="sku">
        <div class="tab-toolbar">
          <el-form inline class="filter-form tab-toolbar__filters" @submit.prevent="skuPageNum = 1; loadSkus()">
            <el-form-item label="商品">
              <el-select v-model="skuFilters.productCode" clearable filterable placeholder="全部商品" style="width: 200px">
                <el-option
                  v-for="p in productSelectOptions"
                  :key="p.productCode"
                  :label="p.name"
                  :value="p.productCode"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit">查询</el-button>
              <el-button @click="resetSkuFilters">重置</el-button>
            </el-form-item>
          </el-form>
          <el-button type="primary" class="tab-toolbar__create" @click="openSkuCreate">新增SKU</el-button>
        </div>
        <el-table v-loading="skuLoading" :data="skuData" border>
          <el-table-column prop="productName" label="商品名称" min-width="140" />
          <el-table-column prop="specLabel" label="规格" width="120" />
          <el-table-column prop="price" label="售价" width="90" />
          <el-table-column prop="stock" label="库存" width="80" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openSkuEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeSku(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <BasePagination
          :current-page="skuPageNum" :page-size="skuPageSize" :total="skuTotal"
          @update:current-page="skuPageNum = $event; loadSkus()"
          @update:page-size="skuPageSize = $event; skuPageNum = 1; loadSkus()"
        />
      </el-tab-pane>
      <el-tab-pane label="服务保障" name="assurance">
        <div v-loading="assuranceLoading" class="assurance-panel">
          <p class="assurance-hint">
            在此维护可选保障标签库。新增/编辑商品时可勾选展示哪些标签；未单独配置的旧商品仍显示全部标签。
          </p>
          <div class="assurance-tags">
            <el-tag
              v-for="(tag, index) in assuranceTags"
              :key="`${tag}-${index}`"
              closable
              size="large"
              class="assurance-tag"
              @close="removeAssuranceTag(index)"
            >
              {{ tag }}
            </el-tag>
          </div>
          <div class="assurance-add">
            <el-input
              v-model="assuranceInput"
              placeholder="输入保障文案，回车或点保存即可写入"
              maxlength="20"
              show-word-limit
              style="max-width: 360px"
              @keyup.enter="saveAssurances"
            />
            <el-button type="success" :loading="assuranceSaving" @click="saveAssurances">保存</el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <AppDialog
      v-model="productDialogVisible"
      :title="productEditingId ? '编辑商品' : '新增商品'"
      width="760px"
      :loading="productDialogLoading"
      @confirm="submitProduct"
    >
      <el-form ref="productFormRef" :model="productForm" label-width="100px">
        <el-form-item label="分类" prop="categoryCode" :rules="[{ required: true, message: '请选择分类' }]">
          <el-select v-model="productForm.categoryCode" filterable style="width: 100%" @change="onProductCategoryChange">
            <el-option v-for="item in categoryOptions" :key="item.categoryCode" :label="item.categoryName" :value="item.categoryCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" prop="name" :rules="[{ required: true, message: '必填' }]">
          <el-input v-model="productForm.name" />
        </el-form-item>
        <el-form-item label="封面图"><ImageUpload v-model="productForm.coverImage" /></el-form-item>
        <el-form-item label="轮播图">
          <ImageUpload v-model="productImagesModel" multiple :limit="9" tip="居民端商品详情轮播，可多张" />
        </el-form-item>
        <el-form-item label="售价"><el-input-number v-model="productForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="原价"><el-input-number v-model="productForm.originPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="总库存"><el-input-number v-model="productForm.stock" :min="0" /></el-form-item>
        <el-form-item label="服务保障">
          <el-checkbox-group v-model="productForm.assurances">
            <el-checkbox v-for="tag in assuranceTags" :key="tag" :label="tag">{{ tag }}</el-checkbox>
          </el-checkbox-group>
          <p class="form-tip">标签在「服务保障」Tab 维护；此处勾选将展示在 App 商品详情页。</p>
        </el-form-item>
        <el-form-item label="详情">
          <RichHtmlEditor v-model="productForm.detailHtml" placeholder="商品详情，支持排版" :min-height="180" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="productForm.status"><el-option label="上架" :value="1" /><el-option label="下架" :value="2" /></el-select>
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="categoryDialogVisible" :title="categoryEditingId ? '编辑分类' : '新增分类'" :loading="categoryDialogLoading" @confirm="submitCategory">
      <el-form ref="categoryFormRef" :model="categoryForm" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName" :rules="[{ required: true, message: '必填' }]">
          <el-input v-model="categoryForm.categoryName" placeholder="如 日用品 / 食品" />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="categoryForm.sort" :min="0" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="categoryForm.status"><el-option label="启用" :value="1" /><el-option label="停用" :value="2" /></el-select>
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="skuDialogVisible" :title="skuEditingId ? '编辑SKU' : '新增SKU'" :loading="skuDialogLoading" @confirm="submitSku">
      <el-form ref="skuFormRef" :model="skuForm" label-width="100px">
        <el-form-item label="关联商品" prop="productCode" :rules="[{ required: true, message: '请选择商品' }]">
          <el-select v-model="skuForm.productCode" filterable placeholder="选择商品" style="width: 100%" :disabled="!!skuEditingId">
            <el-option
              v-for="p in productSelectOptions"
              :key="p.productCode"
              :label="p.name"
              :value="p.productCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="规格文案"><el-input v-model="skuForm.specLabel" placeholder="如 500g / 红色" /></el-form-item>
        <el-form-item label="售价"><el-input-number v-model="skuForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="skuForm.stock" :min="0" /></el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.tab-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.tab-toolbar__filters {
  flex: 1;
  min-width: 0;
  margin-bottom: 0;
}
.tab-toolbar__create {
  flex-shrink: 0;
  margin-left: auto;
}
.assurance-panel { max-width: 720px; padding: 8px 0 16px; }
.assurance-hint { margin: 0 0 16px; color: #667085; font-size: 13px; line-height: 1.5; }
.assurance-tags { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; min-height: 36px; }
.assurance-tag { margin: 0; }
.assurance-add { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.form-tip { margin: 6px 0 0; color: #667085; font-size: 12px; line-height: 1.4; }
</style>
