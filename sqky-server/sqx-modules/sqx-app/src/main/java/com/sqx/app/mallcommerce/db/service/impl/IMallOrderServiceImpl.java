package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.MallOrderMapper;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import org.springframework.stereotype.Service;

@Service
public class IMallOrderServiceImpl extends ServiceImpl<MallOrderMapper, MallOrder> implements IMallOrderService {
}
