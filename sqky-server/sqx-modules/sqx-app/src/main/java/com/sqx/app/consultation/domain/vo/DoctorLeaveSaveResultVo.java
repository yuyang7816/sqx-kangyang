package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 休息/停诊保存结果 */
@Data
public class DoctorLeaveSaveResultVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "已释放的预约数")
    private Integer releasedCount;

    @Schema(description = "已通知的患者数")
    private Integer notifiedCount;
}
