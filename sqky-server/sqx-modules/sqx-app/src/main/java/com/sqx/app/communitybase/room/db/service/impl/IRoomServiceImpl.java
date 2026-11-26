package com.sqx.app.communitybase.room.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.room.db.mapper.RoomMapper;
import com.sqx.app.communitybase.room.db.service.IRoomService;
import com.sqx.app.communitybase.room.domain.entity.Room;
import org.springframework.stereotype.Service;

@Service
public class IRoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements IRoomService {
}
