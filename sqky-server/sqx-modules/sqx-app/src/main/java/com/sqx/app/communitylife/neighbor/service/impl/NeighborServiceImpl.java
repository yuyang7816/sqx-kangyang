package com.sqx.app.communitylife.neighbor.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitylife.neighbor.db.service.INeighborChatService;
import com.sqx.app.communitylife.neighbor.db.service.INeighborPostService;
import com.sqx.app.communitylife.neighbor.domain.bo.*;
import com.sqx.app.communitylife.neighbor.domain.entity.NeighborChat;
import com.sqx.app.communitylife.neighbor.domain.entity.NeighborPost;
import com.sqx.app.communitylife.neighbor.domain.vo.*;
import com.sqx.app.communitylife.neighbor.service.NeighborService;
import com.sqx.app.communitylife.neighbor.support.NeighborChatWebSocketPushService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.utils.BaiDuUtils;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NeighborServiceImpl implements NeighborService {

    @Resource
    private INeighborPostService iNeighborPostService;
    @Resource
    private INeighborChatService iNeighborChatService;
    @Resource
    private IUserService iUserService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private NeighborChatWebSocketPushService neighborChatWebSocketPushService;
    @Resource
    private BaiDuUtils baiDuUtils;

    @Override
    public Map<String, Object> publish(NeighborPublishBo bo, Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (user.getRealnameStatus() == null || user.getRealnameStatus() != 2) {
            throw new BizException(AppError.REALNAME_REQUIRED);
        }
        if (user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再发布邻里信息");
        }

        List<String> images = bo.getImages() == null ? Collections.emptyList() : bo.getImages();
        int auditStatus = 0;
        String auditRemark = null;
        LocalDateTime auditTime = null;

        if (baiDuUtils.isAutoAuditEnabled()) {
            String text = StringUtils.defaultString(bo.getTitle()) + "\n" + StringUtils.defaultString(bo.getDescription());
            BaiDuUtils.CensorResult textResult = baiDuUtils.censorText(text);
            BaiDuUtils.CensorResult imgResult = baiDuUtils.censorImages(images);
            if (textResult == BaiDuUtils.CensorResult.REJECT || imgResult == BaiDuUtils.CensorResult.REJECT) {
                throw new BizException("内容未通过安全审核，请修改后再发布");
            }
            if (textResult == BaiDuUtils.CensorResult.PASS && imgResult == BaiDuUtils.CensorResult.PASS) {
                auditStatus = 1;
                auditRemark = "百度云自动审核通过";
                auditTime = LocalDateTime.now();
            } else {
                // 接口异常：转人工审核
                auditStatus = 0;
                auditRemark = "百度云审核暂不可用，已转人工审核";
            }
        }

        NeighborPost entity = new NeighborPost();
        entity.setPostCode("NP" + GenUtil.genOrderNo());
        entity.setUserId(userId);
        entity.setCommunityId(user.getCommunityId());
        entity.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
        entity.setUserPhone(user.getPhone());
        entity.setPostType(bo.getPostType());
        entity.setTitle(bo.getTitle());
        entity.setDescription(bo.getDescription());
        entity.setPrice(bo.getPrice());
        if (!images.isEmpty()) {
            entity.setImages(JSON.toJSONString(images));
        }
        entity.setAuditStatus(auditStatus);
        entity.setAuditRemark(auditRemark);
        entity.setAuditTime(auditTime);
        entity.setViewCount(0);
        entity.setStatus(1);
        iNeighborPostService.save(entity);

        Map<String, Object> data = new HashMap<>(4);
        data.put("postCode", entity.getPostCode());
        data.put("auditStatus", auditStatus);
        data.put("autoPublished", auditStatus == 1);
        return data;
    }

    @Override
    public AppPageVo<NeighborPostVo> appList(String postType, String keyword, Integer page, Integer limit, Long userId, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        if (communityId == null) {
            return AppPageVo.of(Collections.emptyList(), 0L, (long) pageNum, size);
        }
        Page<NeighborPost> p = new Page<>(pageNum, size);
        QueryWrapper<NeighborPost> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(NeighborPost::getAuditStatus, 1)
                .eq(NeighborPost::getStatus, 1)
                .eq(NeighborPost::getCommunityId, communityId)
                .eq(StringUtils.isNotBlank(postType), NeighborPost::getPostType, postType)
                .like(StringUtils.isNotBlank(keyword), NeighborPost::getTitle, keyword)
                .orderByDesc(NeighborPost::getCreateTime);
        IPage<NeighborPost> entityPage = iNeighborPostService.page(p, qw);
        List<NeighborPostVo> list = entityPage.getRecords().stream()
                .map(e -> toVo(e, userId))
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public NeighborPostVo appDetail(String postCode, Long userId) {
        NeighborPost entity = getByPostCode(postCode);
        if (entity == null || !Objects.equals(entity.getStatus(), 1)) {
            throw new BizException(AppError.NEIGHBOR_POST_NOT_FOUND);
        }
        boolean isOwner = userId != null && Objects.equals(entity.getUserId(), userId);
        if (!isOwner && !Objects.equals(entity.getAuditStatus(), 1)) {
            throw new BizException(AppError.NEIGHBOR_POST_NOT_APPROVED);
        }
        NeighborPost update = new NeighborPost();
        update.setId(entity.getId());
        update.setViewCount((entity.getViewCount() == null ? 0 : entity.getViewCount()) + 1);
        iNeighborPostService.updateById(update);
        entity.setViewCount(update.getViewCount());
        return toVo(entity, userId);
    }

    @Override
    public NeighborContactVo contact(NeighborContactBo bo, Long userId) {
        NeighborPost entity = getApprovedPost(bo.getPostCode());
        if (Objects.equals(entity.getUserId(), userId)) {
            throw new BizException("不能联系自己发布的信息");
        }
        NeighborContactVo vo = new NeighborContactVo();
        vo.setPostCode(entity.getPostCode());
        vo.setPublisherUserId(entity.getUserId());
        vo.setPublisherName(entity.getUserName());
        vo.setPublisherPhone(maskPhone(entity.getUserPhone()));
        vo.setTitle(entity.getTitle());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    @Override
    public AppPageVo<NeighborChatVo> chatList(String postCode, Long peerUserId, Integer page, Integer limit, Long userId) {
        long size = limit == null || limit < 1 ? 50L : limit.longValue();
        NeighborPost post = getApprovedPost(postCode);
        Long peerId = resolvePeerUserId(post, peerUserId, userId);
        if (peerId == null) {
            return AppPageVo.of(Collections.emptyList(), 0L, 1, size);
        }
        int pageNum = page == null || page < 1 ? 1 : page;
        Page<NeighborChat> p = new Page<>(pageNum, size);
        QueryWrapper<NeighborChat> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(NeighborChat::getPostCode, postCode)
                .and(w -> w
                        .and(a -> a.eq(NeighborChat::getSenderUserId, userId)
                                .eq(NeighborChat::getReceiverUserId, peerId))
                        .or(b -> b.eq(NeighborChat::getSenderUserId, peerId)
                                .eq(NeighborChat::getReceiverUserId, userId)))
                .orderByAsc(NeighborChat::getCreateTime);
        IPage<NeighborChat> chatPage = iNeighborChatService.page(p, qw);
        Set<Long> senderIds = chatPage.getRecords().stream()
                .map(NeighborChat::getSenderUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> senderMap = loadUserMap(senderIds);
        List<NeighborChatVo> list = chatPage.getRecords().stream()
                .map(c -> toChatVo(c, userId, senderMap))
                .collect(Collectors.toList());
        return AppPageVo.of(list, chatPage.getTotal(), pageNum, size);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public NeighborChatVo chatSend(NeighborChatSendBo bo, Long userId) {
        NeighborPost post = getApprovedPost(bo.getPostCode());
        UserEntity sender = iUserService.getById(userId);
        Long receiverUserId;
        if (Objects.equals(post.getUserId(), userId)) {
            if (bo.getPeerUserId() == null) {
                throw new BizException("请选择咨询对象");
            }
            if (Objects.equals(bo.getPeerUserId(), userId)) {
                throw new BizException("不能给自己发消息");
            }
            long involved = iNeighborChatService.count(new QueryWrapper<NeighborChat>().lambda()
                    .eq(NeighborChat::getPostCode, post.getPostCode())
                    .and(w -> w
                            .and(a -> a.eq(NeighborChat::getSenderUserId, userId)
                                    .eq(NeighborChat::getReceiverUserId, bo.getPeerUserId()))
                            .or(b -> b.eq(NeighborChat::getSenderUserId, bo.getPeerUserId())
                                    .eq(NeighborChat::getReceiverUserId, userId))));
            if (involved == 0) {
                throw new BizException("暂无该用户的咨询记录");
            }
            receiverUserId = bo.getPeerUserId();
        } else {
            receiverUserId = post.getUserId();
        }
        int messageType = bo.getMessageType() == null ? 1 : bo.getMessageType();
        if (messageType != 1 && messageType != 2 && messageType != 3 && messageType != 4) {
            throw new BizException("不支持的消息类型");
        }
        String content = StringUtils.trimToEmpty(bo.getContent());
        if (StringUtils.isBlank(content)) {
            throw new BizException(messageType == 1 ? "消息内容不能为空" : "请先上传文件");
        }
        if (content.length() > 2000) {
            throw new BizException("消息过长");
        }
        UserEntity receiver = iUserService.getById(receiverUserId);
        NeighborChat chat = new NeighborChat();
        chat.setChatCode("NC" + GenUtil.genOrderNo());
        chat.setPostId(post.getId());
        chat.setPostCode(post.getPostCode());
        chat.setSenderUserId(userId);
        chat.setSenderName(sender != null ? StringUtils.defaultIfBlank(sender.getRealName(), sender.getUserName()) : "");
        chat.setReceiverUserId(receiverUserId);
        chat.setReceiverName(receiver != null
                ? StringUtils.defaultIfBlank(receiver.getRealName(), receiver.getUserName())
                : post.getUserName());
        chat.setContent(content);
        chat.setMessageType(messageType);
        chat.setReadStatus(0);
        iNeighborChatService.save(chat);
        NeighborChat saved = iNeighborChatService.getById(chat.getId());
        NeighborChat persisted = saved != null ? saved : chat;

        NeighborChatVo selfVo = toChatVo(persisted, userId, sender);
        NeighborChatVo peerVo = toChatVo(persisted, receiverUserId, sender);
        neighborChatWebSocketPushService.pushNewMessage(receiverUserId, peerVo);
        return selfVo;
    }

    @Override
    public List<NeighborChatSessionVo> chatSessions(String postCode, Long userId) {
        QueryWrapper<NeighborChat> qw = new QueryWrapper<>();
        qw.lambda()
                .and(w -> w.eq(NeighborChat::getSenderUserId, userId)
                        .or().eq(NeighborChat::getReceiverUserId, userId))
                .eq(StringUtils.isNotBlank(postCode), NeighborChat::getPostCode, postCode)
                .orderByDesc(NeighborChat::getCreateTime)
                .last("LIMIT 800");
        List<NeighborChat> chats = iNeighborChatService.list(qw);
        Map<String, NeighborChatSessionVo> sessionMap = new LinkedHashMap<>();
        Set<String> postCodes = new HashSet<>();
        Set<Long> peerIds = new HashSet<>();
        for (NeighborChat c : chats) {
            Long peerId = Objects.equals(c.getSenderUserId(), userId)
                    ? c.getReceiverUserId() : c.getSenderUserId();
            if (peerId == null || StringUtils.isBlank(c.getPostCode())) {
                continue;
            }
            String key = c.getPostCode() + "#" + peerId;
            NeighborChatSessionVo session = sessionMap.get(key);
            if (session == null) {
                session = new NeighborChatSessionVo();
                session.setPostCode(c.getPostCode());
                session.setPeerUserId(peerId);
                session.setPeerName(Objects.equals(c.getSenderUserId(), userId)
                        ? c.getReceiverName() : c.getSenderName());
                session.setLastContent(previewChatContent(c));
                session.setLastTime(c.getCreateTime());
                session.setUnreadCount(0);
                sessionMap.put(key, session);
                postCodes.add(c.getPostCode());
                peerIds.add(peerId);
            }
            if (Objects.equals(c.getReceiverUserId(), userId)
                    && (c.getReadStatus() == null || c.getReadStatus() == 0)) {
                session.setUnreadCount(session.getUnreadCount() + 1);
            }
        }
        if (!peerIds.isEmpty()) {
            Map<Long, UserEntity> peerMap = loadUserMap(peerIds);
            for (NeighborChatSessionVo session : sessionMap.values()) {
                UserEntity peer = peerMap.get(session.getPeerUserId());
                if (peer != null && StringUtils.isNotBlank(peer.getAvatar())) {
                    session.setPeerAvatar(peer.getAvatar());
                }
            }
        }
        if (!postCodes.isEmpty()) {
            List<NeighborPost> posts = iNeighborPostService.list(new QueryWrapper<NeighborPost>().lambda()
                    .in(NeighborPost::getPostCode, postCodes));
            Map<String, NeighborPost> postMap = posts.stream()
                    .collect(Collectors.toMap(NeighborPost::getPostCode, p -> p, (a, b) -> a));
            for (NeighborChatSessionVo session : sessionMap.values()) {
                NeighborPost post = postMap.get(session.getPostCode());
                if (post != null) {
                    session.setPostTitle(post.getTitle());
                    session.setPostType(post.getPostType());
                }
            }
        }
        return new ArrayList<>(sessionMap.values());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void chatMarkRead(NeighborChatReadBo bo, Long userId) {
        iNeighborChatService.update(new NeighborChat(), new LambdaUpdateWrapper<NeighborChat>()
                .eq(NeighborChat::getPostCode, bo.getPostCode())
                .eq(NeighborChat::getReceiverUserId, userId)
                .eq(NeighborChat::getSenderUserId, bo.getPeerUserId())
                .and(w -> w.isNull(NeighborChat::getReadStatus).or().eq(NeighborChat::getReadStatus, 0))
                .set(NeighborChat::getReadStatus, 1));
    }

    @Override
    public long chatUnreadCount(Long userId) {
        return iNeighborChatService.count(new QueryWrapper<NeighborChat>().lambda()
                .eq(NeighborChat::getReceiverUserId, userId)
                .and(w -> w.isNull(NeighborChat::getReadStatus).or().eq(NeighborChat::getReadStatus, 0)));
    }

    /** 解析会话对方：咨询方默认发布者；发布者必须指定 peerUserId */
    private Long resolvePeerUserId(NeighborPost post, Long peerUserId, Long userId) {
        if (Objects.equals(post.getUserId(), userId)) {
            return peerUserId;
        }
        if (peerUserId != null && !Objects.equals(peerUserId, post.getUserId())) {
            return null;
        }
        return post.getUserId();
    }

    @Override
    public IPage<NeighborPostVo> adminPage(NeighborPostPageBo bo) {
        Page<NeighborPost> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<NeighborPost> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getPostCode()), NeighborPost::getPostCode, bo.getPostCode())
                .like(StringUtils.isNotBlank(bo.getTitle()), NeighborPost::getTitle, bo.getTitle())
                .eq(StringUtils.isNotBlank(bo.getPostType()), NeighborPost::getPostType, bo.getPostType())
                .eq(Objects.nonNull(bo.getAuditStatus()), NeighborPost::getAuditStatus, bo.getAuditStatus())
                .eq(Objects.nonNull(bo.getCommunityId()), NeighborPost::getCommunityId, bo.getCommunityId())
                .eq(Objects.nonNull(bo.getUserId()), NeighborPost::getUserId, bo.getUserId())
                .like(StringUtils.isNotBlank(bo.getUserPhone()), NeighborPost::getUserPhone, bo.getUserPhone())
                .orderByDesc(NeighborPost::getCreateTime);
        return iNeighborPostService.page(page, qw).convert(e -> toVo(e, null));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void audit(NeighborAuditBo bo) {
        NeighborPost entity = getByPostCode(bo.getPostCode());
        if (entity == null) {
            throw new BizException(AppError.NEIGHBOR_POST_NOT_FOUND);
        }
        if (entity.getAuditStatus() != null && entity.getAuditStatus() != 0) {
            throw new BizException("该帖子已审核，请勿重复操作");
        }
        if (bo.getAuditStatus() == null || (bo.getAuditStatus() != 1 && bo.getAuditStatus() != 2)) {
            throw new BizException("审核状态无效");
        }
        if (bo.getAuditStatus() == 2 && StringUtils.isBlank(bo.getAuditRemark())) {
            throw new BizException("驳回时必须填写原因");
        }
        NeighborPost update = new NeighborPost();
        update.setId(entity.getId());
        update.setAuditStatus(bo.getAuditStatus());
        update.setAuditRemark(bo.getAuditRemark());
        update.setAuditTime(LocalDateTime.now());
        iNeighborPostService.updateById(update);
        notificationTemplateService.sendNeighborAuditResult(
                entity.getUserId(), entity.getPostCode(), entity.getTitle(),
                bo.getAuditStatus() == 1, bo.getAuditRemark());
    }

    @Override
    public IPage<NeighborChatAdminVo> adminChatPage(NeighborChatPageBo bo) {
        long pageNum = bo.getPage() == null || bo.getPage() < 1 ? 1 : bo.getPage();
        long size = bo.getLimit() == null || bo.getLimit() < 1 ? 10 : bo.getLimit();

        QueryWrapper<NeighborChat> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getPostCode()), NeighborChat::getPostCode, bo.getPostCode())
                .like(StringUtils.isNotBlank(bo.getKeyword()), NeighborChat::getContent, bo.getKeyword())
                .orderByDesc(NeighborChat::getCreateTime);

        if (StringUtils.isNotBlank(bo.getSenderPhone())) {
            List<UserEntity> users = iUserService.list(new QueryWrapper<UserEntity>().lambda()
                    .like(UserEntity::getPhone, bo.getSenderPhone()));
            if (users.isEmpty()) {
                return new Page<>(pageNum, size, 0);
            }
            Set<Long> filterUserIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            qw.lambda().and(w -> w.in(NeighborChat::getSenderUserId, filterUserIds)
                    .or().in(NeighborChat::getReceiverUserId, filterUserIds));
        }

        // 先取近期消息再按「帖子+两人」聚合成会话（与移动端 sessions 一致）
        qw.last("LIMIT 3000");
        List<NeighborChat> chats = iNeighborChatService.list(qw);

        Map<String, NeighborChat> latestBySession = new LinkedHashMap<>();
        Map<String, Integer> countBySession = new HashMap<>();
        for (NeighborChat chat : chats) {
            String key = sessionKey(chat.getPostCode(), chat.getSenderUserId(), chat.getReceiverUserId());
            if (key == null) {
                continue;
            }
            countBySession.merge(key, 1, Integer::sum);
            latestBySession.putIfAbsent(key, chat);
        }

        List<NeighborChat> sessionChats = new ArrayList<>(latestBySession.values());
        long total = sessionChats.size();
        int from = (int) Math.min((pageNum - 1) * size, total);
        int to = (int) Math.min(from + size, total);
        List<NeighborChat> pageRecords = sessionChats.subList(from, to);

        Set<Long> userIds = new HashSet<>();
        Set<String> postCodes = new HashSet<>();
        for (NeighborChat chat : pageRecords) {
            if (chat.getSenderUserId() != null) userIds.add(chat.getSenderUserId());
            if (chat.getReceiverUserId() != null) userIds.add(chat.getReceiverUserId());
            if (StringUtils.isNotBlank(chat.getPostCode())) postCodes.add(chat.getPostCode());
        }
        Map<Long, UserEntity> userMap = loadUserMap(userIds);
        Map<String, String> postTitleMap = loadPostTitleMap(postCodes);

        List<NeighborChatAdminVo> vos = new ArrayList<>();
        for (NeighborChat chat : pageRecords) {
            NeighborChatAdminVo vo = toAdminChatVo(chat, userMap, postTitleMap, true);
            String key = sessionKey(chat.getPostCode(), chat.getSenderUserId(), chat.getReceiverUserId());
            // 有关键字筛选时用窗口内计数；否则按会话精确统计条数
            if (StringUtils.isNotBlank(bo.getKeyword())) {
                vo.setMessageCount(countBySession.getOrDefault(key, 1));
            } else {
                vo.setMessageCount((int) iNeighborChatService.count(new QueryWrapper<NeighborChat>().lambda()
                        .eq(NeighborChat::getPostCode, chat.getPostCode())
                        .and(w -> w
                                .and(a -> a.eq(NeighborChat::getSenderUserId, chat.getSenderUserId())
                                        .eq(NeighborChat::getReceiverUserId, chat.getReceiverUserId()))
                                .or(b -> b.eq(NeighborChat::getSenderUserId, chat.getReceiverUserId())
                                        .eq(NeighborChat::getReceiverUserId, chat.getSenderUserId())))));
            }
            vos.add(vo);
        }

        Page<NeighborChatAdminVo> result = new Page<>(pageNum, size, total);
        result.setRecords(vos);
        return result;
    }

    @Override
    public List<NeighborChatAdminVo> adminChatMessages(NeighborChatSessionDetailBo bo) {
        if (StringUtils.isBlank(bo.getPostCode()) || bo.getUserIdA() == null || bo.getUserIdB() == null) {
            return Collections.emptyList();
        }
        QueryWrapper<NeighborChat> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(NeighborChat::getPostCode, bo.getPostCode())
                .and(w -> w
                        .and(a -> a.eq(NeighborChat::getSenderUserId, bo.getUserIdA())
                                .eq(NeighborChat::getReceiverUserId, bo.getUserIdB()))
                        .or(b -> b.eq(NeighborChat::getSenderUserId, bo.getUserIdB())
                                .eq(NeighborChat::getReceiverUserId, bo.getUserIdA())))
                .orderByAsc(NeighborChat::getCreateTime);
        List<NeighborChat> chats = iNeighborChatService.list(qw);
        Set<Long> userIds = new HashSet<>();
        for (NeighborChat chat : chats) {
            if (chat.getSenderUserId() != null) userIds.add(chat.getSenderUserId());
            if (chat.getReceiverUserId() != null) userIds.add(chat.getReceiverUserId());
        }
        Map<Long, UserEntity> userMap = loadUserMap(userIds);
        Map<String, String> postTitleMap = loadPostTitleMap(Collections.singleton(bo.getPostCode()));
        return chats.stream()
                .map(c -> toAdminChatVo(c, userMap, postTitleMap, false))
                .collect(Collectors.toList());
    }

    private static String sessionKey(String postCode, Long userIdA, Long userIdB) {
        if (StringUtils.isBlank(postCode) || userIdA == null || userIdB == null) {
            return null;
        }
        long min = Math.min(userIdA, userIdB);
        long max = Math.max(userIdA, userIdB);
        return postCode + "#" + min + "#" + max;
    }

    private Map<Long, UserEntity> loadUserMap(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
    }

    private Map<String, String> loadPostTitleMap(Set<String> postCodes) {
        if (postCodes == null || postCodes.isEmpty()) {
            return Collections.emptyMap();
        }
        return iNeighborPostService.list(new QueryWrapper<NeighborPost>().lambda()
                        .in(NeighborPost::getPostCode, postCodes)).stream()
                .collect(Collectors.toMap(NeighborPost::getPostCode, NeighborPost::getTitle, (a, b) -> a));
    }

    private NeighborChatAdminVo toAdminChatVo(NeighborChat chat,
                                             Map<Long, UserEntity> userMap,
                                             Map<String, String> postTitleMap,
                                             boolean previewOnly) {
        NeighborChatAdminVo vo = new NeighborChatAdminVo();
        vo.setId(chat.getId());
        vo.setChatCode(chat.getChatCode());
        vo.setPostCode(chat.getPostCode());
        vo.setPostTitle(postTitleMap.get(chat.getPostCode()));
        vo.setSenderUserId(chat.getSenderUserId());
        vo.setSenderName(chat.getSenderName());
        vo.setReceiverUserId(chat.getReceiverUserId());
        vo.setReceiverName(chat.getReceiverName());
        UserEntity sender = userMap.get(chat.getSenderUserId());
        UserEntity receiver = userMap.get(chat.getReceiverUserId());
        vo.setSenderPhone(sender != null ? sender.getPhone() : null);
        vo.setReceiverPhone(receiver != null ? receiver.getPhone() : null);
        int type = chat.getMessageType() == null ? 1 : chat.getMessageType();
        vo.setMessageType(type);
        // 会话列表用摘要；详情返回原始 content（图片 URL / 音视频 JSON）以便管理端展示
        vo.setContent(previewOnly && type != 1 ? previewChatContent(chat) : chat.getContent());
        vo.setCreateTime(chat.getCreateTime());
        return vo;
    }

    private NeighborPost getByPostCode(String postCode) {
        if (StringUtils.isBlank(postCode)) {
            return null;
        }
        return iNeighborPostService.getOne(new QueryWrapper<NeighborPost>().lambda()
                .eq(NeighborPost::getPostCode, postCode)
                .last("LIMIT 1"));
    }

    private NeighborPost getApprovedPost(String postCode) {
        NeighborPost entity = getByPostCode(postCode);
        if (entity == null || !Objects.equals(entity.getStatus(), 1)) {
            throw new BizException(AppError.NEIGHBOR_POST_NOT_FOUND);
        }
        if (!Objects.equals(entity.getAuditStatus(), 1)) {
            throw new BizException(AppError.NEIGHBOR_POST_NOT_APPROVED);
        }
        return entity;
    }

    private NeighborPostVo toVo(NeighborPost entity, Long userId) {
        NeighborPostVo vo = new NeighborPostVo();
        BeanUtils.copyProperties(entity, vo);
        if (StringUtils.isNotBlank(entity.getImages())) {
            vo.setImages(JSON.parseArray(entity.getImages(), String.class));
        } else {
            vo.setImages(Collections.emptyList());
        }
        vo.setIsOwner(userId != null && Objects.equals(entity.getUserId(), userId));
        return vo;
    }

    private NeighborChatVo toChatVo(NeighborChat chat, Long userId, Map<Long, UserEntity> senderMap) {
        UserEntity sender = senderMap != null ? senderMap.get(chat.getSenderUserId()) : null;
        return toChatVo(chat, userId, sender);
    }

    private NeighborChatVo toChatVo(NeighborChat chat, Long userId, UserEntity sender) {
        NeighborChatVo vo = new NeighborChatVo();
        vo.setChatCode(chat.getChatCode());
        vo.setPostCode(chat.getPostCode());
        vo.setSenderUserId(chat.getSenderUserId());
        vo.setSenderName(chat.getSenderName());
        if (sender != null && StringUtils.isNotBlank(sender.getAvatar())) {
            vo.setSenderAvatar(sender.getAvatar());
        }
        vo.setIsSelf(Objects.equals(chat.getSenderUserId(), userId));
        vo.setContent(chat.getContent());
        vo.setMessageType(chat.getMessageType() == null ? 1 : chat.getMessageType());
        vo.setCreateTime(chat.getCreateTime());
        Long peerId = Objects.equals(chat.getSenderUserId(), userId)
                ? chat.getReceiverUserId() : chat.getSenderUserId();
        vo.setPeerUserId(peerId);
        return vo;
    }

    private String previewChatContent(NeighborChat chat) {
        int type = chat.getMessageType() == null ? 1 : chat.getMessageType();
        if (type == 2) {
            return "[图片]";
        }
        if (type == 3) {
            return "[语音]";
        }
        if (type == 4) {
            return "[视频]";
        }
        return chat.getContent();
    }

    private String maskPhone(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
