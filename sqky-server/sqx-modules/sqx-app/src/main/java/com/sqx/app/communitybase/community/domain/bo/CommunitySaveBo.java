package com.sqx.app.communitybase.community.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 社区保存
 */
@Data
public class CommunitySaveBo {

    @Schema(description = "社区编码；留空自动生成")
    private String communityCode;

    @Schema(description = "社区名称")
    @NotBlank(message = "社区名称不能为空")
    private String communityName;

    @Schema(description = "社区 Logo（经 /file/upload）")
    private String logo;

    @Schema(description = "社区地址")
    private String address;

    @Schema(description = "纬度")
    @DecimalMin(value = "-90", message = "纬度不能小于-90")
    @DecimalMax(value = "90", message = "纬度不能大于90")
    private BigDecimal latitude;

    @Schema(description = "经度")
    @DecimalMin(value = "-180", message = "经度不能小于-180")
    @DecimalMax(value = "180", message = "经度不能大于180")
    private BigDecimal longitude;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "食堂送餐上门运费（元/单）")
    @DecimalMin(value = "0", message = "送餐费不能小于0")
    private BigDecimal canteenDeliveryFee;

    @Schema(description = "状态：1正常 2停用")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
