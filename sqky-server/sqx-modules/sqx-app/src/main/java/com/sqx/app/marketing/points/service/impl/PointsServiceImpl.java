package com.sqx.app.marketing.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.marketing.points.db.service.IPointsExchangeService;
import com.sqx.app.marketing.points.db.service.IPointsLogService;
import com.sqx.app.marketing.points.db.service.IPointsProductService;
import com.sqx.app.marketing.points.domain.bo.*;
import com.sqx.app.marketing.points.domain.entity.PointsExchange;
import com.sqx.app.marketing.points.domain.entity.PointsLog;
import com.sqx.app.marketing.points.domain.entity.PointsProduct;
import com.sqx.app.marketing.points.domain.vo.PointsExchangeVo;
import com.sqx.app.marketing.points.domain.vo.PointsLogVo;
import com.sqx.app.marketing.points.domain.vo.PointsProductVo;
import com.sqx.app.marketing.points.service.PointsAccountService;
import com.sqx.app.marketing.points.service.PointsService;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PointsServiceImpl implements PointsService {

    @Resource
    private IPointsProductService iPointsProductService;
    @Resource
    private IPointsExchangeService iPointsExchangeService;
    @Resource
    private IPointsLogService iPointsLogService;
    @Resource
    private IUserService iUserService;
    @Resource
    private PointsAccountService pointsAccountService;
    @Resource
    private NotificationTemplateService notificationTemplateService;

    @Override
    public AppPageVo<PointsProductVo> appProducts(String categoryId, Integer page, Integer pageSize) {
        long current = page == null || page < 1 ? 1 : page;
        long size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        Page<PointsProduct> pg = new Page<>(current, size);
        QueryWrapper<PointsProduct> qw = new QueryWrapper<>();
        qw.lambda().eq(PointsProduct::getStatus, 1);
        if (StringUtils.isNotBlank(categoryId)) {
            qw.lambda().eq(PointsProduct::getCategoryCode, categoryId);
        }
        qw.lambda().orderByAsc(PointsProduct::getSort).orderByDesc(PointsProduct::getId);
        IPage<PointsProduct> result = iPointsProductService.page(pg, qw);
        List<PointsProductVo> list = result.getRecords().stream().map(this::toProductVo).collect(Collectors.toList());
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    @Override
    public PointsProductVo appProductDetail(Long id) {
        PointsProduct product = iPointsProductService.getById(id);
        if (product == null || !Objects.equals(product.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toProductVo(product);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PointsExchangeVo exchange(Long userId, Long productId) {
        if (productId == null) {
            throw new BizException("商品不能为空");
        }
        PointsProduct product = iPointsProductService.getById(productId);
        if (product == null || !Objects.equals(product.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (product.getStock() == null || product.getStock() < 1) {
            throw new BizException("商品库存不足");
        }
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        int cost = product.getPointsCost() == null ? 0 : product.getPointsCost();
        int userPoints = user.getPoints() == null ? 0 : user.getPoints();
        if (userPoints < cost) {
            throw new BizException("积分不足");
        }

        String exchangeNo = "PE" + GenUtil.genOrderNo();
        if (cost > 0) {
            pointsAccountService.changePoints(
                    userId,
                    -cost,
                    PointsAccountService.SOURCE_EXCHANGE,
                    exchangeNo,
                    "兑换「" + product.getName() + "」",
                    "积分商城兑换消耗");
        }

        PointsProduct productUpdate = new PointsProduct();
        productUpdate.setId(product.getId());
        productUpdate.setStock(product.getStock() - 1);
        productUpdate.setExchangeCount((product.getExchangeCount() == null ? 0 : product.getExchangeCount()) + 1);
        iPointsProductService.updateById(productUpdate);

        PointsExchange exchange = new PointsExchange();
        exchange.setExchangeNo(exchangeNo);
        exchange.setUserId(userId);
        exchange.setUserPhone(user.getPhone());
        exchange.setProductId(product.getId());
        exchange.setProductCode(product.getProductCode());
        exchange.setProductName(product.getName());
        exchange.setProductImage(product.getImage());
        exchange.setPointsCost(cost);
        exchange.setPickupCode(String.valueOf(100000 + (int) (Math.random() * 900000)));
        exchange.setStatus("pending");
        iPointsExchangeService.save(exchange);
        notificationTemplateService.sendPointsExchangeSuccess(
                userId, exchangeNo, product.getName(), exchange.getPickupCode());
        return toExchangeVo(exchange);
    }

    @Override
    public AppPageVo<PointsExchangeVo> appRecords(Long userId, Integer page, Integer pageSize) {
        long current = page == null || page < 1 ? 1 : page;
        long size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        Page<PointsExchange> pg = new Page<>(current, size);
        QueryWrapper<PointsExchange> qw = new QueryWrapper<>();
        qw.lambda().eq(PointsExchange::getUserId, userId).orderByDesc(PointsExchange::getId);
        IPage<PointsExchange> result = iPointsExchangeService.page(pg, qw);
        List<PointsExchangeVo> list = result.getRecords().stream().map(this::toExchangeVo).collect(Collectors.toList());
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    @Override
    public AppPageVo<PointsLogVo> appLedger(Long userId, Integer direction, Integer page, Integer limit) {
        long current = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10 : limit;
        Page<PointsLog> pg = new Page<>(current, size);
        QueryWrapper<PointsLog> qw = new QueryWrapper<>();
        qw.lambda().eq(PointsLog::getUserId, userId);
        if (direction != null && (direction == 1 || direction == 2)) {
            qw.lambda().eq(PointsLog::getDirection, direction);
        }
        qw.lambda().orderByDesc(PointsLog::getId);
        IPage<PointsLog> result = iPointsLogService.page(pg, qw);
        List<PointsLogVo> list = result.getRecords().stream().map(this::toLogVo).collect(Collectors.toList());
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    private PointsLogVo toLogVo(PointsLog entity) {
        PointsLogVo vo = new PointsLogVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setUserId(entity.getUserId());
        return vo;
    }

    @Override
    public void saveProduct(PointsProductSaveBo bo) {
        if (StringUtils.isBlank(bo.getName())) {
            throw new BizException("商品名称不能为空");
        }
        if (StringUtils.isBlank(bo.getProductCode())) {
            bo.setProductCode("PP" + GenUtil.genOrderNo());
        }
        if (StringUtils.isBlank(bo.getCategoryCode()) && StringUtils.isNotBlank(bo.getCategoryName())) {
            bo.setCategoryCode(bo.getCategoryName());
        }
        long exists = iPointsProductService.count(new QueryWrapper<PointsProduct>().lambda()
                .eq(PointsProduct::getProductCode, bo.getProductCode()));
        if (exists > 0) {
            throw new BizException("商品编码已存在");
        }
        PointsProduct entity = new PointsProduct();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getExchangeCount() == null) {
            entity.setExchangeCount(0);
        }
        iPointsProductService.save(entity);
    }

    @Override
    public IPage<PointsProductVo> adminProductPage(PointsProductPageBo bo) {
        Page<PointsProduct> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<PointsProduct> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getProductCode())) {
            qw.lambda().like(PointsProduct::getProductCode, bo.getProductCode());
        }
        if (StringUtils.isNotBlank(bo.getName())) {
            qw.lambda().like(PointsProduct::getName, bo.getName());
        }
        if (StringUtils.isNotBlank(bo.getCategoryCode())) {
            qw.lambda().eq(PointsProduct::getCategoryCode, bo.getCategoryCode());
        }
        if (bo.getStatus() != null) {
            qw.lambda().eq(PointsProduct::getStatus, bo.getStatus());
        }
        qw.lambda().orderByDesc(PointsProduct::getId);
        return iPointsProductService.page(page, qw).convert(this::toProductVo);
    }

    @Override
    public PointsProductVo adminProductInfo(PointsProductInfoBo bo) {
        PointsProduct product = iPointsProductService.getById(bo.getId());
        if (product == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toProductVo(product);
    }

    @Override
    public void updateProduct(PointsProductUpdateBo bo) {
        PointsProduct entity = iPointsProductService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        BeanUtils.copyProperties(bo, entity);
        iPointsProductService.updateById(entity);
    }

    @Override
    public void deleteProduct(PointsProductInfoBo bo) {
        iPointsProductService.removeById(bo.getId());
    }

    @Override
    public IPage<PointsExchangeVo> adminExchangePage(PointsExchangePageBo bo) {
        Page<PointsExchange> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<PointsExchange> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getExchangeNo())) {
            qw.lambda().like(PointsExchange::getExchangeNo, bo.getExchangeNo());
        }
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            qw.lambda().like(PointsExchange::getUserPhone, bo.getUserPhone());
        }
        if (StringUtils.isNotBlank(bo.getStatus())) {
            qw.lambda().eq(PointsExchange::getStatus, bo.getStatus());
        }
        qw.lambda().orderByDesc(PointsExchange::getId);
        return iPointsExchangeService.page(page, qw).convert(this::toExchangeVo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void verifyExchange(PointsExchangeVerifyBo bo) {
        QueryWrapper<PointsExchange> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getExchangeNo())) {
            qw.lambda().eq(PointsExchange::getExchangeNo, bo.getExchangeNo());
        } else if (StringUtils.isNotBlank(bo.getPickupCode())) {
            qw.lambda().eq(PointsExchange::getPickupCode, bo.getPickupCode());
        } else {
            throw new BizException("请提供兑换单号或核销码");
        }
        PointsExchange exchange = iPointsExchangeService.getOne(qw.last("LIMIT 1"));
        if (exchange == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!"pending".equals(exchange.getStatus())) {
            throw new BizException("兑换单状态不可核销");
        }
        PointsExchange update = new PointsExchange();
        update.setId(exchange.getId());
        update.setStatus("done");
        update.setVerifyTime(LocalDateTime.now());
        iPointsExchangeService.updateById(update);
    }

    @Override
    public IPage<PointsLogVo> adminLedgerPage(PointsLogPageBo bo) {
        Page<PointsLog> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<PointsLog> qw = new QueryWrapper<>();
        if (bo.getUserId() != null) {
            qw.lambda().eq(PointsLog::getUserId, bo.getUserId());
        }
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<Long> userIds = iUserService.list(new QueryWrapper<UserEntity>().lambda()
                            .like(UserEntity::getPhone, bo.getUserPhone()))
                    .stream()
                    .map(UserEntity::getUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            if (userIds.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(PointsLog::getUserId, userIds);
        }
        if (bo.getDirection() != null && (bo.getDirection() == 1 || bo.getDirection() == 2)) {
            qw.lambda().eq(PointsLog::getDirection, bo.getDirection());
        }
        if (StringUtils.isNotBlank(bo.getSourceType())) {
            qw.lambda().eq(PointsLog::getSourceType, bo.getSourceType());
        }
        qw.lambda().orderByDesc(PointsLog::getId);
        IPage<PointsLog> result = iPointsLogService.page(page, qw);
        List<Long> ids = result.getRecords().stream()
                .map(PointsLog::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = new HashMap<>();
        if (!ids.isEmpty()) {
            iUserService.listByIds(ids).forEach((UserEntity u) -> {
                if (u != null && u.getUserId() != null) {
                    userMap.put(u.getUserId(), u);
                }
            });
        }
        return result.convert((PointsLog entity) -> {
            PointsLogVo vo = toLogVo(entity);
            UserEntity user = userMap.get(entity.getUserId());
            if (user != null) {
                vo.setUserPhone(user.getPhone());
                vo.setUserName(user.getUserName());
            }
            return vo;
        });
    }

    @Override
    public void adminAdjustPoints(PointsAdjustBo bo) {
        if (bo.getUserId() == null || bo.getPoints() == null || bo.getPoints() <= 0) {
            throw new BizException("参数无效");
        }
        String op = StringUtils.trimToEmpty(bo.getOperator()).toLowerCase();
        int delta;
        String title;
        if ("incr".equals(op)) {
            delta = bo.getPoints();
            title = "后台增加积分";
        } else if ("decr".equals(op)) {
            delta = -bo.getPoints();
            title = "后台扣除积分";
        } else {
            throw new BizException("操作类型须为 incr 或 decr");
        }
        String sourceId = "adj_" + GenUtil.genOrderNo();
        String remark = StringUtils.trimToNull(bo.getRemark());
        pointsAccountService.changePoints(
                bo.getUserId(),
                delta,
                PointsAccountService.SOURCE_ADMIN_ADJUST,
                sourceId,
                title,
                remark);
    }

    private PointsProductVo toProductVo(PointsProduct entity) {
        PointsProductVo vo = new PointsProductVo();
        vo.setId(entity.getId());
        vo.setProductCode(entity.getProductCode());
        vo.setName(entity.getName());
        vo.setCategoryCode(entity.getCategoryCode());
        vo.setCategoryName(entity.getCategoryName());
        vo.setImage(entity.getImage());
        vo.setPoints(entity.getPointsCost());
        vo.setPointsCost(entity.getPointsCost());
        vo.setStock(entity.getStock());
        vo.setExchangeCount(entity.getExchangeCount());
        vo.setDetail(entity.getDetailHtml());
        vo.setDetailHtml(entity.getDetailHtml());
        vo.setStatus(entity.getStatus());
        vo.setSort(entity.getSort());
        return vo;
    }

    private PointsExchangeVo toExchangeVo(PointsExchange entity) {
        PointsExchangeVo vo = new PointsExchangeVo();
        vo.setId(entity.getId());
        vo.setExchangeNo(entity.getExchangeNo());
        vo.setProductName(entity.getProductName());
        vo.setProductImage(entity.getProductImage());
        vo.setPoints(entity.getPointsCost());
        vo.setPickupCode(entity.getPickupCode());
        vo.setStatus(entity.getStatus());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUserPhone(entity.getUserPhone());
        return vo;
    }
}
