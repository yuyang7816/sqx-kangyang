package com.sqx.app.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 当前用户履约角色 */
@Data
public class WorkbenchRolesVo {

    @Schema(description = "是否医生")
    private Boolean isDoctor;

    @Schema(description = "是否上门员")
    private Boolean isServiceStaff;

    @Schema(description = "员工所属社区ID")
    private Long communityId;

    @Schema(description = "员工工作社区ID")
    private Long staffCommunityId;

    @Schema(description = "员工所属社区名称")
    private String communityName;

    @Schema(description = "绑定的医生档案ID")
    private Long doctorId;

    @Schema(description = "医生角色：问诊任务未读消息数")
    private Integer doctorConsultChatUnread;

    @Schema(description = "患者角色：我的预约未读消息数")
    private Integer patientConsultChatUnread;

    @Schema(description = "医生可提现收益（元）")
    private java.math.BigDecimal withdrawable;
}
