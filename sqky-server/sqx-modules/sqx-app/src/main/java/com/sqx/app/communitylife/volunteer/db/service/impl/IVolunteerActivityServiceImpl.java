package com.sqx.app.communitylife.volunteer.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitylife.volunteer.db.mapper.VolunteerActivityMapper;
import com.sqx.app.communitylife.volunteer.db.service.IVolunteerActivityService;
import com.sqx.app.communitylife.volunteer.domain.entity.VolunteerActivity;
import org.springframework.stereotype.Service;

@Service
public class IVolunteerActivityServiceImpl extends ServiceImpl<VolunteerActivityMapper, VolunteerActivity> implements IVolunteerActivityService {
}
