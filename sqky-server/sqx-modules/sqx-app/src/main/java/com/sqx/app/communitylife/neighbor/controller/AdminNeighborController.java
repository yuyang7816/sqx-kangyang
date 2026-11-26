package com.sqx.app.communitylife.neighbor.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborAuditBo;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborChatPageBo;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborChatSessionDetailBo;
import com.sqx.app.communitylife.neighbor.domain.bo.NeighborPostPageBo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborChatAdminVo;
import com.sqx.app.communitylife.neighbor.domain.vo.NeighborPostVo;
import com.sqx.app.communitylife.neighbor.service.NeighborService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-邻里信息审核", description = "管理端 /admin/neighbor/*")
@RestController
@RequestMapping("/admin/neighbor")
public class AdminNeighborController {

    @Resource
    private NeighborService neighborService;

    @Operation(summary = "邻里信息分页列表")
    @PostMapping("page")
    public Result<IPage<NeighborPostVo>> page(@RequestBody @Validated NeighborPostPageBo bo) {
        return Result.success(neighborService.adminPage(bo));
    }

    @Operation(summary = "邻里信息审核")
    @PostMapping("audit")
    public Result<Void> audit(@RequestBody @Validated NeighborAuditBo bo) {
        neighborService.audit(bo);
        return Result.success();
    }

    @Operation(summary = "邻里互助聊天会话列表（两人一条）")
    @PostMapping("chat/page")
    public Result<IPage<NeighborChatAdminVo>> chatPage(@RequestBody @Validated NeighborChatPageBo bo) {
        return Result.success(neighborService.adminChatPage(bo));
    }

    @Operation(summary = "邻里互助聊天会话详情（全部消息）")
    @PostMapping("chat/messages")
    public Result<List<NeighborChatAdminVo>> chatMessages(@RequestBody @Validated NeighborChatSessionDetailBo bo) {
        return Result.success(neighborService.adminChatMessages(bo));
    }
}
