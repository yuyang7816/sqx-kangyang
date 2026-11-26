package com.sqx.app.marketing.member.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.member.db.mapper.MemberLevelMapper;
import com.sqx.app.marketing.member.db.service.IMemberLevelService;
import com.sqx.app.marketing.member.domain.entity.MemberLevel;
import org.springframework.stereotype.Service;

@Service
public class IMemberLevelServiceImpl extends ServiceImpl<MemberLevelMapper, MemberLevel> implements IMemberLevelService {
}
