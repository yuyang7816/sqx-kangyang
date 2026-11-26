package com.sqx.app.mallcommerce.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.db.service.IProductCategoryService;
import com.sqx.app.mallcommerce.db.service.IProductService;
import com.sqx.app.mallcommerce.db.service.IProductSkuService;
import com.sqx.app.mallcommerce.domain.entity.Product;
import com.sqx.app.mallcommerce.domain.entity.ProductCategory;
import com.sqx.app.mallcommerce.domain.entity.ProductSku;
import com.sqx.app.mallcommerce.domain.vo.ProductDetailVo;
import com.sqx.app.mallcommerce.domain.vo.ProductVo;
import com.sqx.app.mallcommerce.service.MallProductService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MallProductServiceImpl implements MallProductService {

    private static final long PAGE_SIZE = 10L;
    private static final String CONFIG_MALL_ASSURANCES = "mall_product_assurances";
    private static final List<String> DEFAULT_ASSURANCES =
            Collections.unmodifiableList(Arrays.asList("正品保证", "7天无理由", "社区极速配送"));

    @Resource
    private IProductService iProductService;
    @Resource
    private IProductSkuService iProductSkuService;
    @Resource
    private IProductCategoryService iProductCategoryService;

    @Override
    public AppPageVo<ProductVo> listProducts(String category, Long categoryId, Integer page, Integer limit, String keyword) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        Page<Product> p = new Page<>(pageNum, size);
        QueryWrapper<Product> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(Product::getStatus, 1)
                .like(StringUtils.isNotBlank(keyword), Product::getName, keyword)
                .orderByDesc(Product::getSold)
                .orderByDesc(Product::getCreateTime);

        if (categoryId != null) {
            ProductCategory cat = iProductCategoryService.getById(categoryId);
            if (cat != null) {
                qw.lambda().eq(Product::getCategoryCode, cat.getCategoryCode());
            }
        } else if (StringUtils.isNotBlank(category)) {
            qw.lambda().eq(Product::getCategoryCode, category);
        }

        IPage<Product> entityPage = iProductService.page(p, qw);
        List<ProductVo> list = entityPage.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public ProductDetailVo productDetail(Long id) {
        Product product = iProductService.getById(id);
        if (product == null || !Objects.equals(product.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ProductDetailVo vo = new ProductDetailVo();
        BeanUtils.copyProperties(product, vo);
        vo.setDetail(product.getDetailHtml());
        if (StringUtils.isNotBlank(product.getImages())) {
            vo.setImages(JSON.parseArray(product.getImages(), String.class));
        } else {
            vo.setImages(Collections.emptyList());
        }
        if (StringUtils.isNotBlank(product.getSpecJson())) {
            vo.setSpecs(JSON.parseObject(product.getSpecJson(), new TypeReference<List<Map<String, Object>>>() {
            }));
        } else {
            vo.setSpecs(Collections.emptyList());
        }
        List<ProductSku> skus = iProductSkuService.list(new QueryWrapper<ProductSku>().lambda()
                .eq(ProductSku::getProductId, product.getId())
                .orderByAsc(ProductSku::getPrice));
        vo.setSkus(skus.stream().map(sku -> {
            ProductDetailVo.SkuVo skuVo = new ProductDetailVo.SkuVo();
            BeanUtils.copyProperties(sku, skuVo);
            return skuVo;
        }).collect(Collectors.toList()));
        vo.setIsFavorite(false);
        vo.setAssurances(resolveAssurances(product));
        return vo;
    }

    @Override
    public List<Map<String, Object>> listCategories() {
        List<ProductCategory> categories = iProductCategoryService.list(new QueryWrapper<ProductCategory>().lambda()
                .eq(ProductCategory::getStatus, 1)
                .orderByAsc(ProductCategory::getSort));
        return categories.stream().map(c -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", c.getCategoryCode());
            map.put("name", c.getCategoryName());
            map.put("categoryCode", c.getCategoryCode());
            map.put("categoryName", c.getCategoryName());
            return map;
        }).collect(Collectors.toList());
    }

    private ProductVo toVo(Product product) {
        ProductVo vo = new ProductVo();
        BeanUtils.copyProperties(product, vo);
        vo.setImage(product.getCoverImage());
        return vo;
    }

    /**
     * 商品有配置（含空数组）用商品自己的；字段为空则回落全站标签库 mall_product_assurances。
     */
    private List<String> resolveAssurances(Product product) {
        if (product != null && StringUtils.isNotBlank(product.getAssurances())) {
            try {
                List<String> list = JSON.parseArray(product.getAssurances().trim(), String.class);
                if (list == null) {
                    return new ArrayList<>();
                }
                return list.stream()
                        .filter(StringUtils::isNotBlank)
                        .map(String::trim)
                        .collect(Collectors.toList());
            } catch (Exception e) {
                return resolveGlobalAssurances();
            }
        }
        return resolveGlobalAssurances();
    }

    /** sys_config.mall_product_assurances：JSON 字符串数组；空或非法时回落默认 */
    private List<String> resolveGlobalAssurances() {
        String raw = ConfigUtil.getConfigValueOrDefault(CONFIG_MALL_ASSURANCES);
        if (StringUtils.isBlank(raw)) {
            return new ArrayList<>(DEFAULT_ASSURANCES);
        }
        try {
            List<String> list = JSON.parseArray(raw.trim(), String.class);
            if (list == null || list.isEmpty()) {
                return new ArrayList<>(DEFAULT_ASSURANCES);
            }
            return list.stream()
                    .filter(StringUtils::isNotBlank)
                    .map(String::trim)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return new ArrayList<>(DEFAULT_ASSURANCES);
        }
    }
}
