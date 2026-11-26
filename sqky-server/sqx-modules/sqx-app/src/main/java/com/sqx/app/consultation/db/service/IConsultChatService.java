package com.sqx.app.consultation.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.consultation.domain.entity.ConsultChat;

import java.util.Collection;
import java.util.Map;

public interface IConsultChatService extends IService<ConsultChat> {

    /** 按问诊统计当前用户未读消息数 */
    Map<Long, Integer> countUnreadByConsultIds(Long receiverUserId, Collection<Long> consultIds);

    /** 将指定问诊下发给当前用户的消息标记为已读 */
    void markConsultRead(Long receiverUserId, Long consultId);

    /** 统计当前用户作为接收方的未读消息总数 */
    int countUnreadByReceiver(Long receiverUserId);
}
