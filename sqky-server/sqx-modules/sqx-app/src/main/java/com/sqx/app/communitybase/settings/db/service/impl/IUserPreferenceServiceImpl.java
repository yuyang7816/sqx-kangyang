package com.sqx.app.communitybase.settings.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.settings.db.mapper.UserPreferenceMapper;
import com.sqx.app.communitybase.settings.db.service.IUserPreferenceService;
import com.sqx.app.communitybase.settings.domain.entity.UserPreference;
import org.springframework.stereotype.Service;

@Service
public class IUserPreferenceServiceImpl extends ServiceImpl<UserPreferenceMapper, UserPreference> implements IUserPreferenceService {
}
