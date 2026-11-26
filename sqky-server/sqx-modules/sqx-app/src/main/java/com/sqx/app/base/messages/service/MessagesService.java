package com.sqx.app.base.messages.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.messages.domain.bo.MessagesInfoBo;
import com.sqx.app.base.messages.domain.bo.MessagesPageBo;
import com.sqx.app.base.messages.domain.bo.MessagesSaveBo;
import com.sqx.app.base.messages.domain.bo.MessagesUpdateBo;
import com.sqx.app.base.messages.domain.vo.MessagesVo;
import com.sqx.app.facade.domain.vo.AppMessageVo;
import com.sqx.app.facade.domain.vo.AppPageVo;

/**
 * 消息信息表 服务类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-15 16:28:04
 */
public interface MessagesService {

    void saveInfo(MessagesSaveBo messagesSaveBo);

    IPage<MessagesVo> pageInfo(MessagesPageBo messagesPageBo);

    MessagesVo info(MessagesInfoBo messagesInfoBo);

    void updateInfo(MessagesUpdateBo messagesUpdateBo);

    void delete(MessagesInfoBo messagesInfoBo);

    IPage<MessagesVo> listForUser(Long userId, Integer type, Integer page, Integer limit);

    AppPageVo<AppMessageVo> listForUserApp(Long userId, String category, Integer page, Integer limit);

    Long unreadCount(Long userId);

    void markRead(Long userId, Long id);

    void markReadAll(Long userId);
}
