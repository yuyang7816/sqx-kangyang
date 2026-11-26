package com.sqx.app.communitylife.neighbor.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitylife.neighbor.db.mapper.NeighborPostMapper;
import com.sqx.app.communitylife.neighbor.db.service.INeighborPostService;
import com.sqx.app.communitylife.neighbor.domain.entity.NeighborPost;
import org.springframework.stereotype.Service;

@Service
public class INeighborPostServiceImpl extends ServiceImpl<NeighborPostMapper, NeighborPost> implements INeighborPostService {
}
