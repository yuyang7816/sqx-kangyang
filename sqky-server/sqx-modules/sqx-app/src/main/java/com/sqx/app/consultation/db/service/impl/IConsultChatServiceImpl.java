package com.sqx.app.consultation.db.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consultation.db.mapper.ConsultChatMapper;
import com.sqx.app.consultation.db.service.IConsultChatService;
import com.sqx.app.consultation.domain.entity.ConsultChat;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IConsultChatServiceImpl extends ServiceImpl<ConsultChatMapper, ConsultChat> implements IConsultChatService {

    @Override
    public Map<Long, Integer> countUnreadByConsultIds(Long receiverUserId, Collection<Long> consultIds) {
        if (receiverUserId == null || consultIds == null || consultIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return list(new QueryWrapper<ConsultChat>().lambda()
                .select(ConsultChat::getConsultId)
                .eq(ConsultChat::getReceiverUserId, receiverUserId)
                .eq(ConsultChat::getReadStatus, 0)
                .in(ConsultChat::getConsultId, consultIds))
                .stream()
                .collect(Collectors.groupingBy(
                        ConsultChat::getConsultId,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
    }

    @Override
    public void markConsultRead(Long receiverUserId, Long consultId) {
        if (receiverUserId == null || consultId == null) {
            return;
        }
        ConsultChat update = new ConsultChat();
        update.setReadStatus(1);
        update(update, new QueryWrapper<ConsultChat>().lambda()
                .eq(ConsultChat::getConsultId, consultId)
                .eq(ConsultChat::getReceiverUserId, receiverUserId)
                .eq(ConsultChat::getReadStatus, 0));
    }

    @Override
    public int countUnreadByReceiver(Long receiverUserId) {
        if (receiverUserId == null) {
            return 0;
        }
        return (int) count(new QueryWrapper<ConsultChat>().lambda()
                .eq(ConsultChat::getReceiverUserId, receiverUserId)
                .eq(ConsultChat::getReadStatus, 0));
    }
}
