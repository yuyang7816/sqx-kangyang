package com.sqx.app.workbench.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.workbench.domain.bo.ConsultChatSendBo;
import com.sqx.app.workbench.domain.bo.ConsultationCompleteBo;
import com.sqx.app.workbench.domain.bo.ServiceTaskActionBo;
import com.sqx.app.workbench.domain.vo.ConsultChatPageVo;
import com.sqx.app.workbench.domain.vo.WorkbenchRolesVo;
import com.sqx.app.workbench.domain.vo.WorkbenchTaskVo;
import com.sqx.app.workbench.service.WorkbenchService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-履约工作台", description = "医生/上门员任务与医患聊天")
@RestController
@RequestMapping("/app/workbench")
public class AppWorkbenchController {

    @Resource
    private WorkbenchService workbenchService;

    @Login
    @Operation(summary = "当前用户履约角色")
    @GetMapping("roles")
    public Result<WorkbenchRolesVo> roles(@RequestAttribute Long userId) {
        return Result.success(workbenchService.roles(userId));
    }

    @Login
    @Operation(summary = "履约任务列表")
    @GetMapping("tasks")
    public Result<List<WorkbenchTaskVo>> tasks(@RequestAttribute Long userId,
                                               @RequestParam(required = false, defaultValue = "all") String tab) {
        return Result.success(workbenchService.tasks(userId, tab));
    }

    @Login
    @Operation(summary = "医生完成问诊")
    @PostMapping("consultation/complete")
    public Result<Void> completeConsultation(@RequestAttribute Long userId,
                                             @RequestBody @Validated ConsultationCompleteBo bo) {
        workbenchService.completeConsultation(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "上门员开始服务")
    @PostMapping("service/start")
    public Result<Void> startService(@RequestAttribute Long userId,
                                     @RequestBody @Validated ServiceTaskActionBo bo) {
        workbenchService.startService(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "上门员完成服务")
    @PostMapping("service/complete")
    public Result<Void> completeService(@RequestAttribute Long userId,
                                        @RequestBody @Validated ServiceTaskActionBo bo) {
        workbenchService.completeService(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "医患聊天历史")
    @GetMapping("consult-chat/list")
    public Result<ConsultChatPageVo> chatList(@RequestAttribute Long userId,
                                              @RequestParam Long consultId,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(workbenchService.chatList(userId, consultId, page, limit));
    }

    @Login
    @Operation(summary = "医患聊天标记已读")
    @PostMapping("consult-chat/read")
    public Result<Void> chatMarkRead(@RequestAttribute Long userId,
                                     @RequestParam Long consultId) {
        workbenchService.chatMarkRead(userId, consultId);
        return Result.success();
    }

    @Login
    @Operation(summary = "医患聊天发送")
    @PostMapping("consult-chat/send")
    public Result<Void> chatSend(@RequestAttribute Long userId,
                                 @RequestBody @Validated ConsultChatSendBo bo) {
        workbenchService.chatSend(userId, bo);
        return Result.success();
    }
}
