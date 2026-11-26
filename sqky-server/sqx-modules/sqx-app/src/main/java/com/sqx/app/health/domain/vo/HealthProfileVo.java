package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 健康档案出参 */
@Data
public class HealthProfileVo {

    @Schema(description = "档案ID")
    private Long id;

    @Schema(description = "档案编码")
    private String profileCode;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "血型")
    private String bloodType;

    @Schema(description = "身高(cm)")
    private BigDecimal height;

    @Schema(description = "体重(kg)")
    private BigDecimal weight;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "过敏史")
    private String allergies;

    @Schema(description = "慢性病史")
    private List<String> diseases;

    @Schema(description = "用户手机号")
    private String userPhone;
}
