package com.sqx.app.marketing.groupbuy.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.groupbuy.db.mapper.GroupBuyMapper;
import com.sqx.app.marketing.groupbuy.db.service.IGroupBuyService;
import com.sqx.app.marketing.groupbuy.domain.entity.GroupBuy;
import org.springframework.stereotype.Service;

@Service
public class IGroupBuyServiceImpl extends ServiceImpl<GroupBuyMapper, GroupBuy> implements IGroupBuyService {
}
