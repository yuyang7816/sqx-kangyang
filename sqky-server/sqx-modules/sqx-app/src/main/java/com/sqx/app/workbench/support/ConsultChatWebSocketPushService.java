package com.sqx.app.workbench.support;

import com.alibaba.fastjson2.JSON;
import com.sqx.app.workbench.domain.vo.ConsultChatVo;
import com.sqx.common.websocket.utils.WebSocketUtils;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 医患聊天 WebSocket 实时推送
 */
@Service
public class ConsultChatWebSocketPushService {

    public void pushNewMessage(Long receiverUserId, ConsultChatVo vo) {
        if (receiverUserId == null || vo == null) {
            return;
        }
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("biz", "consult_chat");
        envelope.put("consultId", vo.getConsultId());
        envelope.put("payload", vo);
        WebSocketUtils.sendMessage(receiverUserId, JSON.toJSONString(envelope));
    }
}
