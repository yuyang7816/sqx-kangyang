package com.sqx.app.health.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 健康档案 */
@Data
@TableName("health_profile")
@Schema(description = "健康档案")
public class HealthProfile implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "档案编码（业务键）")
    @TableField("profile_code")
    private String profileCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "性别：男/女")
    private String gender;

    @Schema(description = "血型")
    @TableField("blood_type")
    private String bloodType;

    @Schema(description = "身高(cm)")
    private BigDecimal height;

    @Schema(description = "体重(kg)")
    private BigDecimal weight;

    @Schema(description = "联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @Schema(description = "过敏史")
    private String allergies;

    @Schema(description = "慢性病史JSON数组")
    @TableField("chronic_diseases")
    private String chronicDiseases;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
