package com.sqx.app.consultation.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 排班分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DoctorSchedulePageBo extends PageParam {

    @Schema(description = "排班编码")
    private String scheduleCode;

    @Schema(description = "医生编码")
    private String doctorCode;

    @Schema(description = "医生姓名")
    private String doctorName;

    @Schema(description = "状态：1可预约 2已满 3停用")
    private Integer status;
}
