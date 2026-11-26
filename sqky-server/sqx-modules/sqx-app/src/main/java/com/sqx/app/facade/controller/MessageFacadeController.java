package com.sqx.app.facade.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.app.facade.domain.vo.AppMessageVo;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * UniApp 消息 API Facade（别名路由，原 /app/messages/* 路径保持可用）
 */
@Tag(name = "Facade-消息", description = "UniApp /app/message/* 别名")
@RestController
@RequestMapping("/app/message")
public class MessageFacadeController {

    @Resource
    private MessagesService messagesService;

    @Login
    @Operation(summary = "消息列表")
    @GetMapping("list")
    public Result<AppPageVo<AppMessageVo>> list(@RequestAttribute Long userId,
                                                 @RequestParam(required = false) String type,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(messagesService.listForUserApp(userId, type, page, limit));
    }

    @Login
    @Operation(summary = "未读消息数")
    @GetMapping("unread")
    public Result<Long> unread(@RequestAttribute Long userId) {
        return Result.success(messagesService.unreadCount(userId));
    }

    @Login
    @Operation(summary = "标记已读")
    @PostMapping("read")
    public Result<Void> read(@RequestAttribute Long userId, @RequestBody Map<String, Long> body) {
        messagesService.markRead(userId, body.get("id"));
        return Result.success();
    }

    @Login
    @Operation(summary = "全部标记已读")
    @PostMapping("readAll")
    public Result<Void> readAll(@RequestAttribute Long userId) {
        messagesService.markReadAll(userId);
        return Result.success();
    }
}
