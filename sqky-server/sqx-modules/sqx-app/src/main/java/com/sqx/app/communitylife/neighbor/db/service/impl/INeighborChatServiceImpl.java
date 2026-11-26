package com.sqx.app.communitylife.neighbor.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitylife.neighbor.db.mapper.NeighborChatMapper;
import com.sqx.app.communitylife.neighbor.db.service.INeighborChatService;
import com.sqx.app.communitylife.neighbor.domain.entity.NeighborChat;
import org.springframework.stereotype.Service;

@Service
public class INeighborChatServiceImpl extends ServiceImpl<NeighborChatMapper, NeighborChat> implements INeighborChatService {
}
