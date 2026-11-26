package com.sqx.app.base.pay.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.pay.business.service.BusinessService;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/21
 */
@Slf4j
@Service
public class BusinessServiceImpl implements BusinessService {

    private static final List<String> MALL_BUSINESS_TYPES = Arrays.asList(
            BusinessType.MALL.getCode(),
            BusinessType.CANTEEN.getCode(),
            BusinessType.SERVICE.getCode(),
            BusinessType.GROUPBUY.getCode()
    );

    @Resource
    private IMallOrderService iMallOrderService;

    @Override
    public void process(BusinessParam param) {
        if (!isMallBusinessType(param.getBusinessType())) {
            log.info("非商城类支付业务, businessType={}", param.getBusinessType());
            return;
        }
        if (StringUtils.isBlank(param.getOrderNo())) {
            throw new BizException("订单号不能为空");
        }
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, param.getOrderNo())
                .last("LIMIT 1"));
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            throw new BizException("订单状态不可支付");
        }
        param.setAmount(order.getPayAmount());
        if (param.getUserId() == null) {
            param.setUserId(order.getUserId());
        }
    }

    private boolean isMallBusinessType(String businessType) {
        return businessType != null && MALL_BUSINESS_TYPES.contains(businessType);
    }
}
