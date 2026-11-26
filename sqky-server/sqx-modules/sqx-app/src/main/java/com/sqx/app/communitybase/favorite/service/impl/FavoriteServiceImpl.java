package com.sqx.app.communitybase.favorite.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.communitybase.favorite.db.service.IUserFavoriteService;
import com.sqx.app.communitybase.favorite.domain.entity.UserFavorite;
import com.sqx.app.communitybase.favorite.domain.vo.FavoriteVo;
import com.sqx.app.communitybase.favorite.service.FavoriteService;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Resource
    private IUserFavoriteService iUserFavoriteService;

    @Override
    public IPage<FavoriteVo> list(Long userId, String targetType, Integer page, Integer limit) {
        long pageNum = page == null || page < 1 ? 1L : page.longValue();
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<UserFavorite> p = PageUtil.initPage(pageNum, size);
        QueryWrapper<UserFavorite> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(UserFavorite::getUserId, userId)
                .eq(StringUtils.isNotBlank(targetType), UserFavorite::getTargetType, targetType)
                .orderByDesc(UserFavorite::getCreateTime);
        return iUserFavoriteService.page(p, qw).convert(this::toVo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean toggle(Long userId, String targetType, Long targetId, String targetTitle, String targetImage) {
        UserFavorite existing = iUserFavoriteService.getOne(new QueryWrapper<UserFavorite>().lambda()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTargetType, targetType)
                .eq(UserFavorite::getTargetId, targetId));
        if (existing != null) {
            iUserFavoriteService.removeById(existing.getId());
            return false;
        }
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setTargetType(targetType);
        favorite.setTargetId(targetId);
        favorite.setTargetTitle(targetTitle);
        favorite.setTargetImage(targetImage);
        iUserFavoriteService.save(favorite);
        return true;
    }

    @Override
    public boolean isFavorited(Long userId, String targetType, Long targetId) {
        if (userId == null || targetId == null || StringUtils.isBlank(targetType)) {
            return false;
        }
        return iUserFavoriteService.count(new QueryWrapper<UserFavorite>().lambda()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTargetType, targetType)
                .eq(UserFavorite::getTargetId, targetId)) > 0;
    }

    private FavoriteVo toVo(UserFavorite entity) {
        FavoriteVo vo = new FavoriteVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
