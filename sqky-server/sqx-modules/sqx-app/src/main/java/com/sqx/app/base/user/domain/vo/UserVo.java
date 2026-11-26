package com.sqx.app.base.user.domain.vo;

import com.sqx.app.base.user.domain.entity.UserEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户信息 VO（含社区关联业务字段）
 */
@Data
public class UserVo extends UserEntity {

    @Schema(description = "社区名称")
    private String communityName;

    @Schema(description = "社区编码")
    private String communityCode;

    @Schema(description = "社区 Logo")
    private String communityLogo;

    @Schema(description = "员工工作社区名称")
    private String staffCommunityName;

    @Schema(description = "楼栋名称")
    private String buildingName;

    @Schema(description = "房间号")
    private String roomNo;

    @Schema(description = "实名状态文案")
    private String realnameStatusText;

    @Schema(description = "已绑定的医生档案ID")
    private Long doctorId;

    @Schema(description = "已绑定的医生姓名")
    private String doctorName;
}
