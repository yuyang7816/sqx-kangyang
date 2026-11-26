package com.sqx.app.communitybase.favorite.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.favorite.db.mapper.UserFavoriteMapper;
import com.sqx.app.communitybase.favorite.db.service.IUserFavoriteService;
import com.sqx.app.communitybase.favorite.domain.entity.UserFavorite;
import org.springframework.stereotype.Service;

@Service
public class IUserFavoriteServiceImpl extends ServiceImpl<UserFavoriteMapper, UserFavorite> implements IUserFavoriteService {
}
