package com.sqx.app.communitybase.room.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.communitybase.room.domain.bo.RoomInfoBo;
import com.sqx.app.communitybase.room.domain.bo.RoomPageBo;
import com.sqx.app.communitybase.room.domain.bo.RoomSaveBo;
import com.sqx.app.communitybase.room.domain.bo.RoomUpdateBo;
import com.sqx.app.communitybase.room.domain.vo.RoomVo;
import com.sqx.app.communitybase.room.service.RoomService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-房间", description = "管理端-房间")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/room")
public class AdminRoomController {

    @Resource
    private RoomService roomService;

    @Operation(summary = "新增房间")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated RoomSaveBo bo) {
        roomService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "房间分页列表")
    @PostMapping("page")
    public Result<IPage<RoomVo>> page(@RequestBody @Validated RoomPageBo bo) {
        return Result.success(roomService.pageInfo(bo));
    }

    @Operation(summary = "房间详情")
    @PostMapping("info")
    public Result<RoomVo> info(@RequestBody @Validated RoomInfoBo bo) {
        return Result.success(roomService.info(bo));
    }

    @Operation(summary = "更新房间")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated RoomUpdateBo bo) {
        roomService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除房间")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated RoomInfoBo bo) {
        roomService.delete(bo);
        return Result.success();
    }
}
