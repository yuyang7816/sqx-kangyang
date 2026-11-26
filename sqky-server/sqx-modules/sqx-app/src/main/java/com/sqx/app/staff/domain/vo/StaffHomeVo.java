package com.sqx.app.staff.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/** 员工中心首页 */
@Data
public class StaffHomeVo {

    @Schema(description = "是否员工")
    private Boolean isServiceStaff;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "所属社区名称")
    private String communityName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "待办统计")
    private StaffStatsVo stats;

    @Schema(description = "功能模块")
    private List<StaffModuleVo> modules;
}
