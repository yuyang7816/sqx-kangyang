package com.sqx.app.communitylife.neighbor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.neighbor.domain.bo.*;
import com.sqx.app.communitylife.neighbor.domain.vo.*;
import com.sqx.app.facade.domain.vo.AppPageVo;

import java.util.Map;

public interface NeighborService {

    Map<String, Object> publish(NeighborPublishBo bo, Long userId);

    /** 兼容旧调用（limit 默认 10） */
    default AppPageVo<NeighborPostVo> appList(String postType, String keyword, Integer page, Long userId, Long communityId) {
        return appList(postType, keyword, page, null, userId, communityId);
    }

    AppPageVo<NeighborPostVo> appList(String postType, String keyword, Integer page, Integer limit, Long userId, Long communityId);

    NeighborPostVo appDetail(String postCode, Long userId);

    NeighborContactVo contact(NeighborContactBo bo, Long userId);

    AppPageVo<NeighborChatVo> chatList(String postCode, Long peerUserId, Integer page, Integer limit, Long userId);

    NeighborChatVo chatSend(NeighborChatSendBo bo, Long userId);

    java.util.List<NeighborChatSessionVo> chatSessions(String postCode, Long userId);

    void chatMarkRead(NeighborChatReadBo bo, Long userId);

    long chatUnreadCount(Long userId);

    IPage<NeighborPostVo> adminPage(NeighborPostPageBo bo);

    void audit(NeighborAuditBo bo);

    /** 管理端邻里互助聊天：按会话（帖子+两人）聚合列表 */
    IPage<NeighborChatAdminVo> adminChatPage(NeighborChatPageBo bo);

    /** 管理端查看某一会话的全部消息 */
    java.util.List<NeighborChatAdminVo> adminChatMessages(NeighborChatSessionDetailBo bo);
}
