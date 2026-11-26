package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/** 医生及可预约时段 */
@Data
public class DoctorVo {

    @Schema(description = "医生ID")
    private Long id;

    @Schema(description = "医生编码")
    private String doctorCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "科室")
    private String dept;

    @Schema(description = "擅长")
    private String specialty;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "挂号费（元），已解析医生价或全局默认）")
    private java.math.BigDecimal consultFee;

    @Schema(description = "当日是否全天休息/停诊")
    private Boolean restDay;

    @Schema(description = "全天休息原因")
    private String restReason;

    @Schema(description = "可预约时段")
    private List<DoctorSlotVo> slots;
}
