package com.sqx.app.health.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;

/** 健康档案保存入参 */
@Data
public class HealthProfileSaveBo {

    @NotBlank(message = "姓名不能为空")
    @Schema(description = "姓名")
    private String name;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "性别：男/女")
    private String gender;

    @Schema(description = "血型")
    private String bloodType;

    @Schema(description = "身高(cm)")
    private BigDecimal height;

    @Schema(description = "体重(kg)")
    private BigDecimal weight;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "过敏史")
    private String allergies;

    @Schema(description = "慢性病史列表")
    private List<String> diseases;

    @Schema(description = "慢性病史（兼容字段）")
    private List<String> chronicDiseases;
}
