package com.sqx.app.communitybase.favorite.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitybase.favorite.domain.vo.FavoriteVo;

public interface FavoriteService {

    IPage<FavoriteVo> list(Long userId, String targetType, Integer page, Integer limit);

    boolean toggle(Long userId, String targetType, Long targetId, String targetTitle, String targetImage);

    boolean isFavorited(Long userId, String targetType, Long targetId);
}
