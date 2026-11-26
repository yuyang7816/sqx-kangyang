package com.sqx.app.mallcommerce.service;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.vo.ProductDetailVo;
import com.sqx.app.mallcommerce.domain.vo.ProductVo;

import java.util.List;
import java.util.Map;

public interface MallProductService {

    AppPageVo<ProductVo> listProducts(String category, Long categoryId, Integer page, Integer limit, String keyword);

    ProductDetailVo productDetail(Long id);

    List<Map<String, Object>> listCategories();
}
