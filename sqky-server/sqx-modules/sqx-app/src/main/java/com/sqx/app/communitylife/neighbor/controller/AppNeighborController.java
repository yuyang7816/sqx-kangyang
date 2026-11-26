package com.sqx.app.communitylife.neighbor.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborChatReadBo;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborChatSendBo;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborContactBo;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborPublishBo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborChatSessionVo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborChatVo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborContactVo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborPostVo;
import com.sqx.app.communitylife.neighbor.service.NeighborService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-邻里信息", description = "UniApp /app/neighbor/*")
@RestController
@RequestMapping("/app/neighbor")
public class AppNeighborController {

    @Resource
    private NeighborService neighborService;
    @Resource
    private IUserService iUserService;

    @Login
    @Operation(summary = "发布邻里信息")
    @PostMapping("publish")
    public Result<Map<String, Object>> publish(@RequestAttribute Long userId,
                                               @RequestBody @Validated NeighborPublishBo bo) {
        return Result.success(neighborService.publish(bo, userId));
    }

    @Operation(summary = "邻里信息列表")
    @GetMapping("list")
    public Result<AppPageVo<NeighborPostVo>> list(@RequestParam(required = false) String postType,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer limit,
                                                   @RequestParam(required = false) Long communityId,
                                                   @RequestAttribute(required = false) Long userId) {
        return Result.success(neighborService.appList(postType, keyword, page, limit, userId, resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "邻里信息详情")
    @GetMapping("detail")
    public Result<NeighborPostVo> detail(@RequestParam String postCode,
                                          @RequestAttribute(required = false) Long userId) {
        return Result.success(neighborService.appDetail(postCode, userId));
    }

    @Login
    @Operation(summary = "联系发布者")
    @PostMapping("contact")
    public Result<NeighborContactVo> contact(@RequestAttribute Long userId,
                                              @RequestBody @Validated NeighborContactBo bo) {
        return Result.success(neighborService.contact(bo, userId));
    }

    @Login
    @Operation(summary = "聊天消息列表（按对方用户分会话）")
    @GetMapping("chat/list")
    public Result<AppPageVo<NeighborChatVo>> chatList(@RequestAttribute Long userId,
                                                     @RequestParam String postCode,
                                                     @RequestParam(required = false) Long peerUserId,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "50") Integer limit) {
        return Result.success(neighborService.chatList(postCode, peerUserId, page, limit, userId));
    }

    @Login
    @Operation(summary = "发送聊天消息")
    @PostMapping("chat/send")
    public Result<NeighborChatVo> chatSend(@RequestAttribute Long userId,
                                  @RequestBody @Validated NeighborChatSendBo bo) {
        return Result.success(neighborService.chatSend(bo, userId));
    }

    @Login
    @Operation(summary = "邻里咨询会话列表")
    @GetMapping("chat/sessions")
    public Result<List<NeighborChatSessionVo>> chatSessions(@RequestAttribute Long userId,
                                                            @RequestParam(required = false) String postCode) {
        return Result.success(neighborService.chatSessions(postCode, userId));
    }

    @Login
    @Operation(summary = "标记会话已读")
    @PostMapping("chat/read")
    public Result<Void> chatMarkRead(@RequestAttribute Long userId,
                                     @RequestBody @Validated NeighborChatReadBo bo) {
        neighborService.chatMarkRead(bo, userId);
        return Result.success();
    }

    @Login
    @Operation(summary = "邻里咨询未读总数")
    @GetMapping("chat/unread-count")
    public Result<Map<String, Object>> chatUnreadCount(@RequestAttribute Long userId) {
        Map<String, Object> data = new HashMap<>(2);
        data.put("count", neighborService.chatUnreadCount(userId));
        return Result.success(data);
    }

    private Long resolveCommunityId(Long communityId, Long userId) {
        if (communityId != null) {
            return communityId;
        }
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }
}
