package com.sqx.app.base.messages.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.facade.domain.vo.AppMessageVo;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.bo.MessagesInfoBo;
import com.sqx.app.base.messages.domain.bo.MessagesPageBo;
import com.sqx.app.base.messages.domain.bo.MessagesSaveBo;
import com.sqx.app.base.messages.domain.bo.MessagesUpdateBo;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.base.messages.domain.vo.MessagesVo;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 消息信息表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-15 16:28:04
 */
@Service
public class MessagesServiceImpl implements MessagesService {

    @Resource
    private IMessagesService iMessagesService;
    @Resource
    private IUserService iUserService;

    @Override
    public void saveInfo(MessagesSaveBo messagesSaveBo) {
        Messages messages = new Messages();
        BeanUtils.copyProperties(messagesSaveBo, messages);
        if (messages.getUserId() == null && StringUtils.isNotBlank(messagesSaveBo.getPhone())) {
            UserEntity user = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                    .eq(UserEntity::getPhone, messagesSaveBo.getPhone().trim())
                    .last("LIMIT 1"));
            if (user == null) {
                throw new BizException("该手机号未注册");
            }
            messages.setUserId(user.getUserId());
        }
        if (messages.getUserId() == null) {
            throw new BizException("请填写接收用户手机号");
        }
        if (messages.getType() == null) {
            messages.setType(2);
        }
        if (StringUtils.isBlank(messages.getMsgCategory())) {
            messages.setMsgCategory("system");
        }
        if (messages.getIsRead() == null) {
            messages.setIsRead(0);
        }
        iMessagesService.save(messages);
    }

    @Override
    public IPage<MessagesVo> pageInfo(MessagesPageBo messagesPageBo) {
        Page<Messages> initPage = PageUtil.initPage(messagesPageBo.getPage(), messagesPageBo.getLimit());

        IPage<MessagesVo> voIPage = iMessagesService.pageInfo(initPage, messagesPageBo);
        return voIPage;
    }

    @Override
    public MessagesVo info(MessagesInfoBo messagesInfoBo) {
        Messages messages = iMessagesService.getById(messagesInfoBo.getId());
        if (Objects.isNull(messages)) {
            throw new BizException("信息不存在");
        }

        MessagesVo vo = new MessagesVo();
        BeanUtils.copyProperties(messages, vo);
        return vo;
    }

    @Override
    public void updateInfo(MessagesUpdateBo messagesUpdateBo) {
        Messages messages = new Messages();
        BeanUtils.copyProperties(messagesUpdateBo, messages);

        iMessagesService.updateById(messages);
    }

    @Override
    public void delete(MessagesInfoBo messagesInfoBo) {
        iMessagesService.removeById(messagesInfoBo.getId());
    }

    @Override
    public IPage<MessagesVo> listForUser(Long userId, Integer type, Integer page, Integer limit) {
        MessagesPageBo bo = new MessagesPageBo();
        bo.setUserId(userId);
        bo.setType(type);
        bo.setPage(page != null ? page.longValue() : 1L);
        bo.setLimit(limit != null ? limit.longValue() : 10L);
        return pageInfo(bo);
    }

    @Override
    public AppPageVo<AppMessageVo> listForUserApp(Long userId, String category, Integer page, Integer limit) {
        int pageNum = page != null && page > 0 ? page : 1;
        int size = limit == null || limit < 1 ? 10 : limit;
        MessagesPageBo bo = new MessagesPageBo();
        bo.setUserId(userId);
        bo.setType(2);
        String tab = org.apache.commons.lang3.StringUtils.trimToEmpty(category);
        if ("health".equals(tab)) {
            bo.setMsgCategory("health");
            bo.setExcludeBizType("relative_bind");
        } else if ("order".equals(tab)) {
            bo.setMsgCategory("order");
        } else if ("system".equals(tab)) {
            bo.setMsgCategoryTab("system");
        }
        bo.setPage((long) pageNum);
        bo.setLimit((long) size);
        IPage<MessagesVo> pageResult = pageInfo(bo);
        List<AppMessageVo> list = pageResult.getRecords().stream()
                .map(this::toAppMessageVo)
                .collect(java.util.stream.Collectors.toList());
        return AppPageVo.of(list, pageResult.getTotal(), (long) pageNum, (long) size);
    }

    private AppMessageVo toAppMessageVo(MessagesVo vo) {
        AppMessageVo item = new AppMessageVo();
        item.setId(vo.getId());
        item.setTitle(vo.getTitle());
        item.setContent(vo.getContent());
        item.setSummary(truncate(vo.getContent(), 80));
        item.setCreateTime(vo.getCreateTime());
        item.setIsRead(vo.getIsRead() != null && vo.getIsRead() == 1);
        item.setSubType(vo.getBizType());
        String category = vo.getMsgCategory();
        if ("relative_bind".equals(vo.getBizType())) {
            category = "system";
        } else if (org.apache.commons.lang3.StringUtils.isBlank(category)) {
            category = "system";
        }
        item.setType(category);
        if ("activity".equals(category) && vo.getDataId() != null) {
            item.setActivityId(vo.getDataId());
        }
        if ("order".equals(category) && vo.getDataId() != null) {
            item.setOrderId(String.valueOf(vo.getDataId()));
        }
        if ("health".equals(category) && vo.getDataId() != null) {
            item.setTargetId(String.valueOf(vo.getDataId()));
        }
        if ("consultation".equals(category) && vo.getDataId() != null) {
            item.setTargetId(String.valueOf(vo.getDataId()));
        }
        if ("relative_bind".equals(vo.getBizType()) && vo.getDataId() != null) {
            item.setRequestId(String.valueOf(vo.getDataId()));
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(vo.getUrl())) {
            item.setUrl(vo.getUrl());
        }
        return item;
    }

    private String truncate(String content, int max) {
        if (content == null) {
            return "";
        }
        String plain = content.replaceAll("<[^>]+>", "");
        return plain.length() <= max ? plain : plain.substring(0, max) + "...";
    }

    @Override
    public Long unreadCount(Long userId) {
        return iMessagesService.count(new QueryWrapper<Messages>().lambda()
                .eq(Messages::getUserId, userId)
                .eq(Messages::getIsRead, 0));
    }

    @Override
    public void markRead(Long userId, Long id) {
        Messages message = iMessagesService.getById(id);
        if (message == null || !userId.equals(message.getUserId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Messages update = new Messages();
        update.setId(id);
        update.setIsRead(1);
        iMessagesService.updateById(update);
    }

    @Override
    public void markReadAll(Long userId) {
        Messages update = new Messages();
        update.setIsRead(1);
        iMessagesService.update(update, new QueryWrapper<Messages>().lambda()
                .eq(Messages::getUserId, userId)
                .eq(Messages::getIsRead, 0));
    }
}
