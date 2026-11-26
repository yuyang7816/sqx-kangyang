package com.sqx.app.homeaggregation.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.homeaggregation.db.mapper.HotSearchKeywordMapper;
import com.sqx.app.homeaggregation.db.service.IHotSearchKeywordService;
import com.sqx.app.homeaggregation.domain.entity.HotSearchKeyword;
import org.springframework.stereotype.Service;

@Service
public class IHotSearchKeywordServiceImpl extends ServiceImpl<HotSearchKeywordMapper, HotSearchKeyword> implements IHotSearchKeywordService {
}
