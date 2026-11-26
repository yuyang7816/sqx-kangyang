package com.sqx.app.communitylife.repair.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 报修工单分页（管理端） */
@EqualsAndHashCode(callSuper = true)
@Data
public class RepairOrderPageBo extends PageParam {

    @Schema(description = "报修单号")
    private String orderNo;

    @Schema(description = "报修类型")
    private String repairType;

    @Schema(description = "工单状态：1待处理 2处理中 3已完成")
    private Integer status;

    @Schema(description = "报修人手机号")
    private String userPhone;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
