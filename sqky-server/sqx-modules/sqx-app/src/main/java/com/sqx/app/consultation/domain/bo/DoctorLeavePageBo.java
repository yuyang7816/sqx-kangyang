package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 医生休息分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DoctorLeavePageBo extends PageParam {

    @Schema(description = "医生姓名")
    private String doctorName;

    @Schema(description = "休息日期")
    private String leaveDate;

    @Schema(description = "类型：1全天 2时段")
    private Integer leaveType;

    @Schema(description = "状态：1有效 2取消")
    private Integer status;
}
