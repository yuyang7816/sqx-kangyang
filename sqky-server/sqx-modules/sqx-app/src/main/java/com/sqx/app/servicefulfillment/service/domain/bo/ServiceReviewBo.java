package com.sqx.app.servicefulfillment.service.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ServiceReviewBo {

    @NotBlank
    @Schema(description = "商城订单号")
    private String orderId;

    @NotNull
    @Min(1)
    @Max(5)
    @Schema(description = "评分1-5")
    private Integer score;

    @Schema(description = "评价内容")
    private String content;
}
