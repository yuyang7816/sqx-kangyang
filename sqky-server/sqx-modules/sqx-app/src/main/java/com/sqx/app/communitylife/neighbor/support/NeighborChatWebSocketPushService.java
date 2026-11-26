package com.sqx.app.communitylife.neighbor.support;

import com.alibaba.fastjson2.JSON;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborChatVo;
import com.sqx.common.websocket.utils.WebSocketUtils;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/** 邻里咨询 WebSocket 实时推送 */
@Service
public class NeighborChatWebSocketPushService {

    public void pushNewMessage(Long receiverUserId, NeighborChatVo vo) {
        if (receiverUserId == null || vo == null) {
            return;
        }
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("biz", "neighbor_chat");
        envelope.put("postCode", vo.getPostCode());
        envelope.put("peerUserId", vo.getPeerUserId());
        envelope.put("payload", vo);
        WebSocketUtils.sendMessage(receiverUserId, JSON.toJSONString(envelope));
    }
}
