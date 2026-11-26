package com.sqx.app.communitybase.room.domain.vo;

import com.sqx.app.communitybase.room.domain.entity.Room;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RoomVo extends Room {

    @Schema(description = "楼栋名称")
    private String buildingName;

    @Schema(description = "社区名称")
    private String communityName;
}
