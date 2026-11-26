package com.sqx.app.communitybase.room.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RoomPageBo extends PageParam {

    @Schema(description = "房间号")
    private String roomNo;

    @Schema(description = "楼栋名称")
    private String buildingName;

    @Schema(description = "社区名称")
    private String communityName;

    @Schema(description = "所属楼栋ID")
    private Long buildingId;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "状态：1正常 2停用")
    private Integer status;
}
