package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 停诊时段已有预约冲突预检 */
@Data
public class DoctorLeaveConflictVo {

    @Schema(description = "受影响的预约数量")
    private Integer affectedCount;
}
