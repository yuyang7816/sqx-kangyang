package com.sqx.app.communitybase.room.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class RoomSaveBo {

    @Schema(description = "所属楼栋ID")
    @NotNull(message = "楼栋不能为空")
    private Long buildingId;

    @Schema(description = "房间号")
    @NotBlank(message = "房间号不能为空")
    private String roomNo;

    @Schema(description = "楼层")
    private Integer floorNo;

    @Schema(description = "状态：1正常 2停用")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
