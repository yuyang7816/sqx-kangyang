package com.sqx.app.communitybase.community.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.community.db.mapper.CommunityMapper;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import org.springframework.stereotype.Service;

@Service
public class ICommunityServiceImpl extends ServiceImpl<CommunityMapper, Community> implements ICommunityService {
}
