package com.sqx.app.communitylife.repair.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitylife.repair.db.service.IRepairOrderService;
import com.sqx.app.communitylife.repair.domain.bo.RepairHandleBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairOrderPageBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairSubmitBo;
import com.sqx.app.communitylife.repair.domain.entity.RepairOrder;
import com.sqx.app.communitylife.repair.domain.vo.RepairOrderVo;
import com.sqx.app.communitylife.repair.service.RepairService;
import com.sqx.app.facade.domain.vo.AppPageVo;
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
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RepairServiceImpl implements RepairService {

    @Resource
    private IRepairOrderService iRepairOrderService;
    @Resource
    private IUserService iUserService;
    @Resource
    private NotificationTemplateService notificationTemplateService;

    @Override
    public String submit(RepairSubmitBo bo, Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null || user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再提交报修");
        }
        RepairOrder entity = new RepairOrder();
        entity.setOrderNo("RP" + GenUtil.genOrderNo());
        entity.setUserId(userId);
        entity.setCommunityId(user.getCommunityId());
        entity.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
        entity.setUserPhone(user.getPhone());
        entity.setRepairType(bo.getRepairType());
        entity.setLocation(bo.getLocation());
        entity.setDescription(bo.getDescription());
        if (bo.getImages() != null && !bo.getImages().isEmpty()) {
            entity.setImages(JSON.toJSONString(bo.getImages()));
        }
        entity.setContactPhone(bo.getContactPhone());
        entity.setStatus(1);
        iRepairOrderService.save(entity);
        return entity.getOrderNo();
    }

    @Override
    public AppPageVo<RepairOrderVo> appList(Integer status, Integer page, Integer limit, Long userId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<RepairOrder> p = new Page<>(pageNum, size);
        QueryWrapper<RepairOrder> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(RepairOrder::getUserId, userId)
                .eq(status != null, RepairOrder::getStatus, status)
                .orderByDesc(RepairOrder::getCreateTime);
        IPage<RepairOrder> entityPage = iRepairOrderService.page(p, qw);
        List<RepairOrderVo> list = entityPage.getRecords().stream()
                .map(this::toVo)
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public IPage<RepairOrderVo> adminPage(RepairOrderPageBo bo) {
        Page<RepairOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<RepairOrder> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), RepairOrder::getOrderNo, bo.getOrderNo())
                .eq(StringUtils.isNotBlank(bo.getRepairType()), RepairOrder::getRepairType, bo.getRepairType())
                .eq(Objects.nonNull(bo.getStatus()), RepairOrder::getStatus, bo.getStatus())
                .eq(Objects.nonNull(bo.getCommunityId()), RepairOrder::getCommunityId, bo.getCommunityId())
                .like(StringUtils.isNotBlank(bo.getUserPhone()), RepairOrder::getUserPhone, bo.getUserPhone())
                .orderByDesc(RepairOrder::getCreateTime);
        return iRepairOrderService.page(page, qw).convert(this::toVo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(RepairHandleBo bo) {
        RepairOrder entity = iRepairOrderService.getOne(new QueryWrapper<RepairOrder>().lambda()
                .eq(RepairOrder::getOrderNo, bo.getOrderNo())
                .last("LIMIT 1"));
        if (entity == null) {
            throw new BizException(AppError.REPAIR_ORDER_NOT_FOUND);
        }
        if (bo.getStatus() == null || (bo.getStatus() != 2 && bo.getStatus() != 3)) {
            throw new BizException("工单状态无效，仅支持处理中或已完成");
        }
        if (bo.getStatus() == 3 && entity.getStatus() != null && entity.getStatus() == 1) {
            throw new BizException("请先将工单设为处理中");
        }
        RepairOrder update = new RepairOrder();
        update.setId(entity.getId());
        update.setStatus(bo.getStatus());
        update.setHandlerName(bo.getHandlerName());
        update.setHandleRemark(bo.getHandleRemark());
        if (bo.getStatus() == 3) {
            update.setHandleTime(LocalDateTime.now());
        }
        iRepairOrderService.updateById(update);
        notificationTemplateService.sendRepairStatusUpdate(
                entity.getUserId(), entity.getOrderNo(), bo.getStatus(), bo.getHandleRemark());
    }

    private RepairOrderVo toVo(RepairOrder entity) {
        RepairOrderVo vo = new RepairOrderVo();
        // images 字段类型不一致（实体 String / VO List），须排除后单独解析
        BeanUtils.copyProperties(entity, vo, "images");
        vo.setImages(parseImages(entity.getImages()));
        vo.setStatusLabel(mapStatusLabel(entity.getStatus()));
        if (entity.getUserId() != null) {
            UserEntity user = iUserService.getById(entity.getUserId());
            if (user != null) {
                vo.setUserAvatar(user.getAvatar());
                if (StringUtils.isBlank(vo.getUserName())) {
                    vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
                }
                if (StringUtils.isBlank(vo.getUserPhone())) {
                    vo.setUserPhone(user.getPhone());
                }
            }
        }
        return vo;
    }

    private List<String> parseImages(String raw) {
        if (StringUtils.isBlank(raw)) {
            return Collections.emptyList();
        }
        String text = raw.trim();
        try {
            List<String> list = JSON.parseArray(text, String.class);
            if (list != null && !list.isEmpty()) {
                return list.stream()
                        .filter(StringUtils::isNotBlank)
                        .map(String::trim)
                        .collect(Collectors.toList());
            }
        } catch (Exception ignored) {
            // 兼容单 URL / 逗号分隔
        }
        if (text.startsWith("http") || text.startsWith("/") || text.startsWith("data:")) {
            return Collections.singletonList(text);
        }
        if (text.contains(",")) {
            return java.util.Arrays.stream(text.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private String mapStatusLabel(Integer status) {
        if (status == null) {
            return "待处理";
        }
        switch (status) {
            case 2:
                return "处理中";
            case 3:
                return "已完成";
            default:
                return "待处理";
        }
    }
}
