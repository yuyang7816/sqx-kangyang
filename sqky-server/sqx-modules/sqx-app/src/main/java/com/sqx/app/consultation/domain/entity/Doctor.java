package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 社区医生 */
@Data
@TableName("doctor")
@Schema(description = "社区医生")
public class Doctor implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "医生编码（业务键）")
    @TableField("doctor_code")
    private String doctorCode;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "科室/机构")
    private String dept;

    @Schema(description = "擅长领域")
    private String specialty;

    @Schema(description = "头像文件路径")
    private String avatar;

    @Schema(description = "绑定App用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "挂号费（元）；NULL=用全局默认，0=免费")
    @TableField("consult_fee")
    private java.math.BigDecimal consultFee;

    @Schema(description = "医生实得比例（0~1）；NULL=用全局默认")
    @TableField("commission_rate")
    private java.math.BigDecimal commissionRate;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
