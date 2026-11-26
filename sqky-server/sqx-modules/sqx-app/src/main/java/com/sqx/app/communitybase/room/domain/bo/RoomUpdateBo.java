package com.sqx.app.communitybase.room.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class RoomUpdateBo extends RoomSaveBo {

    @Schema(description = "房间ID")
    @NotNull(message = "房间ID不能为空")
    private Long id;
}
