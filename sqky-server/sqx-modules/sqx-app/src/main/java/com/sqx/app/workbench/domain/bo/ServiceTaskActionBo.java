package com.sqx.app.workbench.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 上门工单开始/完成 */
@Data
public class ServiceTaskActionBo {

    @NotNull(message = "预约ID不能为空")
    @Schema(description = "预约ID")
    private Long bookingId;
}
