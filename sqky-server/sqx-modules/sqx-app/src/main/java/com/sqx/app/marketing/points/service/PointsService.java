package com.sqx.app.marketing.points.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.marketing.points.domain.bo.*;
import com.sqx.app.marketing.points.domain.vo.PointsExchangeVo;
import com.sqx.app.marketing.points.domain.vo.PointsLogVo;
import com.sqx.app.marketing.points.domain.vo.PointsProductVo;

public interface PointsService {

    AppPageVo<PointsProductVo> appProducts(String categoryId, Integer page, Integer pageSize);

    PointsProductVo appProductDetail(Long id);

    PointsExchangeVo exchange(Long userId, Long productId);

    AppPageVo<PointsExchangeVo> appRecords(Long userId, Integer page, Integer pageSize);

    /** 积分变动明细（获得/消耗） */
    AppPageVo<PointsLogVo> appLedger(Long userId, Integer direction, Integer page, Integer limit);

    void saveProduct(PointsProductSaveBo bo);

    IPage<PointsProductVo> adminProductPage(PointsProductPageBo bo);

    PointsProductVo adminProductInfo(PointsProductInfoBo bo);

    void updateProduct(PointsProductUpdateBo bo);

    void deleteProduct(PointsProductInfoBo bo);

    IPage<PointsExchangeVo> adminExchangePage(PointsExchangePageBo bo);

    void verifyExchange(PointsExchangeVerifyBo bo);

    /** 管理端：用户积分变动明细 */
    IPage<PointsLogVo> adminLedgerPage(PointsLogPageBo bo);

    /** 管理端：增减用户积分（写流水） */
    void adminAdjustPoints(PointsAdjustBo bo);
}
