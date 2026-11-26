package com.sqx.app.servicefulfillment.service.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/** 管理端服务项目保存 BO */
@Data
public class ServiceItemSaveBo {

    @Schema(description = "服务编码（新增可空）")
    private String serviceCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @NotBlank(message = "服务名称不能为空")
    private String name;

    private String icon;

    @NotNull(message = "单价不能为空")
    private BigDecimal price;

    @NotBlank(message = "计费单位不能为空")
    private String unit;

    private Integer durationHours;

    private String description;

    private Integer status;

    private Integer sort;
}
