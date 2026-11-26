package com.sqx.app.homeaggregation.service;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.homeaggregation.domain.vo.HomeConfigVo;
import com.sqx.app.homeaggregation.domain.vo.SearchResultVo;

import java.util.List;

public interface HomeAggregationService {

    HomeConfigVo getHomeConfig(Long userId);

    List<String> hotSearchKeywords();

    AppPageVo<SearchResultVo> search(String keyword, String scope, Integer page, Integer limit, Long userId, Long communityId);
}
