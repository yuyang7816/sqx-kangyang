package com.sqx.app.communitylife.repair.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 报修工单处理 */
@Data
public class RepairHandleBo {

    @NotBlank(message = "报修单号不能为空")
    @Schema(description = "报修单号")
    private String orderNo;

    @NotNull(message = "工单状态不能为空")
    @Schema(description = "工单状态：2处理中 3已完成")
    private Integer status;

    @Schema(description = "处理人姓名")
    private String handlerName;

    @Schema(description = "处理备注")
    private String handleRemark;
}
