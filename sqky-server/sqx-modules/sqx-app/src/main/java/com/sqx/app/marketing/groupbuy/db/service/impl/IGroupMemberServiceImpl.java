package com.sqx.app.marketing.groupbuy.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.groupbuy.db.mapper.GroupMemberMapper;
import com.sqx.app.marketing.groupbuy.db.service.IGroupMemberService;
import com.sqx.app.marketing.groupbuy.domain.entity.GroupMember;
import org.springframework.stereotype.Service;

@Service
public class IGroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember> implements IGroupMemberService {
}
