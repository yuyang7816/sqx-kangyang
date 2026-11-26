package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 新增/更新医生 */
@Data
public class DoctorSaveBo {

    @Schema(description = "医生ID")
    private Long id;

    @Schema(description = "医生编码")
    private String doctorCode;

    @NotBlank(message = "姓名不能为空")
    @Schema(description = "姓名")
    private String name;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "科室")
    private String dept;

    @Schema(description = "擅长")
    private String specialty;

    @Schema(description = "头像文件路径")
    private String avatar;

    @Schema(description = "绑定App用户ID（兼容旧入参；优先使用 bindPhone）")
    private Long userId;

    @Schema(description = "绑定账号手机号；有则按手机号查找用户并绑定，没有则新建 App 用户后绑定")
    private String bindPhone;

    @Schema(description = "挂号费（元）；新增时空=写入 biz_consultation_default_fee；0=该医生免费；编辑时空=跟随全局默认")
    private java.math.BigDecimal consultFee;

    @Schema(description = "医生实得比例（0~1）；新增时空=写入 biz_consultation_doctor_commission_rate；编辑时空=跟随全局默认")
    private java.math.BigDecimal commissionRate;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
